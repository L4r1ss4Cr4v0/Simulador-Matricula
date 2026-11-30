package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CobrancaView;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.ItemCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.data.domain.Sort.by;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class CobrancaService {

    private static final Logger log = LoggerFactory.getLogger(CobrancaService.class);

    private final MongoTemplate mongo;
    private final DisciplinaService disciplinas;
    private final Clock relogio;
    private final Map<String, Object> travas = new ConcurrentHashMap<>();

    public CobrancaService(MongoTemplate mongo, DisciplinaService disciplinas, Clock relogio) {
        this.mongo = mongo;
        this.disciplinas = disciplinas;
        this.relogio = relogio;
    }

    public Cobranca notificar(String alunoId, String semestre) {
        synchronized (travas.computeIfAbsent(alunoId + "|" + semestre, k -> new Object())) {
            return recalcular(alunoId, semestre);
        }
    }

    private Cobranca recalcular(String alunoId, String semestre) {
        List<Matricula> ativas = mongo.find(query(where("alunoId").is(alunoId).and("semestre").is(semestre)
                .and("status").is(StatusMatricula.ATIVA)), Matricula.class);
        Map<String, Disciplina> porId = disciplinas.porIds(ativas.stream().map(Matricula::getDisciplinaId).toList());
        List<ItemCobranca> itens = ativas.stream()
                .map(m -> porId.get(m.getDisciplinaId()))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Disciplina::getCodigo))
                .map(d -> new ItemCobranca(d.getCodigo(), d.getNome(), d.getCreditos(), d.getValor()))
                .toList();

        Cobranca c = mongo.findOne(query(where("alunoId").is(alunoId).and("semestre").is(semestre)), Cobranca.class);
        if (c == null) {
            c = new Cobranca();
            c.setAlunoId(alunoId);
            c.setSemestre(semestre);
        }
        c.atualizar(itens, relogio.instant());
        Cobranca salva = mongo.save(c);
        log.info("Sistema de cobranças notificado: aluno {} / {} / {} disciplina(s) / total R$ {}",
                alunoId, semestre, itens.size(), salva.getValorTotal());
        return salva;
    }

    public List<CobrancaView> listar(String semestre) {
        Query q = semestre == null || semestre.isBlank() ? new Query() : query(where("semestre").is(semestre));
        List<Cobranca> cobrancas = mongo.find(q.with(by(DESC, "notificadaEm")), Cobranca.class);
        Map<String, Aluno> alunos = mongo.find(query(where("id").in(cobrancas.stream().map(Cobranca::getAlunoId).toList())),
                Aluno.class).stream().collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return cobrancas.stream()
                .map(c -> {
                    Aluno a = alunos.get(c.getAlunoId());
                    return new CobrancaView(c, a == null ? "—" : a.getNome(), a == null ? "—" : a.getMatricula());
                })
                .toList();
    }

    public List<Cobranca> doAluno(String alunoId) {
        return mongo.find(query(where("alunoId").is(alunoId)).with(by(DESC, "semestre")), Cobranca.class);
    }
}
