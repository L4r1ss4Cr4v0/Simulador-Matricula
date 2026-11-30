package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.model.Aluno;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlunoService {

    private final MongoTemplate mongo;
    private final AuthService auth;

    public AlunoService(MongoTemplate mongo, AuthService auth) {
        this.mongo = mongo;
        this.auth = auth;
    }

    public List<Aluno> listar() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Aluno buscar(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Aluno criar(AlunoRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Aluno atualizar(String id, AlunoRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void remover(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
