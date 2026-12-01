package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.RecuperacaoSenha;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.security.TentativasLogin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;

import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.data.domain.Sort.by;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class RecuperacaoSenhaService {

    public static final String MENSAGEM_ENVIO =
            "Se houver uma conta com esses dados e um e-mail cadastrado, enviamos um código para ele. O código vale por 15 minutos.";
    public static final String MENSAGEM_SUCESSO = "Senha redefinida. Entre com a nova senha.";
    private static final String CODIGO_INVALIDO = "Código inválido ou expirado. Confira o código ou peça um novo.";

    private static final Logger log = LoggerFactory.getLogger(RecuperacaoSenhaService.class);

    private final MongoTemplate mongo;
    private final PasswordEncoder encoder;
    private final AuthService auth;
    private final EmailService email;
    private final TentativasLogin tentativas;
    private final Clock relogio;
    private final boolean codigoNoLog;
    private final SecureRandom aleatorio = new SecureRandom();

    public RecuperacaoSenhaService(MongoTemplate mongo, PasswordEncoder encoder, AuthService auth, EmailService email,
                                   TentativasLogin tentativas, Clock relogio,
                                   @Value("${app.email.log-codigo}") boolean codigoNoLog) {
        this.mongo = mongo;
        this.encoder = encoder;
        this.auth = auth;
        this.email = email;
        this.tentativas = tentativas;
        this.relogio = relogio;
        this.codigoNoLog = codigoNoLog;
    }

    public String solicitar(String identificacao) {
        Usuario usuario = encontrar(identificacao);
        if (usuario == null || usuario.getEmail() == null || usuario.getEmail().isBlank()) return MENSAGEM_ENVIO;

        Instant agora = relogio.instant();
        RecuperacaoSenha anterior = ultima(usuario.getId());
        if (anterior != null && !anterior.isUsado() && !anterior.permiteReenvio(agora)) return MENSAGEM_ENVIO;

        mongo.remove(query(where("usuarioId").is(usuario.getId())), RecuperacaoSenha.class);
        String codigo = String.format("%06d", aleatorio.nextInt(1_000_000));
        RecuperacaoSenha r = new RecuperacaoSenha();
        r.setUsuarioId(usuario.getId());
        r.setCodigoHash(encoder.encode(codigo));
        r.setCriadoEm(agora);
        r.setExpiraEm(agora.plus(RecuperacaoSenha.VALIDADE));
        mongo.insert(r);

        boolean enviado = email.enviar(usuario.getEmail(), usuario.getNome(),
                "Código para redefinir sua senha · UTM", mensagem(usuario.getNome(), codigo));
        if (!enviado && codigoNoLog)
            log.warn("[somente desenvolvimento] Código de recuperação de {}: {}", usuario.getLogin(), codigo);
        return MENSAGEM_ENVIO;
    }

    public String redefinir(String identificacao, String codigo, String novaSenha) {
        Usuario usuario = encontrar(identificacao);
        RecuperacaoSenha r = usuario == null ? null : ultima(usuario.getId());
        Instant agora = relogio.instant();
        if (r == null || !r.estaValido(agora)) throw AuthService.erro(CODIGO_INVALIDO);

        if (!encoder.matches(codigo, r.getCodigoHash())) {
            RecuperacaoSenha errada = mongo.findAndModify(query(where("id").is(r.getId())), new Update().inc("tentativas", 1),
                    FindAndModifyOptions.options().returnNew(true), RecuperacaoSenha.class);
            throw AuthService.erro(errada != null && errada.getTentativas() >= RecuperacaoSenha.MAXIMO_TENTATIVAS
                    ? "Código inválido. Depois de 5 tentativas erradas ele deixa de valer: peça um novo código."
                    : CODIGO_INVALIDO);
        }

        auth.definirCredenciais(usuario, usuario.getLogin(), novaSenha);
        RecuperacaoSenha usada = mongo.findAndModify(query(where("id").is(r.getId()).and("usado").is(false)),
                Update.update("usado", true), FindAndModifyOptions.options().returnNew(true), RecuperacaoSenha.class);
        if (usada == null) throw AuthService.erro(CODIGO_INVALIDO);

        mongo.save(usuario);
        tentativas.limpar(usuario.getLogin());
        log.info("Senha redefinida por código de e-mail: {}", usuario.getLogin());
        return MENSAGEM_SUCESSO;
    }

    private Usuario encontrar(String identificacao) {
        String valor = identificacao == null ? "" : identificacao.trim().toLowerCase();
        if (valor.isEmpty()) return null;
        String campo = valor.contains("@") ? "email" : "login";
        return mongo.findOne(query(where(campo).is(valor)), Usuario.class);
    }

    private RecuperacaoSenha ultima(String usuarioId) {
        return mongo.findOne(query(where("usuarioId").is(usuarioId)).with(by(DESC, "criadoEm")), RecuperacaoSenha.class);
    }

    private static String mensagem(String nome, String codigo) {
        String primeiroNome = nome == null ? "" : nome.split(" ")[0].replace("<", "").replace(">", "");
        return """
                <div style="font-family:Arial,sans-serif;color:#1c2320;max-width:480px">
                  <div style="border-top:4px solid #781d1c;padding-top:16px">
                    <p style="margin:0;color:#781d1c;font-weight:bold">Universidade Thales de Mileto</p>
                    <p style="margin:2px 0 20px;color:#6b6f6c;font-size:13px">Portal de matrículas</p>
                  </div>
                  <p>Olá, %s.</p>
                  <p>Use o código abaixo para redefinir sua senha. Ele vale por 15 minutos e só pode ser usado uma vez.</p>
                  <p style="font-size:32px;letter-spacing:8px;font-weight:bold;color:#0f432d;margin:24px 0">%s</p>
                  <p style="color:#6b6f6c;font-size:13px">Se você não pediu a troca de senha, ignore este e-mail: sua senha atual continua valendo.</p>
                </div>
                """.formatted(primeiroNome, codigo);
    }
}
