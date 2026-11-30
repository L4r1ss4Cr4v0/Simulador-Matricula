package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Usuario;

import java.time.Instant;

public record SessaoResponse(String token, Instant expiraEm, Usuario usuario) {
}
