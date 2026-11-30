package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document("curriculos")
@CompoundIndex(name = "semestre_curso", def = "{'semestre': 1, 'cursoId': 1}", unique = true)
public class Curriculo {

    @Id
    private String id;
    private String semestre;
    private String cursoId;
    private List<String> turmaIds = new ArrayList<>();
    private Instant geradoEm;

    public void adicionarTurma(String turmaId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void removerTurma(String turmaId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
    public List<String> getTurmaIds() { return turmaIds; }
    public void setTurmaIds(List<String> turmaIds) { this.turmaIds = turmaIds; }
    public Instant getGeradoEm() { return geradoEm; }
    public void setGeradoEm(Instant geradoEm) { this.geradoEm = geradoEm; }
}
