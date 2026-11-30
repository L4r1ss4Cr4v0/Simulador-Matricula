package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.TurmaAlunosView;
import br.pucminas.matriculas.model.Professor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorService {

    private final MongoTemplate mongo;
    private final AuthService auth;

    public ProfessorService(MongoTemplate mongo, AuthService auth) {
        this.mongo = mongo;
        this.auth = auth;
    }

    public List<Professor> listar() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Professor buscar(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Professor criar(ProfessorRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Professor atualizar(String id, ProfessorRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void remover(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public List<TurmaAlunosView> turmasComAlunos(String professorId) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
