package br.pucminas.matriculas;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class RelogioDeTeste extends Clock {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private volatile Instant agora;

    public RelogioDeTeste(LocalDateTime inicio) {
        this.agora = inicio.atZone(FUSO).toInstant();
    }

    public void definir(LocalDateTime momento) {
        this.agora = momento.atZone(FUSO).toInstant();
    }

    public void avancar(Duration duracao) {
        this.agora = agora.plus(duracao);
    }

    public LocalDateTime agoraLocal() {
        return LocalDateTime.ofInstant(agora, FUSO);
    }

    @Override
    public ZoneId getZone() {
        return FUSO;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return agora;
    }
}
