package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.TipoMatricula;

public record AlunoResumo(String id, String nome, String matricula, String email, TipoMatricula tipo) {
}
