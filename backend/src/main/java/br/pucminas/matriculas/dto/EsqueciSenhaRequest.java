package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record EsqueciSenhaRequest(
        @NotBlank(message = "Informe seu usuário ou e-mail.") String identificacao) {
}
