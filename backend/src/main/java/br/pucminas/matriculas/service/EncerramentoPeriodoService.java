package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.PeriodoMatricula;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class EncerramentoPeriodoService {

    private final MongoTemplate mongo;
    private final PeriodoMatriculaService periodos;
    private final TurmaService turmas;
    private final MatriculaService matriculas;
    private final CobrancaService cobrancas;
    private final Clock relogio;

    public EncerramentoPeriodoService(MongoTemplate mongo, PeriodoMatriculaService periodos, TurmaService turmas,
                                      MatriculaService matriculas, CobrancaService cobrancas, Clock relogio) {
        this.mongo = mongo;
        this.periodos = periodos;
        this.turmas = turmas;
        this.matriculas = matriculas;
        this.cobrancas = cobrancas;
        this.relogio = relogio;
    }

    public PeriodoMatricula encerrar(String periodoId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void encerrarVencidos() {
        throw new UnsupportedOperationException("Não implementado");
    }
}
