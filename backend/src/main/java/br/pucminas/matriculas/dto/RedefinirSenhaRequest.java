package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RedefinirSenhaRequest(
        @NotBlank(message = "Informe seu usuário ou e-mail.") String identificacao,
        @NotBlank(message = "Informe o código recebido por e-mail.")
        @Pattern(regexp = "\\d{6}", message = "O código tem 6 números.") String codigo,
        @NotBlank(message = "Informe a nova senha.") String novaSenha) {
}
