package br.pucminas.matriculas.security;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TentativasLogin {

    private static final int MAXIMO_FALHAS = 5;
    private static final Duration BLOQUEIO = Duration.ofMinutes(5);

    private record Registro(int falhas, Instant bloqueadoAte) {
    }

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();
    private final Clock relogio;

    public TentativasLogin(Clock relogio) {
        this.relogio = relogio;
    }

    public void verificar(String login) {
        Registro r = registros.get(chave(login));
        if (r != null && r.bloqueadoAte() != null && relogio.instant().isBefore(r.bloqueadoAte())) {
            long segundos = Duration.between(relogio.instant(), r.bloqueadoAte()).toSeconds();
            long minutos = Math.max(1, (segundos + 59) / 60);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas erradas. Tente de novo em " + minutos + " min.");
        }
    }

    public void registrarFalha(String login) {
        registros.compute(chave(login), (k, r) -> {
            int falhas = (r == null || r.bloqueadoAte() != null ? 0 : r.falhas()) + 1;
            return falhas >= MAXIMO_FALHAS
                    ? new Registro(0, relogio.instant().plus(BLOQUEIO))
                    : new Registro(falhas, null);
        });
    }

    public void limpar(String login) {
        registros.remove(chave(login));
    }

    private static String chave(String login) {
        return login == null ? "" : login.trim().toLowerCase();
    }
}
