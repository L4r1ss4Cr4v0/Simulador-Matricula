package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.StatusMatricula;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

import static org.springframework.data.domain.Sort.by;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class AlunoService {

    private final MongoTemplate mongo;
    private final AuthService auth;

    public AlunoService(MongoTemplate mongo, AuthService auth) {
        this.mongo = mongo;
        this.auth = auth;
    }

    public List<Aluno> listar() {
        return mongo.find(query(where("perfil").is(Perfil.ALUNO)).with(by("nome")), Aluno.class);
    }

    public Aluno buscar(String id) {
        Aluno a = mongo.findOne(query(where("id").is(id).and("perfil").is(Perfil.ALUNO)), Aluno.class);
        if (a == null) throw AuthService.naoEncontrado("Aluno não encontrado.");
        return a;
    }

    public Aluno criar(AlunoRequest req) {
        Aluno a = new Aluno();
        preencher(a, req);
        return mongo.insert(a);
    }

    public Aluno atualizar(String id, AlunoRequest req) {
        Aluno a = buscar(id);
        if (!Objects.equals(a.getCursoId(), req.cursoId()) && temMatriculaAtiva(id))
            throw AuthService.conflito("O aluno tem matrículas ativas. Cancele-as antes de trocar o curso.");
        preencher(a, req);
        return mongo.save(a);
    }

    public void remover(String id) {
        Aluno a = buscar(id);
        if (mongo.exists(query(where("alunoId").is(id)), Matricula.class))
            throw AuthService.conflito(a.getNome() + " tem histórico de matrículas e não pode ser excluído.");
        mongo.remove(a);
    }

    private boolean temMatriculaAtiva(String alunoId) {
        return mongo.exists(query(where("alunoId").is(alunoId).and("status").is(StatusMatricula.ATIVA)), Matricula.class);
    }

    private void preencher(Aluno a, AlunoRequest req) {
        if (!mongo.exists(query(where("id").is(req.cursoId())), Curso.class))
            throw AuthService.erro("Escolha um curso válido.");
        String ra = req.matricula().trim();
        Aluno mesmoRa = mongo.findOne(query(where("perfil").is(Perfil.ALUNO).and("matricula").is(ra)), Aluno.class);
        if (mesmoRa != null && !Objects.equals(mesmoRa.getId(), a.getId()))
            throw AuthService.conflito("Já existe um aluno com a matrícula " + ra + ".");
        auth.definirCredenciais(a, req.login(), req.senha());
        a.setNome(req.nome().trim());
        a.setEmail(req.email() == null || req.email().isBlank() ? null : req.email().trim().toLowerCase());
        a.setMatricula(ra);
        a.setCursoId(req.cursoId());
    }
}
