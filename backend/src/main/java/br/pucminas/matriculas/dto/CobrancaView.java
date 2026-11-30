package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Cobranca;

public record CobrancaView(Cobranca cobranca, String alunoNome, String alunoMatricula) {
}
