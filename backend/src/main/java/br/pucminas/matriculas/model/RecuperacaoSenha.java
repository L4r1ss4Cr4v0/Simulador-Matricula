package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Duration;
import java.time.Instant;

@Document("recuperacoes_senha")
public class RecuperacaoSenha {

    public static final Duration VALIDADE = Duration.ofMinutes(15);
    public static final Duration INTERVALO_REENVIO = Duration.ofSeconds(60);
    public static final int MAXIMO_TENTATIVAS = 5;

    @Id
    private String id;
    @Indexed
    private String usuarioId;
    private String codigoHash;
    private Instant criadoEm;
    private Instant expiraEm;
    private int tentativas;
    private boolean usado;

    public boolean estaValido(Instant agora) {
        return !usado && agora.isBefore(expiraEm) && tentativas < MAXIMO_TENTATIVAS;
    }

    public boolean permiteReenvio(Instant agora) {
        return !agora.isBefore(criadoEm.plus(INTERVALO_REENVIO));
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
    public String getCodigoHash() { return codigoHash; }
    public void setCodigoHash(String codigoHash) { this.codigoHash = codigoHash; }
    public Instant getCriadoEm() { return criadoEm; }
    public void setCriadoEm(Instant criadoEm) { this.criadoEm = criadoEm; }
    public Instant getExpiraEm() { return expiraEm; }
    public void setExpiraEm(Instant expiraEm) { this.expiraEm = expiraEm; }
    public int getTentativas() { return tentativas; }
    public void setTentativas(int tentativas) { this.tentativas = tentativas; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}
