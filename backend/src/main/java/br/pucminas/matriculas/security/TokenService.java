package br.pucminas.matriculas.security;

import br.pucminas.matriculas.dto.SessaoResponse;
import br.pucminas.matriculas.model.Usuario;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.stereotype.Component;

@Component
public class TokenService {

    private final JwtEncoder encoder;

    public TokenService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public SessaoResponse gerar(Usuario usuario) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
