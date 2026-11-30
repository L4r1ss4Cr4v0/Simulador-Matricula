package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record DisciplinaRequest(
        @NotBlank(message = "Informe o código da disciplina.") String codigo,
        @NotBlank(message = "Informe o nome da disciplina.") String nome,
        @Positive(message = "O número de créditos precisa ser maior que zero.") int creditos,
        @NotNull(message = "Informe o valor da disciplina.")
        @PositiveOrZero(message = "O valor não pode ser negativo.") BigDecimal valor) {
}
