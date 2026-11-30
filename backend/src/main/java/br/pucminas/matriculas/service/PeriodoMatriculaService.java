package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.model.PeriodoMatricula;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

@Service
public class PeriodoMatriculaService {

    private final MongoTemplate mongo;
    private final Clock relogio;

    public PeriodoMatriculaService(MongoTemplate mongo, Clock relogio) {
        this.mongo = mongo;
        this.relogio = relogio;
    }

    public List<PeriodoMatricula> listar() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Optional<PeriodoMatricula> aberto() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Optional<PeriodoMatricula> doSemestre(String semestre) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public PeriodoMatricula criar(PeriodoRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
