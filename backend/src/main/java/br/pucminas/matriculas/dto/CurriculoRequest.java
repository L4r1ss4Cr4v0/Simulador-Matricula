package br.pucminas.matriculas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record CurriculoRequest(
        @NotBlank(message = "Informe o semestre.")
        @Pattern(regexp = "\\d{4}/[12]", message = "Use o formato AAAA/1 ou AAAA/2 para o semestre.") String semestre,
        @NotBlank(message = "Escolha o curso.") String cursoId,
        @NotEmpty(message = "Inclua pelo menos uma disciplina no currículo.") List<@Valid TurmaRequest> turmas) {
}
