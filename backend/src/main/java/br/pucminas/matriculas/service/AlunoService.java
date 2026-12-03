package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.RecuperacaoSenha;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.security.TentativasLogin;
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
    private final TurmaService turmas;
    private final TentativasLogin tentativas;

    public AlunoService(MongoTemplate mongo, AuthService auth, TurmaService turmas, TentativasLogin tentativas) {
        this.mongo = mongo;
        this.auth = auth;
        this.turmas = turmas;
        this.tentativas = tentativas;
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

    /** Exclui o aluno e, em cascata, tudo o que é dele: matrículas, cobranças e códigos de recuperação de senha. */
    public void remover(String id) {
        Aluno a = buscar(id);
        List<Matricula> ativas = mongo.find(
                query(where("alunoId").is(id).and("status").is(StatusMatricula.ATIVA)), Matricula.class);
        mongo.remove(query(where("alunoId").is(id)), Matricula.class);
        ativas.forEach(m -> turmas.liberarVaga(m.getTurmaId()));
        mongo.remove(query(where("alunoId").is(id)), Cobranca.class);
        mongo.remove(query(where("usuarioId").is(id)), RecuperacaoSenha.class);
        mongo.remove(a);
        tentativas.limpar(a.getLogin());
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
