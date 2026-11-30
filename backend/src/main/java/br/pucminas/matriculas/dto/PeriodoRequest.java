package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public record PeriodoRequest(
        @NotBlank(message = "Informe o semestre.")
        @Pattern(regexp = "\\d{4}/[12]", message = "Use o formato AAAA/1 ou AAAA/2 para o semestre.") String semestre,
        @NotNull(message = "Informe o início do período.") LocalDateTime inicio,
        @NotNull(message = "Informe o fim do período.") LocalDateTime fim) {
}
