package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Perfil;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class CursoService {

    private final MongoTemplate mongo;
    private final DisciplinaService disciplinas;

    public CursoService(MongoTemplate mongo, DisciplinaService disciplinas) {
        this.mongo = mongo;
        this.disciplinas = disciplinas;
    }

    public List<Curso> listar() {
        return mongo.find(new Query().with(Sort.by("nome")), Curso.class);
    }

    public Curso buscar(String id) {
        Curso c = mongo.findById(id, Curso.class);
        if (c == null) throw AuthService.naoEncontrado("Curso não encontrado.");
        return c;
    }

    public Curso criar(CursoRequest req) {
        Curso c = new Curso();
        preencher(c, req);
        return mongo.insert(c);
    }

    public Curso atualizar(String id, CursoRequest req) {
        Curso c = buscar(id);
        preencher(c, req);
        return mongo.save(c);
    }

    public void remover(String id) {
        Curso c = buscar(id);
        if (mongo.exists(query(where("perfil").is(Perfil.ALUNO).and("cursoId").is(id)), Aluno.class))
            throw AuthService.conflito("O curso " + c.getNome() + " tem alunos e não pode ser excluído.");
        if (mongo.exists(query(where("cursoId").is(id)), Curriculo.class))
            throw AuthService.conflito("O curso " + c.getNome() + " já tem currículo gerado e não pode ser excluído.");
        mongo.remove(c);
    }

    private void preencher(Curso c, CursoRequest req) {
        List<String> ids = req.disciplinaIds() == null ? List.of() : new ArrayList<>(new LinkedHashSet<>(req.disciplinaIds()));
        if (disciplinas.porIds(ids).size() != ids.size())
            throw AuthService.erro("Alguma disciplina escolhida não existe mais. Atualize a página.");
        c.setNome(req.nome().trim());
        c.setCreditos(req.creditos());
        c.setDisciplinaIds(ids);
    }
}
