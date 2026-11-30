package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProfessorRequest(
        @NotBlank(message = "Informe o nome do professor.") String nome,
        @Email(message = "Informe um e-mail válido.") String email,
        @NotBlank(message = "Informe o usuário de acesso.") String login,
        String senha,
        String titulacao) {
}
