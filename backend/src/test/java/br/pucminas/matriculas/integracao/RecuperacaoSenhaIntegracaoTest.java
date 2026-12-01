package br.pucminas.matriculas.integracao;

import br.pucminas.matriculas.EmailFalso;
import br.pucminas.matriculas.IntegracaoBase;
import br.pucminas.matriculas.model.RecuperacaoSenha;
import br.pucminas.matriculas.service.RecuperacaoSenhaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integracao")
@DisplayName("Integração · recuperação de senha por código no e-mail (RF13, RN11, US16)")
class RecuperacaoSenhaIntegracaoTest extends IntegracaoBase {

    private static final String NOVA = "NovaSenha9";

    @BeforeEach
    void cenario() throws Exception {
        criarAluno("ana", criarCurso("Engenharia de Software", criarDisciplina("ES101", "100.00")));
    }

    private ResultActions pedir(String identificacao) throws Exception {
        return POST(null, "/api/auth/senha/esqueci", json("identificacao", identificacao));
    }

    private ResultActions redefinir(String codigo, String senha) throws Exception {
        return POST(null, "/api/auth/senha/redefinir", json("identificacao", "ana", "codigo", codigo, "novaSenha", senha));
    }

    private ResultActions entrar(String senha) throws Exception {
        return POST(null, "/api/auth/login", json("login", "ana", "senha", senha));
    }

    @Test
    @DisplayName("as rotas são públicas e respondem igual para contas que existem ou não")
    void respostaGenerica() throws Exception {
        pedir("nao.existe").andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(RecuperacaoSenhaService.MENSAGEM_ENVIO));
        pedir("secretaria").andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(RecuperacaoSenhaService.MENSAGEM_ENVIO));
        assertThat(emails.enviados()).isEmpty();

        pedir("ana").andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(RecuperacaoSenhaService.MENSAGEM_ENVIO));
        assertThat(emails.enviados()).hasSize(1);
    }

    @Test
    @DisplayName("o e-mail vai para o endereço cadastrado, com o nome da UTM e um código de 6 números")
    void conteudoDoEmail() throws Exception {
        pedir("ANA@teste.br").andExpect(status().isAccepted());
        EmailFalso.Enviado e = emails.ultimo();
        assertThat(e.para()).isEqualTo("ana@teste.br");
        assertThat(e.assunto()).contains("UTM");
        assertThat(e.html()).contains("Universidade Thales de Mileto", "15 minutos");
        assertThat(e.codigo()).matches("\\d{6}");
    }

    @Test
    @DisplayName("o código guardado no banco é só um hash")
    void codigoComHash() throws Exception {
        pedir("ana");
        RecuperacaoSenha r = mongo.findAll(RecuperacaoSenha.class).getFirst();
        assertThat(r.getCodigoHash()).startsWith("$2").doesNotContain(emails.ultimo().codigo());
    }

    @Test
    @DisplayName("o código certo troca a senha: a antiga para de funcionar e a nova entra")
    void redefineSenha() throws Exception {
        pedir("ana");
        redefinir(emails.ultimo().codigo(), NOVA).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(RecuperacaoSenhaService.MENSAGEM_SUCESSO));
        entrar(SENHA).andExpect(status().isUnauthorized());
        entrar(NOVA).andExpect(status().isOk());
    }

    @Test
    @DisplayName("o código só pode ser usado uma vez")
    void usoUnico() throws Exception {
        pedir("ana");
        String codigo = emails.ultimo().codigo();
        redefinir(codigo, NOVA).andExpect(status().isOk());
        redefinir(codigo, "OutraSenha1").andExpect(status().isBadRequest());
        entrar(NOVA).andExpect(status().isOk());
    }

    @Test
    @DisplayName("depois de 5 códigos errados, nem o certo vale mais")
    void cincoTentativas() throws Exception {
        pedir("ana");
        String certo = emails.ultimo().codigo();
        String errado = certo.equals("000000") ? "111111" : "000000";
        for (int i = 1; i <= 4; i++) redefinir(errado, NOVA).andExpect(status().isBadRequest());
        redefinir(errado, NOVA).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Código inválido. Depois de 5 tentativas erradas ele deixa de valer: peça um novo código."));
        redefinir(certo, NOVA).andExpect(status().isBadRequest());
        entrar(SENHA).andExpect(status().isOk());
    }

    @Test
    @DisplayName("o código expira em 15 minutos")
    void expira() throws Exception {
        pedir("ana");
        relogio.avancar(Duration.ofMinutes(15).plusSeconds(1));
        redefinir(emails.ultimo().codigo(), NOVA).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Código inválido ou expirado. Confira o código ou peça um novo."));
    }

    @Test
    @DisplayName("um novo código só sai depois de 1 minuto, e invalida o anterior")
    void reenvio() throws Exception {
        pedir("ana");
        String primeiro = emails.ultimo().codigo();
        pedir("ana").andExpect(status().isAccepted());
        assertThat(emails.enviados()).hasSize(1);

        relogio.avancar(Duration.ofSeconds(61));
        pedir("ana");
        assertThat(emails.enviados()).hasSize(2);
        String segundo = emails.ultimo().codigo();
        if (!primeiro.equals(segundo)) redefinir(primeiro, NOVA).andExpect(status().isBadRequest());
        redefinir(segundo, NOVA).andExpect(status().isOk());
    }

    @Test
    @DisplayName("senha fraca é recusada e o código continua valendo")
    void senhaFraca() throws Exception {
        pedir("ana");
        String codigo = emails.ultimo().codigo();
        redefinir(codigo, "fraca").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A senha precisa ter pelo menos 8 caracteres, com letras e números."));
        redefinir(codigo, NOVA).andExpect(status().isOk());
    }

    @Test
    @DisplayName("validação dos campos: código com 6 números e campos obrigatórios")
    void validacao() throws Exception {
        POST(null, "/api/auth/senha/redefinir", json("identificacao", "ana", "codigo", "12ab", "novaSenha", NOVA))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("O código tem 6 números."));
        POST(null, "/api/auth/senha/esqueci", json("identificacao", ""))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Informe seu usuário ou e-mail."));
    }

    @Test
    @DisplayName("redefinir a senha libera o login que estava bloqueado por tentativas erradas")
    void desbloqueiaLogin() throws Exception {
        for (int i = 0; i < 5; i++) entrar("errada123");
        entrar(SENHA).andExpect(status().isTooManyRequests());
        pedir("ana");
        redefinir(emails.ultimo().codigo(), NOVA).andExpect(status().isOk());
        entrar(NOVA).andExpect(status().isOk());
    }
}
