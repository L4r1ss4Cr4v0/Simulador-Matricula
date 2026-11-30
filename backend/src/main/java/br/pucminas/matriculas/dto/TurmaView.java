package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.StatusTurma;

public record TurmaView(
        String id,
        String semestre,
        String cursoNome,
        Disciplina disciplina,
        String professorId,
        String professorNome,
        int inscritos,
        int vagas,
        StatusTurma status) {
}
