package br.pucminas.matriculas.dto;

import java.time.Instant;
import java.util.List;

public record CurriculoView(
        String id,
        String semestre,
        String cursoId,
        String cursoNome,
        List<TurmaView> turmas,
        Instant geradoEm,
        boolean editavel) {
}
