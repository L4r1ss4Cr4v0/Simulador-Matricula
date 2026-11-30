package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.model.PeriodoMatricula;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.data.domain.Sort.by;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class PeriodoMatriculaService {

    private final MongoTemplate mongo;
    private final Clock relogio;

    public PeriodoMatriculaService(MongoTemplate mongo, Clock relogio) {
        this.mongo = mongo;
        this.relogio = relogio;
    }

    public List<PeriodoMatricula> listar() {
        return mongo.find(new Query().with(by(DESC, "inicio")), PeriodoMatricula.class);
    }

    public Optional<PeriodoMatricula> aberto() {
        LocalDateTime agora = LocalDateTime.now(relogio);
        return mongo.find(query(where("encerrado").is(false).and("inicio").lte(agora)), PeriodoMatricula.class)
                .stream()
                .filter(p -> p.estaAberto(agora))
                .findFirst();
    }

    public Optional<PeriodoMatricula> doSemestre(String semestre) {
        return Optional.ofNullable(mongo.findOne(query(where("semestre").is(semestre)), PeriodoMatricula.class));
    }

    public PeriodoMatricula buscar(String id) {
        PeriodoMatricula p = mongo.findById(id, PeriodoMatricula.class);
        if (p == null) throw AuthService.naoEncontrado("Período de matrícula não encontrado.");
        return p;
    }

    public PeriodoMatricula criar(PeriodoRequest req) {
        LocalDateTime inicio = req.inicio().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime fim = req.fim().truncatedTo(ChronoUnit.MINUTES);
        if (!fim.isAfter(inicio))
            throw AuthService.erro("O fim do período precisa ser depois do início.");
        if (!fim.isAfter(LocalDateTime.now(relogio)))
            throw AuthService.erro("O fim do período precisa estar no futuro.");
        if (doSemestre(req.semestre()).isPresent())
            throw AuthService.conflito("Já existe um período de matrícula para o semestre " + req.semestre() + ".");
        boolean sobrepoe = mongo.exists(query(where("encerrado").is(false).and("inicio").lt(fim).and("fim").gt(inicio)),
                PeriodoMatricula.class);
        if (sobrepoe)
            throw AuthService.conflito("Já existe um período de matrícula nessas datas. Os períodos não podem se sobrepor.");
        PeriodoMatricula p = new PeriodoMatricula();
        p.setSemestre(req.semestre());
        p.setInicio(inicio);
        p.setFim(fim);
        return mongo.insert(p);
    }

    PeriodoMatricula salvar(PeriodoMatricula periodo) {
        return mongo.save(periodo);
    }
}
