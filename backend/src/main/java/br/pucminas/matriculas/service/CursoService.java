package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.model.Curso;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final MongoTemplate mongo;
    private final DisciplinaService disciplinas;

    public CursoService(MongoTemplate mongo, DisciplinaService disciplinas) {
        this.mongo = mongo;
        this.disciplinas = disciplinas;
    }

    public List<Curso> listar() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Curso buscar(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Curso criar(CursoRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Curso atualizar(String id, CursoRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void remover(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
