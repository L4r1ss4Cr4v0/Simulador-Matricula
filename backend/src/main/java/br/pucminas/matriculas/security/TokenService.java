package br.pucminas.matriculas.security;

import br.pucminas.matriculas.dto.SessaoResponse;
import br.pucminas.matriculas.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class TokenService {

    private final JwtEncoder encoder;
    private final Clock relogio;
    private final Duration validade;

    public TokenService(JwtEncoder encoder, Clock relogio, @Value("${app.jwt.validade-horas}") long horas) {
        this.encoder = encoder;
        this.relogio = relogio;
        this.validade = Duration.ofHours(horas);
    }

    public SessaoResponse gerar(Usuario usuario) {
        Instant agora = relogio.instant().truncatedTo(ChronoUnit.SECONDS);
        Instant expira = agora.plus(validade);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("simulador-matricula")
                .issuedAt(agora)
                .expiresAt(expira)
                .subject(usuario.getId())
                .claim("perfil", usuario.getPerfil().name())
                .claim("nome", usuario.getNome())
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new SessaoResponse(token, expira, usuario);
    }
}
