package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;

@TypeAlias("professor")
public class Professor extends Usuario {

    private String titulacao;

    public Professor() {
        super(Perfil.PROFESSOR);
    }

    public String getTitulacao() { return titulacao; }
    public void setTitulacao(String titulacao) { this.titulacao = titulacao; }
}
