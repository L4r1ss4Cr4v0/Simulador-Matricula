package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CobrancaView;
import br.pucminas.matriculas.model.Cobranca;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

@Service
public class CobrancaService {

    private final MongoTemplate mongo;
    private final DisciplinaService disciplinas;
    private final Clock relogio;

    public CobrancaService(MongoTemplate mongo, DisciplinaService disciplinas, Clock relogio) {
        this.mongo = mongo;
        this.disciplinas = disciplinas;
        this.relogio = relogio;
    }

    public Cobranca notificar(String alunoId, String semestre) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public List<CobrancaView> listar(String semestre) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public List<Cobranca> doAluno(String alunoId) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
