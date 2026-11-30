package br.pucminas.matriculas.unitario;

import br.pucminas.matriculas.RelogioDeTeste;
import br.pucminas.matriculas.security.TentativasLogin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unitario")
@DisplayName("Bloqueio por tentativas de login (US01)")
class TentativasLoginTest {

    private RelogioDeTeste relogio;
    private TentativasLogin tentativas;

    @BeforeEach
    void preparar() {
        relogio = new RelogioDeTeste(LocalDateTime.of(2027, 2, 1, 10, 0));
        tentativas = new TentativasLogin(relogio);
    }

    private void falhar(String login, int vezes) {
        for (int i = 0; i < vezes; i++) tentativas.registrarFalha(login);
    }

    @Test
    @DisplayName("4 erros seguidos ainda deixam tentar")
    void quatroErros() {
        falhar("ana", 4);
        assertThatCode(() -> tentativas.verificar("ana")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("o 5º erro bloqueia o login por 5 minutos com status 429")
    void quintoErroBloqueia() {
        falhar("ana", 5);
        assertThatThrownBy(() -> tentativas.verificar("ana"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode().value()).isEqualTo(429))
                .hasMessageContaining("Tente de novo em 5 min");
    }

    @Test
    @DisplayName("o bloqueio acaba depois de 5 minutos")
    void bloqueioExpira() {
        falhar("ana", 5);
        relogio.avancar(Duration.ofMinutes(5).plusSeconds(1));
        assertThatCode(() -> tentativas.verificar("ana")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("o login não diferencia maiúsculas nem espaços")
    void chaveNormalizada() {
        falhar(" ANA ", 3);
        falhar("ana", 2);
        assertThatThrownBy(() -> tentativas.verificar("Ana")).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    @DisplayName("um login certo zera a contagem")
    void limpar() {
        falhar("ana", 4);
        tentativas.limpar("ana");
        falhar("ana", 4);
        assertThatCode(() -> tentativas.verificar("ana")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("os erros de um usuário não bloqueiam outro")
    void independentes() {
        falhar("ana", 5);
        assertThatCode(() -> tentativas.verificar("bruno")).doesNotThrowAnyException();
    }
}
