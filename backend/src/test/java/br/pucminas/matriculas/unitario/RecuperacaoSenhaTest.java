package br.pucminas.matriculas.unitario;

import br.pucminas.matriculas.model.RecuperacaoSenha;
import br.pucminas.matriculas.service.EmailService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unitario")
@DisplayName("Recuperação de senha (RN11)")
class RecuperacaoSenhaTest {

    private static final Instant CRIADO = Instant.parse("2027-02-01T12:00:00Z");

    private static RecuperacaoSenha codigo() {
        RecuperacaoSenha r = new RecuperacaoSenha();
        r.setCriadoEm(CRIADO);
        r.setExpiraEm(CRIADO.plus(RecuperacaoSenha.VALIDADE));
        return r;
    }

    @Test
    @DisplayName("vale 15 minutos, 5 tentativas e reenvio a cada 60 segundos")
    void limites() {
        assertThat(RecuperacaoSenha.VALIDADE).hasMinutes(15);
        assertThat(RecuperacaoSenha.MAXIMO_TENTATIVAS).isEqualTo(5);
        assertThat(RecuperacaoSenha.INTERVALO_REENVIO).hasSeconds(60);
    }

    @Test
    @DisplayName("é válido até expirar")
    void validade() {
        RecuperacaoSenha r = codigo();
        assertThat(r.estaValido(CRIADO.plusSeconds(899))).isTrue();
        assertThat(r.estaValido(CRIADO.plusSeconds(900))).isFalse();
    }

    @Test
    @DisplayName("deixa de valer depois de usado ou de 5 tentativas erradas")
    void usadoOuTentativas() {
        RecuperacaoSenha r = codigo();
        r.setTentativas(5);
        assertThat(r.estaValido(CRIADO)).isFalse();
        RecuperacaoSenha u = codigo();
        u.setUsado(true);
        assertThat(u.estaValido(CRIADO)).isFalse();
    }

    @Test
    @DisplayName("só permite pedir outro código depois de 1 minuto")
    void reenvio() {
        RecuperacaoSenha r = codigo();
        assertThat(r.permiteReenvio(CRIADO.plusSeconds(59))).isFalse();
        assertThat(r.permiteReenvio(CRIADO.plusSeconds(60))).isTrue();
    }

    @Test
    @DisplayName("o e-mail não é enviado sem a chave do serviço configurada")
    void semConfiguracao() {
        EmailService email = new EmailService("", "", "UTM");
        assertThat(email.configurado()).isFalse();
        assertThat(email.enviar("ana@utm.edu.br", "Ana", "Assunto", "<p>oi</p>")).isFalse();
    }

    @Test
    @DisplayName("o corpo da mensagem é escapado corretamente para JSON")
    void escapeJson() {
        assertThat(EmailService.json("Olá \"Ana\"\n<b>\\</b>\t")).isEqualTo("\"Olá \\\"Ana\\\"\\n<b>\\\\</b>\\t\"");
        assertThat(EmailService.json(null)).isEqualTo("\"\"");
    }
}
