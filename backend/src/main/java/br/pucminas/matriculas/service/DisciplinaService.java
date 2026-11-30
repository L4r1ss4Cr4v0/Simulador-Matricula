package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.model.Disciplina;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Service
public class DisciplinaService {

    private final MongoTemplate mongo;

    public DisciplinaService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public List<Disciplina> listar() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Disciplina buscar(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Map<String, Disciplina> porIds(Collection<String> ids) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Disciplina criar(DisciplinaRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Disciplina atualizar(String id, DisciplinaRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void remover(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
