package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.SessaoResponse;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.security.TentativasLogin;
import br.pucminas.matriculas.security.TokenService;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final MongoTemplate mongo;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final TentativasLogin tentativas;

    public AuthService(MongoTemplate mongo, PasswordEncoder encoder, TokenService tokens, TentativasLogin tentativas) {
        this.mongo = mongo;
        this.encoder = encoder;
        this.tokens = tokens;
        this.tentativas = tentativas;
    }

    public SessaoResponse login(String login, String senha) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Usuario usuario(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void definirCredenciais(Usuario usuario, String login, String senha) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
