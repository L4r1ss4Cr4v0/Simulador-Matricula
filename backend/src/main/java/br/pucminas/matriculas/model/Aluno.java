package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;

@TypeAlias("aluno")
public class Aluno extends Usuario {

    private String matricula;
    private String cursoId;

    public Aluno() {
        super(Perfil.ALUNO);
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
