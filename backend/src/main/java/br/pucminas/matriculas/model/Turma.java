package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("turmas")
public class Turma {

    public static final int MAXIMO_ALUNOS = 60;
    public static final int MINIMO_ALUNOS = 3;

    @Id
    private String id;
    @Indexed
    private String semestre;
    private String disciplinaId;
    @Indexed
    private String professorId;
    private int inscritos;
    private StatusTurma status = StatusTurma.ABERTA;

    public boolean aceitaInscricoes() {
        return status == StatusTurma.ABERTA && inscritos < MAXIMO_ALUNOS;
    }

    public int getVagas() {
        return Math.max(0, MAXIMO_ALUNOS - inscritos);
    }

    public void consolidar() {
        if (status == StatusTurma.ABERTA || status == StatusTurma.LOTADA)
            status = inscritos >= MINIMO_ALUNOS ? StatusTurma.ATIVA : StatusTurma.CANCELADA;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public int getInscritos() { return inscritos; }
    public void setInscritos(int inscritos) { this.inscritos = inscritos; }
    public StatusTurma getStatus() { return status; }
    public void setStatus(StatusTurma status) { this.status = status; }
}
