package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CursoRequest(
        @NotBlank(message = "Informe o nome do curso.") String nome,
        @Positive(message = "O número de créditos precisa ser maior que zero.") int creditos,
        List<String> disciplinaIds) {
}
