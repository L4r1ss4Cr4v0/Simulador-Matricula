package br.pucminas.matriculas;

import br.pucminas.matriculas.service.EmailService;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailFalso extends EmailService {

    public record Enviado(String para, String nome, String assunto, String html) {
        public String codigo() {
            Matcher m = Pattern.compile(">(\\d{6})<").matcher(html);
            return m.find() ? m.group(1) : null;
        }
    }

    private final List<Enviado> enviados = new CopyOnWriteArrayList<>();

    public EmailFalso() {
        super("chave-de-teste", "nao-responda@utm.edu.br", "Universidade Thales de Mileto");
    }

    @Override
    public boolean enviar(String para, String nome, String assunto, String html) {
        enviados.add(new Enviado(para, nome, assunto, html));
        return true;
    }

    public List<Enviado> enviados() {
        return enviados;
    }

    public Enviado ultimo() {
        return enviados.isEmpty() ? null : enviados.getLast();
    }

    public void limpar() {
        enviados.clear();
    }
}
