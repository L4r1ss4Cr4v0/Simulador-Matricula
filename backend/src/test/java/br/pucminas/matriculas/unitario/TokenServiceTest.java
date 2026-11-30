package br.pucminas.matriculas.unitario;

import br.pucminas.matriculas.RelogioDeTeste;
import br.pucminas.matriculas.dto.SessaoResponse;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.security.SecurityConfig;
import br.pucminas.matriculas.security.TokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unitario")
@DisplayName("Token JWT (RF01, RN08)")
class TokenServiceTest {

    private static final String SEGREDO = "segredo-de-teste-com-mais-de-32-caracteres";

    private final RelogioDeTeste relogio = new RelogioDeTeste(LocalDateTime.now());
    private final SecurityConfig config = new SecurityConfig(SEGREDO, "http://localhost:5173");
    private final TokenService tokens = new TokenService(config.jwtEncoder(), relogio, 8);
    private final JwtDecoder decoder = config.jwtDecoder();

    private static Aluno aluno() {
        Aluno a = new Aluno();
        a.setId("aluno-1");
        a.setNome("Ana Souza");
        return a;
    }

    @Test
    @DisplayName("o token leva o id do usuário, o perfil e vale 8 horas")
    void conteudo() {
        SessaoResponse s = tokens.gerar(aluno());
        Jwt jwt = decoder.decode(s.token());
        assertThat(jwt.getSubject()).isEqualTo("aluno-1");
        assertThat(jwt.getClaimAsString("perfil")).isEqualTo("ALUNO");
        assertThat(jwt.getClaimAsString("nome")).isEqualTo("Ana Souza");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofHours(8));
        assertThat(s.expiraEm()).isEqualTo(jwt.getExpiresAt());
    }

    @Test
    @DisplayName("um token alterado é recusado")
    void adulterado() {
        String token = tokens.gerar(aluno()).token();
        String[] partes = token.split("\\.");
        String outroPayload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"aluno-1\",\"perfil\":\"SECRETARIA\"}".getBytes());
        assertThatThrownBy(() -> decoder.decode(partes[0] + "." + outroPayload + "." + partes[2]))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("um token assinado com outra chave é recusado")
    void outraChave() {
        SecurityConfig outra = new SecurityConfig("outro-segredo-tambem-com-mais-de-32-caracteres", "");
        String token = new TokenService(outra.jwtEncoder(), relogio, 8).gerar(aluno()).token();
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("um token vencido é recusado")
    void vencido() {
        relogio.definir(LocalDateTime.now().minusHours(9));
        String token = tokens.gerar(aluno()).token();
        assertThat(Instant.now()).isAfter(decoderSemValidar(token));
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    private static Instant decoderSemValidar(String token) {
        String payload = new String(java.util.Base64.getUrlDecoder().decode(token.split("\\.")[1]));
        long exp = Long.parseLong(payload.replaceAll(".*\"exp\":(\\d+).*", "$1"));
        return Instant.ofEpochSecond(exp);
    }
}
