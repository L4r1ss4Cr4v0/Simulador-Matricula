package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.SessaoResponse;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.security.TentativasLogin;
import br.pucminas.matriculas.security.TokenService;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.UUID;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class AuthService {

    private final MongoTemplate mongo;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final TentativasLogin tentativas;
    private final String hashFalso;

    public AuthService(MongoTemplate mongo, PasswordEncoder encoder, TokenService tokens, TentativasLogin tentativas) {
        this.mongo = mongo;
        this.encoder = encoder;
        this.tokens = tokens;
        this.tentativas = tentativas;
        this.hashFalso = encoder.encode(UUID.randomUUID().toString());
    }

    public SessaoResponse login(String login, String senha) {
        tentativas.verificar(login);
        Usuario usuario = mongo.findOne(query(where("login").is(normalizar(login))), Usuario.class);
        boolean confere = encoder.matches(senha, usuario == null ? hashFalso : usuario.getSenha());
        if (usuario == null || !confere) {
            tentativas.registrarFalha(login);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos.");
        }
        tentativas.limpar(login);
        return tokens.gerar(usuario);
    }

    public Usuario usuario(String id) {
        Usuario usuario = mongo.findById(id, Usuario.class);
        if (usuario == null) throw naoEncontrado("Usuário não encontrado.");
        return usuario;
    }

    public void definirCredenciais(Usuario usuario, String login, String senha) {
        String normalizado = normalizar(login);
        if (!normalizado.matches("[a-z0-9._-]{3,40}"))
            throw erro("O usuário deve ter de 3 a 40 caracteres: letras, números, ponto, hífen ou sublinhado.");
        Usuario dono = mongo.findOne(query(where("login").is(normalizado)), Usuario.class);
        if (dono != null && !Objects.equals(dono.getId(), usuario.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse usuário já está em uso.");
        usuario.setLogin(normalizado);

        boolean informada = senha != null && !senha.isBlank();
        if (!informada && usuario.getSenha() == null) throw erro("Informe a senha de acesso.");
        if (informada) {
            if (senha.length() < 8 || !senha.matches(".*[A-Za-z].*") || !senha.matches(".*\\d.*"))
                throw erro("A senha precisa ter pelo menos 8 caracteres, com letras e números.");
            usuario.setSenha(encoder.encode(senha));
        }
    }

    static String normalizar(String login) {
        return login == null ? "" : login.trim().toLowerCase();
    }

    static ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    static ResponseStatusException conflito(String mensagem) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }

    static ResponseStatusException naoEncontrado(String mensagem) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
    }
}
