package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("periodos")
public class PeriodoMatricula {

    @Id
    private String id;
    @Indexed(unique = true)
    private String semestre;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private boolean encerrado;
    private LocalDateTime encerradoEm;

    public boolean estaAberto(LocalDateTime agora) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public boolean venceu(LocalDateTime agora) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void encerrar(LocalDateTime agora) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }
    public boolean isEncerrado() { return encerrado; }
    public void setEncerrado(boolean encerrado) { this.encerrado = encerrado; }
    public LocalDateTime getEncerradoEm() { return encerradoEm; }
    public void setEncerradoEm(LocalDateTime encerradoEm) { this.encerradoEm = encerradoEm; }
}
