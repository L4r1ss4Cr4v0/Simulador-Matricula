package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaView;
import br.pucminas.matriculas.dto.OfertaView;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.Set;

@Service
public class MatriculaService {

    private final MongoTemplate mongo;
    private final PeriodoMatriculaService periodos;
    private final CurriculoService curriculos;
    private final TurmaService turmas;
    private final CobrancaService cobrancas;
    private final Clock relogio;

    public MatriculaService(MongoTemplate mongo, PeriodoMatriculaService periodos, CurriculoService curriculos,
                            TurmaService turmas, CobrancaService cobrancas, Clock relogio) {
        this.mongo = mongo;
        this.periodos = periodos;
        this.curriculos = curriculos;
        this.turmas = turmas;
        this.cobrancas = cobrancas;
        this.relogio = relogio;
    }

    public OfertaView oferta(String alunoId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public List<MatriculaView> minhas(String alunoId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public MatriculaView matricular(String alunoId, MatriculaRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public MatriculaView cancelar(String alunoId, String matriculaId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Set<String> cancelarPorTurma(String turmaId) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
