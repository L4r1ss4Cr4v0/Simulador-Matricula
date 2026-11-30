package br.pucminas.matriculas.dto;

import java.util.List;

public record TurmaAlunosView(TurmaView turma, List<AlunoResumo> alunos) {
}
