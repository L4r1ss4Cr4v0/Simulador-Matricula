package br.pucminas.matriculas.regressao;

import br.pucminas.matriculas.IntegracaoBase;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.Turma;
import br.pucminas.matriculas.service.MatriculaService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("regressao")
@DisplayName("Regressão · defeitos já encontrados e corrigidos")
class BugsCorrigidosRegressaoTest extends IntegracaoBase {

    @Autowired
    private MatriculaService matriculas;

    private static <T> List<T> emParalelo(int threads, List<Callable<T>> tarefas) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<T> resultados = new ArrayList<>();
            for (Future<T> f : pool.invokeAll(tarefas)) resultados.add(f.get());
            return resultados;
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("CORS: o preflight do front-end recebe permissão para o cabeçalho Authorization")
    void corsDoFrontend() throws Exception {
        mvc.perform(options("/api/matriculas").header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, containsStringIgnoringCase("authorization")));
    }

    @Test
    @DisplayName("concorrência: 70 alunos ao mesmo tempo em uma turma resultam em exatamente 60 matrículas")
    void corridaPelasVagas() throws Exception {
        String d = criarDisciplina("ES101", "100.00");
        String curso = criarCurso("Engenharia de Software", d);
        String turma = gerarCurriculo("2027/1", curso, criarProfessor("carlos"), d).get(d);
        abrirPeriodo("2027/1");
        List<String> alunos = new ArrayList<>();
        for (int i = 0; i < 70; i++) alunos.add(alunoDireto("corrida" + i, curso));

        List<Callable<Boolean>> tarefas = alunos.stream().<Callable<Boolean>>map(id -> () -> {
            try {
                matriculas.matricular(id, new MatriculaRequest(turma, TipoMatricula.OBRIGATORIA));
                return true;
            } catch (RuntimeException e) {
                return false;
            }
        }).toList();
        List<Boolean> resultado = emParalelo(20, tarefas);

        assertThat(resultado.stream().filter(ok -> ok).count()).isEqualTo(60);
        Turma t = mongo.findById(turma, Turma.class);
        assertThat(t.getInscritos()).isEqualTo(60);
        assertThat(t.getStatus()).isEqualTo(StatusTurma.LOTADA);
        assertThat(mongo.count(query(where("turmaId").is(turma).and("status").is(StatusMatricula.ATIVA)), Matricula.class)).isEqualTo(60);
        Invariantes.verificar(mongo);
    }

    @Test
    @DisplayName("concorrência: cliques simultâneos do mesmo aluno não passam do limite de 4 obrigatórias")
    void corridaDoMesmoAluno() throws Exception {
        List<String> ds = new ArrayList<>();
        for (int i = 1; i <= 7; i++) ds.add(criarDisciplina("ES10" + i, "100.00"));
        String curso = criarCurso("Engenharia de Software", ds.toArray(String[]::new));
        Map<String, String> turmas = gerarCurriculo("2027/1", curso, criarProfessor("carlos"), ds.toArray(String[]::new));
        abrirPeriodo("2027/1");
        String aluno = alunoDireto("apressado", curso);

        List<Callable<Boolean>> tarefas = ds.stream().<Callable<Boolean>>map(d -> () -> {
            try {
                matriculas.matricular(aluno, new MatriculaRequest(turmas.get(d), TipoMatricula.OBRIGATORIA));
                return true;
            } catch (RuntimeException e) {
                return false;
            }
        }).toList();
        emParalelo(7, tarefas);

        assertThat(mongo.count(query(where("alunoId").is(aluno).and("status").is(StatusMatricula.ATIVA)), Matricula.class))
                .isLessThanOrEqualTo(4);
        Invariantes.verificar(mongo);
    }

    @Test
    @DisplayName("cancelamentos simultâneos da mesma matrícula liberam a vaga uma única vez")
    void cancelamentoDuplo() throws Exception {
        String d = criarDisciplina("ES101", "100.00");
        String curso = criarCurso("Engenharia de Software", d);
        String turma = gerarCurriculo("2027/1", curso, criarProfessor("carlos"), d).get(d);
        abrirPeriodo("2027/1");
        String ana = alunoDireto("ana", curso);
        alunoDireto("bruno", curso);
        matriculas.matricular(mongo.findOne(query(where("login").is("bruno")), br.pucminas.matriculas.model.Aluno.class).getId(),
                new MatriculaRequest(turma, TipoMatricula.OBRIGATORIA));
        String m = matriculas.matricular(ana, new MatriculaRequest(turma, TipoMatricula.OBRIGATORIA)).id();

        List<Callable<Boolean>> tarefas = new ArrayList<>();
        for (int i = 0; i < 5; i++) tarefas.add(() -> {
            try {
                matriculas.cancelar(ana, m);
                return true;
            } catch (RuntimeException e) {
                return false;
            }
        });
        assertThat(emParalelo(5, tarefas).stream().filter(ok -> ok).count()).isEqualTo(1);
        assertThat(inscritos(turma)).isEqualTo(1);
        Invariantes.verificar(mongo);
    }

    @Test
    @DisplayName("a mesma disciplina em dois cursos aparece com o nome do curso em cada turma")
    void nomeDoCursoNaTurma() throws Exception {
        String d = criarDisciplina("ES101", "100.00");
        String es = criarCurso("Engenharia de Software", d);
        String cc = criarCurso("Ciência da Computação", d);
        String carlos = criarProfessor("carlos");
        gerarCurriculo("2027/1", es, carlos, d);
        gerarCurriculo("2027/1", cc, carlos, d);
        GET(secretaria, "/api/turmas?semestre=2027/1")
                .andExpect(jsonPath("$[*].cursoNome", org.hamcrest.Matchers.containsInAnyOrder(
                        "Engenharia de Software", "Ciência da Computação")));
    }

    @Test
    @DisplayName("sem período aberto, /periodos/atual responde 204 e não 404")
    void periodoAtualSemConteudo() throws Exception {
        GET(secretaria, "/api/periodos/atual").andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("a mensagem de bloqueio informa 5 minutos, não 6")
    void tempoDeBloqueio() throws Exception {
        criarProfessor("bloqueio");
        for (int i = 0; i < 5; i++) POST(null, "/api/auth/login", json("login", "bloqueio", "senha", "errada123"));
        POST(null, "/api/auth/login", json("login", "bloqueio", "senha", SENHA))
                .andExpect(jsonPath("$.message").value("Muitas tentativas erradas. Tente de novo em 5 min."));
    }

    @Test
    @DisplayName("o expiraEm do login é o mesmo instante gravado no token")
    void validadeDoToken() throws Exception {
        String r = corpo(POST(null, "/api/auth/login", json("login", "secretaria", "senha", SENHA)).andReturn());
        String token = JsonPath.read(r, "$.token");
        Instant expira = Instant.parse(JsonPath.read(r, "$.expiraEm"));
        String payload = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]));
        long exp = ((Number) JsonPath.read(payload, "$.exp")).longValue();
        assertThat(expira).isEqualTo(Instant.ofEpochSecond(exp));
    }
}
