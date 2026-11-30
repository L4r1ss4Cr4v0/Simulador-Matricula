package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AlunoRequest(
        @NotBlank(message = "Informe o nome do aluno.") String nome,
        @Email(message = "Informe um e-mail válido.") String email,
        @NotBlank(message = "Informe o usuário de acesso.") String login,
        String senha,
        @NotBlank(message = "Informe a matrícula (RA) do aluno.") String matricula,
        @NotBlank(message = "Escolha o curso do aluno.") String cursoId) {
}
