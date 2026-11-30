package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.TurmaAlunosView;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.domain.Sort.by;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class ProfessorService {

    private final MongoTemplate mongo;
    private final AuthService auth;

    public ProfessorService(MongoTemplate mongo, AuthService auth) {
        this.mongo = mongo;
        this.auth = auth;
    }

    public List<Professor> listar() {
        return mongo.find(query(where("perfil").is(Perfil.PROFESSOR)).with(by("nome")), Professor.class);
    }

    public Professor buscar(String id) {
        Professor p = mongo.findOne(query(where("id").is(id).and("perfil").is(Perfil.PROFESSOR)), Professor.class);
        if (p == null) throw AuthService.naoEncontrado("Professor não encontrado.");
        return p;
    }

    public Professor criar(ProfessorRequest req) {
        Professor p = new Professor();
        preencher(p, req);
        return mongo.insert(p);
    }

    public Professor atualizar(String id, ProfessorRequest req) {
        Professor p = buscar(id);
        preencher(p, req);
        return mongo.save(p);
    }

    public void remover(String id) {
        Professor p = buscar(id);
        if (mongo.exists(query(where("professorId").is(id)), Turma.class))
            throw AuthService.conflito(p.getNome() + " leciona turmas e não pode ser excluído.");
        mongo.remove(p);
    }

    public List<TurmaAlunosView> turmasComAlunos(String professorId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    private void preencher(Professor p, ProfessorRequest req) {
        auth.definirCredenciais(p, req.login(), req.senha());
        p.setNome(req.nome().trim());
        p.setEmail(req.email() == null || req.email().isBlank() ? null : req.email().trim().toLowerCase());
        p.setTitulacao(req.titulacao() == null || req.titulacao().isBlank() ? null : req.titulacao().trim());
    }
}
