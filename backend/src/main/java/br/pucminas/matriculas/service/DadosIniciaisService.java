package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.CurriculoView;
import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.TurmaRequest;
import br.pucminas.matriculas.dto.TurmaView;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.Turma;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class DadosIniciaisService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciaisService.class);

    private final MongoTemplate mongo;
    private final AuthService auth;
    private final DisciplinaService disciplinas;
    private final CursoService cursos;
    private final AlunoService alunos;
    private final ProfessorService professores;
    private final CurriculoService curriculos;
    private final PeriodoMatriculaService periodos;
    private final MatriculaService matriculas;
    private final CobrancaService cobrancas;
    private final Clock relogio;
    private final boolean ativo;
    private final String senha;

    public DadosIniciaisService(MongoTemplate mongo, AuthService auth, DisciplinaService disciplinas, CursoService cursos,
                                AlunoService alunos, ProfessorService professores, CurriculoService curriculos,
                                PeriodoMatriculaService periodos, MatriculaService matriculas, CobrancaService cobrancas,
                                Clock relogio, @Value("${app.seed}") boolean ativo, @Value("${app.seed.senha}") String senha) {
        this.mongo = mongo;
        this.auth = auth;
        this.disciplinas = disciplinas;
        this.cursos = cursos;
        this.alunos = alunos;
        this.professores = professores;
        this.curriculos = curriculos;
        this.periodos = periodos;
        this.matriculas = matriculas;
        this.cobrancas = cobrancas;
        this.relogio = relogio;
        this.ativo = ativo;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (!ativo || mongo.getCollection("usuarios").countDocuments() > 0) return;
        log.info("Banco vazio: criando dados de demonstração.");

        Secretaria secretaria = new Secretaria();
        secretaria.setNome("Secretaria Acadêmica");
        secretaria.setEmail("secretaria@universidade.edu.br");
        auth.definirCredenciais(secretaria, "secretaria", senha);
        mongo.insert(secretaria);

        Map<String, String> prof = new LinkedHashMap<>();
        for (String[] p : List.of(
                new String[]{"carlos.menezes", "Carlos Menezes", "Doutor"},
                new String[]{"juliana.ribeiro", "Juliana Ribeiro", "Mestre"},
                new String[]{"rafael.torres", "Rafael Torres", "Doutor"},
                new String[]{"beatriz.lima", "Beatriz Lima", "Mestre"},
                new String[]{"marcos.andrade", "Marcos Andrade", "Doutor"})) {
            prof.put(p[0], professores.criar(new ProfessorRequest(p[1], p[0] + "@universidade.edu.br", p[0], senha, p[2])).getId());
        }

        Map<String, String> disc = new LinkedHashMap<>();
        for (Object[] d : List.of(
                new Object[]{"ALG101", "Algoritmos e Estruturas de Dados", 4, "890.00"},
                new Object[]{"POO201", "Programação Orientada a Objetos", 4, "890.00"},
                new Object[]{"BD202", "Banco de Dados", 4, "850.00"},
                new Object[]{"ER203", "Engenharia de Requisitos", 2, "620.00"},
                new Object[]{"RC204", "Redes de Computadores", 4, "850.00"},
                new Object[]{"DW301", "Desenvolvimento Web", 4, "910.00"},
                new Object[]{"ARQ302", "Arquitetura de Software", 4, "910.00"},
                new Object[]{"TS303", "Testes de Software", 2, "640.00"},
                new Object[]{"GP304", "Gestão de Projetos", 2, "600.00"},
                new Object[]{"IA401", "Inteligência Artificial", 4, "950.00"},
                new Object[]{"MAT101", "Cálculo I", 4, "780.00"},
                new Object[]{"EST102", "Estatística", 2, "640.00"})) {
            disc.put((String) d[0], disciplinas.criar(new DisciplinaRequest((String) d[0], (String) d[1], (Integer) d[2],
                    new BigDecimal((String) d[3]))).getId());
        }

        String es = cursos.criar(new CursoRequest("Engenharia de Software", 200, ids(disc,
                "ALG101", "POO201", "BD202", "ER203", "DW301", "ARQ302", "TS303", "GP304", "MAT101", "EST102"))).getId();
        String cc = cursos.criar(new CursoRequest("Ciência da Computação", 220, ids(disc,
                "ALG101", "POO201", "BD202", "RC204", "IA401", "MAT101", "EST102"))).getId();

        Map<String, String> aluno = new LinkedHashMap<>();
        String[][] lista = {
                {"ana.souza", "Ana Souza", es}, {"bruno.costa", "Bruno Costa", es}, {"camila.rocha", "Camila Rocha", es},
                {"diego.martins", "Diego Martins", es}, {"elisa.fernandes", "Elisa Fernandes", es},
                {"felipe.araujo", "Felipe Araújo", es}, {"gabriela.nunes", "Gabriela Nunes", es},
                {"henrique.alves", "Henrique Alves", es}, {"isabela.castro", "Isabela Castro", cc},
                {"joao.silva", "João Pedro Silva", cc}, {"lucas.barbosa", "Lucas Barbosa", cc},
                {"mariana.teixeira", "Mariana Teixeira", cc}};
        int ra = 1;
        for (String[] a : lista) {
            aluno.put(a[0], alunos.criar(new AlunoRequest(a[1], a[0] + "@aluno.universidade.edu.br", a[0], senha,
                    String.format("2026%04d", ra++), a[2])).getId());
        }

        semestreEncerrado(es, disc, prof, aluno);
        semestreAberto(es, cc, disc, prof, aluno);
        log.info("Dados de demonstração criados. Usuários: secretaria, carlos.menezes, ana.souza (e outros).");
    }

    private void semestreEncerrado(String es, Map<String, String> disc, Map<String, String> prof, Map<String, String> aluno) {
        String semestre = "2026/2";
        CurriculoView cur = curriculos.gerar(new CurriculoRequest(semestre, es, List.of(
                new TurmaRequest(disc.get("ALG101"), prof.get("carlos.menezes")),
                new TurmaRequest(disc.get("MAT101"), prof.get("marcos.andrade")),
                new TurmaRequest(disc.get("ER203"), prof.get("juliana.ribeiro")),
                new TurmaRequest(disc.get("EST102"), prof.get("beatriz.lima")))));
        Map<String, String> turma = cur.turmas().stream()
                .collect(Collectors.toMap(t -> t.disciplina().getCodigo(), TurmaView::id));

        historico(turma.get("ALG101"), disc.get("ALG101"), semestre, TipoMatricula.OBRIGATORIA, StatusTurma.ATIVA,
                aluno, "ana.souza", "bruno.costa", "camila.rocha", "diego.martins", "elisa.fernandes");
        historico(turma.get("MAT101"), disc.get("MAT101"), semestre, TipoMatricula.OBRIGATORIA, StatusTurma.ATIVA,
                aluno, "ana.souza", "bruno.costa", "felipe.araujo", "gabriela.nunes");
        historico(turma.get("ER203"), disc.get("ER203"), semestre, TipoMatricula.OPTATIVA, StatusTurma.CANCELADA,
                aluno, "ana.souza", "henrique.alves");
        historico(turma.get("EST102"), disc.get("EST102"), semestre, TipoMatricula.OPTATIVA, StatusTurma.CANCELADA, aluno);

        LocalDateTime agora = LocalDateTime.now(relogio).truncatedTo(ChronoUnit.MINUTES);
        PeriodoMatricula p = new PeriodoMatricula();
        p.setSemestre(semestre);
        p.setInicio(agora.minusMonths(5));
        p.setFim(agora.minusMonths(5).plusDays(15));
        p.encerrar(agora.minusMonths(5).plusDays(15));
        mongo.insert(p);
        aluno.values().forEach(id -> {
            if (mongo.exists(query(where("alunoId").is(id).and("semestre").is(semestre)), Matricula.class))
                cobrancas.notificar(id, semestre);
        });
    }

    private void historico(String turmaId, String disciplinaId, String semestre, TipoMatricula tipo, StatusTurma status,
                           Map<String, String> aluno, String... logins) {
        for (String login : logins) {
            Matricula m = new Matricula();
            m.setAlunoId(aluno.get(login));
            m.setTurmaId(turmaId);
            m.setDisciplinaId(disciplinaId);
            m.setSemestre(semestre);
            m.setTipo(tipo);
            m.setCriadaEm(relogio.instant().minus(150, ChronoUnit.DAYS));
            if (status == StatusTurma.CANCELADA) m.cancelarPorTurma(relogio.instant().minus(140, ChronoUnit.DAYS));
            mongo.insert(m);
        }
        mongo.updateFirst(query(where("id").is(turmaId)),
                Update.update("status", status).set("inscritos", logins.length), Turma.class);
    }

    private void semestreAberto(String es, String cc, Map<String, String> disc, Map<String, String> prof,
                                Map<String, String> aluno) {
        String semestre = "2027/1";
        LocalDateTime agora = LocalDateTime.now(relogio).truncatedTo(ChronoUnit.MINUTES);
        periodos.criar(new PeriodoRequest(semestre, agora.minusDays(1), agora.plusDays(14)));

        Map<String, String> tes = turmas(curriculos.gerar(new CurriculoRequest(semestre, es, List.of(
                new TurmaRequest(disc.get("POO201"), prof.get("carlos.menezes")),
                new TurmaRequest(disc.get("BD202"), prof.get("juliana.ribeiro")),
                new TurmaRequest(disc.get("DW301"), prof.get("rafael.torres")),
                new TurmaRequest(disc.get("ARQ302"), prof.get("carlos.menezes")),
                new TurmaRequest(disc.get("TS303"), prof.get("beatriz.lima")),
                new TurmaRequest(disc.get("GP304"), prof.get("marcos.andrade")),
                new TurmaRequest(disc.get("EST102"), prof.get("beatriz.lima"))))));
        Map<String, String> tcc = turmas(curriculos.gerar(new CurriculoRequest(semestre, cc, List.of(
                new TurmaRequest(disc.get("POO201"), prof.get("carlos.menezes")),
                new TurmaRequest(disc.get("BD202"), prof.get("juliana.ribeiro")),
                new TurmaRequest(disc.get("RC204"), prof.get("rafael.torres")),
                new TurmaRequest(disc.get("IA401"), prof.get("marcos.andrade"))))));

        matricular(aluno.get("ana.souza"), tes, "POO201:O", "BD202:O", "DW301:O", "TS303:P");
        matricular(aluno.get("bruno.costa"), tes, "POO201:O", "BD202:O", "ARQ302:O", "GP304:P");
        matricular(aluno.get("camila.rocha"), tes, "POO201:O", "DW301:O", "ARQ302:O");
        matricular(aluno.get("diego.martins"), tes, "BD202:O", "DW301:O");
        matricular(aluno.get("elisa.fernandes"), tes, "POO201:O", "TS303:O");
        matricular(aluno.get("isabela.castro"), tcc, "POO201:O", "RC204:O", "IA401:P");
        matricular(aluno.get("joao.silva"), tcc, "RC204:O", "IA401:O");
        matricular(aluno.get("lucas.barbosa"), tcc, "POO201:O", "BD202:O", "IA401:O");
    }

    private void matricular(String alunoId, Map<String, String> turmas, String... escolhas) {
        for (String e : escolhas) {
            String[] partes = e.split(":");
            TipoMatricula tipo = partes[1].equals("O") ? TipoMatricula.OBRIGATORIA : TipoMatricula.OPTATIVA;
            matriculas.matricular(alunoId, new MatriculaRequest(turmas.get(partes[0]), tipo));
        }
    }

    private static Map<String, String> turmas(CurriculoView c) {
        return c.turmas().stream().collect(Collectors.toMap(t -> t.disciplina().getCodigo(), TurmaView::id));
    }

    private static List<String> ids(Map<String, String> disc, String... codigos) {
        return List.of(codigos).stream().map(disc::get).toList();
    }
}
