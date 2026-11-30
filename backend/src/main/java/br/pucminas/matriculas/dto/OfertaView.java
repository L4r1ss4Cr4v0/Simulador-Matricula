package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.PeriodoMatricula;

import java.util.List;

public record OfertaView(
        PeriodoMatricula periodo,
        String cursoNome,
        List<TurmaView> turmas,
        List<MatriculaView> matriculas,
        int obrigatorias,
        int optativas,
        int limiteObrigatorias,
        int limiteOptativas) {
}
