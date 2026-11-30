package br.pucminas.matriculas.unitario;

import br.pucminas.matriculas.RelogioDeTeste;
import br.pucminas.matriculas.dto.SessaoResponse;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.security.TentativasLogin;
import br.pucminas.matriculas.security.TokenService;
import br.pucminas.matriculas.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unitario")
@DisplayName("AuthService (RF01, US01, US04, RN08)")
class AuthServiceTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private MongoTemplate mongo;
    private TokenService tokens;
    private AuthService auth;

    @BeforeEach
    void preparar() {
        mongo = mock(MongoTemplate.class);
        tokens = mock(TokenService.class);
        auth = new AuthService(mongo, encoder, tokens, new TentativasLogin(new RelogioDeTeste(LocalDateTime.now())));
    }

    private void existe(Usuario u) {
        when(mongo.findOne(any(Query.class), eq(Usuario.class))).thenReturn(u);
    }

    private static void comStatus(Throwable e, int codigo) {
        assertThat(e).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) e).getStatusCode().value()).isEqualTo(codigo);
    }

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("senha certa gera a sessão do usuário")
        void senhaCerta() {
            Aluno a = new Aluno();
            a.setId("a1");
            a.setSenha(encoder.encode("senha123"));
            existe(a);
            SessaoResponse sessao = new SessaoResponse("t", Instant.now(), a);
            when(tokens.gerar(a)).thenReturn(sessao);
            assertThat(auth.login("ana", "senha123")).isSameAs(sessao);
        }

        @Test
        @DisplayName("senha errada responde 401 sem gerar token")
        void senhaErrada() {
            Aluno a = new Aluno();
            a.setSenha(encoder.encode("senha123"));
            existe(a);
            assertThatThrownBy(() -> auth.login("ana", "outra123"))
                    .satisfies(e -> comStatus(e, 401))
                    .hasMessageContaining("Usuário ou senha inválidos.");
            verify(tokens, never()).gerar(any());
        }

        @Test
        @DisplayName("usuário inexistente responde a mesma mensagem da senha errada")
        void usuarioInexistente() {
            existe(null);
            assertThatThrownBy(() -> auth.login("ninguem", "senha123"))
                    .satisfies(e -> comStatus(e, 401))
                    .hasMessageContaining("Usuário ou senha inválidos.");
        }

        @Test
        @DisplayName("depois de 5 erros nem a senha certa entra (429)")
        void bloqueio() {
            Aluno a = new Aluno();
            a.setSenha(encoder.encode("senha123"));
            existe(a);
            for (int i = 0; i < 5; i++) {
                assertThatThrownBy(() -> auth.login("ana", "errada12")).isInstanceOf(ResponseStatusException.class);
            }
            assertThatThrownBy(() -> auth.login("ana", "senha123")).satisfies(e -> comStatus(e, 429));
        }
    }

    @Nested
    @DisplayName("definirCredenciais")
    class Credenciais {

        @Test
        @DisplayName("guarda o login em minúsculas e a senha só como hash BCrypt")
        void hash() {
            existe(null);
            Aluno a = new Aluno();
            auth.definirCredenciais(a, "  Ana.Souza ", "segura123");
            assertThat(a.getLogin()).isEqualTo("ana.souza");
            assertThat(a.getSenha()).startsWith("$2").isNotEqualTo("segura123");
            assertThat(encoder.matches("segura123", a.getSenha())).isTrue();
        }

        @ParameterizedTest(name = "senha \"{0}\" é recusada")
        @ValueSource(strings = {"curta1", "somenteletras", "12345678"})
        @DisplayName("a senha precisa ter 8 caracteres, letras e números")
        void senhaFraca(String senha) {
            existe(null);
            assertThatThrownBy(() -> auth.definirCredenciais(new Aluno(), "ana", senha))
                    .satisfies(e -> comStatus(e, 400))
                    .hasMessageContaining("pelo menos 8 caracteres");
        }

        @ParameterizedTest(name = "login \"{0}\" é recusado")
        @ValueSource(strings = {"ab", "ana souza", "ana@x", ""})
        @DisplayName("o login tem de 3 a 40 caracteres simples")
        void loginInvalido(String login) {
            assertThatThrownBy(() -> auth.definirCredenciais(new Aluno(), login, "segura123"))
                    .satisfies(e -> comStatus(e, 400));
        }

        @Test
        @DisplayName("um login já usado por outra pessoa responde 409")
        void loginEmUso() {
            Professor outro = new Professor();
            outro.setId("p1");
            existe(outro);
            Aluno a = new Aluno();
            a.setId("a1");
            assertThatThrownBy(() -> auth.definirCredenciais(a, "carlos", "segura123"))
                    .satisfies(e -> comStatus(e, 409));
        }

        @Test
        @DisplayName("no cadastro a senha é obrigatória")
        void senhaObrigatoriaNoCadastro() {
            existe(null);
            assertThatThrownBy(() -> auth.definirCredenciais(new Aluno(), "ana", " "))
                    .satisfies(e -> comStatus(e, 400))
                    .hasMessageContaining("Informe a senha");
        }

        @Test
        @DisplayName("na edição, senha em branco mantém a senha atual")
        void edicaoSemSenha() {
            Aluno a = new Aluno();
            a.setId("a1");
            a.setSenha(encoder.encode("antiga123"));
            existe(a);
            String antes = a.getSenha();
            auth.definirCredenciais(a, "ana", "");
            assertThat(a.getSenha()).isEqualTo(antes);
        }
    }

    @Test
    @DisplayName("usuário inexistente por id responde 404")
    void usuarioPorId() {
        when(mongo.findById("x", Usuario.class)).thenReturn(null);
        assertThatThrownBy(() -> auth.usuario("x")).satisfies(e -> comStatus(e, 404));
    }
}
