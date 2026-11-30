package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class DisciplinaService {

    private final MongoTemplate mongo;

    public DisciplinaService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public List<Disciplina> listar() {
        return mongo.find(new Query().with(Sort.by("codigo")), Disciplina.class);
    }

    public Disciplina buscar(String id) {
        Disciplina d = mongo.findById(id, Disciplina.class);
        if (d == null) throw AuthService.naoEncontrado("Disciplina não encontrada.");
        return d;
    }

    public Map<String, Disciplina> porIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) return Map.of();
        return mongo.find(query(where("id").in(ids)), Disciplina.class).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
    }

    public Disciplina criar(DisciplinaRequest req) {
        Disciplina d = new Disciplina();
        preencher(d, req);
        return mongo.insert(d);
    }

    public Disciplina atualizar(String id, DisciplinaRequest req) {
        Disciplina d = buscar(id);
        preencher(d, req);
        return mongo.save(d);
    }

    public void remover(String id) {
        Disciplina d = buscar(id);
        if (mongo.exists(query(where("disciplinaId").is(id)), Turma.class))
            throw AuthService.conflito("A disciplina " + d.getCodigo() + " está em um currículo e não pode ser excluída.");
        mongo.updateMulti(query(where("disciplinaIds").is(id)), new Update().pull("disciplinaIds", id), Curso.class);
        mongo.remove(d);
    }

    private void preencher(Disciplina d, DisciplinaRequest req) {
        String codigo = req.codigo().trim().toUpperCase();
        Disciplina mesmoCodigo = mongo.findOne(query(where("codigo").is(codigo)), Disciplina.class);
        if (mesmoCodigo != null && !Objects.equals(mesmoCodigo.getId(), d.getId()))
            throw AuthService.conflito("Já existe uma disciplina com o código " + codigo + ".");
        d.setCodigo(codigo);
        d.setNome(req.nome().trim());
        d.setCreditos(req.creditos());
        d.setValor(req.valor().setScale(2, RoundingMode.HALF_UP));
    }
}
