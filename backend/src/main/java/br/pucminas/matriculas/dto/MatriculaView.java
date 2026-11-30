package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

import java.time.Instant;

public record MatriculaView(
        String id,
        String semestre,
        TipoMatricula tipo,
        StatusMatricula status,
        Instant criadaEm,
        Instant canceladaEm,
        TurmaView turma) {
}
