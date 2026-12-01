package br.pucminas.matriculas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final URI BREVO = URI.create("https://api.brevo.com/v3/smtp/email");

    private final String chave;
    private final String remetente;
    private final String nomeRemetente;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public EmailService(@Value("${app.email.brevo-api-key}") String chave,
                        @Value("${app.email.remetente}") String remetente,
                        @Value("${app.email.remetente-nome}") String nomeRemetente) {
        this.chave = chave == null ? "" : chave.trim();
        this.remetente = remetente == null ? "" : remetente.trim();
        this.nomeRemetente = nomeRemetente;
    }

    public boolean configurado() {
        return !chave.isEmpty() && !remetente.isEmpty();
    }

    public boolean enviar(String para, String nome, String assunto, String html) {
        if (!configurado()) {
            log.warn("Envio de e-mail não configurado (BREVO_API_KEY e EMAIL_REMETENTE): mensagem para {} não enviada.", para);
            return false;
        }
        String corpo = "{\"sender\":{\"name\":" + json(nomeRemetente) + ",\"email\":" + json(remetente) + "},"
                + "\"to\":[{\"email\":" + json(para) + ",\"name\":" + json(nome) + "}],"
                + "\"subject\":" + json(assunto) + ",\"htmlContent\":" + json(html) + "}";
        HttpRequest req = HttpRequest.newBuilder(BREVO)
                .timeout(Duration.ofSeconds(15))
                .header("api-key", chave)
                .header("accept", "application/json")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();
        try {
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 == 2) return true;
            log.error("O serviço de e-mail recusou a mensagem para {}: HTTP {} {}", para, resp.statusCode(), resp.body());
        } catch (Exception e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            log.error("Falha ao enviar e-mail para {}: {}", para, e.getMessage());
        }
        return false;
    }

    public static String json(String texto) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : (texto == null ? "" : texto).toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
}
