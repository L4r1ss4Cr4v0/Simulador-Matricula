package br.pucminas.matriculas.model;

public enum TipoMatricula {
    OBRIGATORIA(4),
    OPTATIVA(2);

    private final int limite;

    TipoMatricula(int limite) {
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }
}
