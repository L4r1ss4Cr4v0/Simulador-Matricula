package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("matriculas")
@CompoundIndex(name = "aluno_semestre", def = "{'alunoId': 1, 'semestre': 1}")
public class Matricula {

    @Id
    private String id;
    private String alunoId;
    @Indexed
    private String turmaId;
    private String disciplinaId;
    private String semestre;
    private TipoMatricula tipo;
    private StatusMatricula status = StatusMatricula.ATIVA;
    private Instant criadaEm;
    private Instant canceladaEm;

    public boolean estaAtiva() {
        return status == StatusMatricula.ATIVA;
    }

    public void cancelar(Instant quando) {
        this.status = StatusMatricula.CANCELADA;
        this.canceladaEm = quando;
    }

    public void cancelarPorTurma(Instant quando) {
        this.status = StatusMatricula.TURMA_CANCELADA;
        this.canceladaEm = quando;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getTurmaId() { return turmaId; }
    public void setTurmaId(String turmaId) { this.turmaId = turmaId; }
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public TipoMatricula getTipo() { return tipo; }
    public void setTipo(TipoMatricula tipo) { this.tipo = tipo; }
    public StatusMatricula getStatus() { return status; }
    public void setStatus(StatusMatricula status) { this.status = status; }
    public Instant getCriadaEm() { return criadaEm; }
    public void setCriadaEm(Instant criadaEm) { this.criadaEm = criadaEm; }
    public Instant getCanceladaEm() { return canceladaEm; }
    public void setCanceladaEm(Instant canceladaEm) { this.canceladaEm = canceladaEm; }
}
