package br.pucminas.matriculas.integracao;

import br.pucminas.matriculas.IntegracaoBase;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.Turma;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integracao")
@DisplayName("Integração · matrícula do aluno (RF07 a RF09, RF11, RN01 a RN04, RN06)")
class MatriculaIntegracaoTest extends IntegracaoBase {

    private final List<String> disciplinas = new ArrayList<>();
    private Map<String, String> turmas;
    private List<String> t;
    private String turmaOutroCurso;
    private String curso;
    private String ana;
    private String anaId;

    @BeforeEach
    void cenario() throws Exception {
        disciplinas.clear();
        for (int i = 1; i <= 7; i++) disciplinas.add(criarDisciplina("ES10" + i, (100 * i) + ".00"));
        String outra = criarDisciplina("MA101", "50.00");
        curso = criarCurso("Engenharia de Software", disciplinas.toArray(String[]::new));
        String outroCurso = criarCurso("Matemática", outra);
        String professor = criarProfessor("carlos");
        turmas = gerarCurriculo("2027/1", curso, professor, disciplinas.toArray(String[]::new));
        t = disciplinas.stream().map(turmas::get).toList();
        turmaOutroCurso = gerarCurriculo("2027/1", outroCurso, professor, outra).get(outra);
        anaId = criarAluno("ana", curso);
        ana = token("ana");
    }

    @Test
    @DisplayName("sem período aberto não há matrícula (RN01)")
    void semPeriodo() throws Exception {
        matricular(ana, t.get(0), "OBRIGATORIA")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("O período de matrícula está fechado."));
        GET(ana, "/api/matriculas/oferta").andExpect(jsonPath("$.periodo").doesNotExist())
                .andExpect(jsonPath("$.turmas", hasSize(0)));
    }

    @Test
    @DisplayName("um período agendado só abre quando chega o início (RN01)")
    void periodoAgendado() throws Exception {
        POST(secretaria, "/api/periodos", json("semestre", "2027/1", "inicio", data(HOJE.plusDays(2)),
                "fim", data(HOJE.plusDays(10)))).andExpect(status().isCreated());
        matricular(ana, t.get(0), "OBRIGATORIA").andExpect(status().isConflict());
        relogio.definir(HOJE.plusDays(2));
        matricular(ana, t.get(0), "OBRIGATORIA").andExpect(status().isCreated());
    }

    @Test
    @DisplayName("a oferta mostra só o currículo do curso do aluno e a contagem por tipo (US11)")
    void oferta() throws Exception {
        abrirPeriodo("2027/1");
        matricular(ana, t.get(0), "OBRIGATORIA").andExpect(status().isCreated());
        matricular(ana, t.get(1), "OPTATIVA").andExpect(status().isCreated());
        GET(ana, "/api/matriculas/oferta").andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo.semestre").value("2027/1"))
                .andExpect(jsonPath("$.cursoNome").value("Engenharia de Software"))
                .andExpect(jsonPath("$.turmas", hasSize(7)))
                .andExpect(jsonPath("$.matriculas", hasSize(2)))
                .andExpect(jsonPath("$.obrigatorias").value(1))
                .andExpect(jsonPath("$.optativas").value(1))
                .andExpect(jsonPath("$.limiteObrigatorias").value(4))
                .andExpect(jsonPath("$.limiteOptativas").value(2));
    }

    @Test
    @DisplayName("até 4 obrigatórias e 2 optativas por semestre (RF07, RN02)")
    void limites() throws Exception {
        abrirPeriodo("2027/1");
        for (int i = 0; i < 4; i++) matricular(ana, t.get(i), "OBRIGATORIA").andExpect(status().isCreated());
        matricular(ana, t.get(4), "OBRIGATORIA")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Você já tem 4 disciplinas obrigatórias (1ª opção). Cancele uma ou escolha como optativa."));
        matricular(ana, t.get(4), "OPTATIVA").andExpect(status().isCreated());
        matricular(ana, t.get(5), "OPTATIVA").andExpect(status().isCreated());
        matricular(ana, t.get(6), "OPTATIVA")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Você já tem 2 disciplinas optativas. Cancele uma para escolher outra."));
    }

    @Test
    @DisplayName("não repete disciplina nem aceita disciplina de outro curso (RN03)")
    void mesmaDisciplinaEOutroCurso() throws Exception {
        abrirPeriodo("2027/1");
        matricular(ana, t.get(0), "OBRIGATORIA").andExpect(status().isCreated());
        matricular(ana, t.get(0), "OPTATIVA").andExpect(status().isConflict());
        matricular(ana, turmaOutroCurso, "OPTATIVA")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Essa disciplina não é oferecida para o seu curso neste semestre."));
        matricular(ana, t.get(1), "QUALQUER").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("cancelar libera a vaga e atualiza a cobrança (RF08, RN04, RN06)")
    void cancelar() throws Exception {
        abrirPeriodo("2027/1");
        String m1 = ler(matricular(ana, t.get(0), "OBRIGATORIA").andExpect(status().isCreated()), "$.id");
        matricular(ana, t.get(1), "OBRIGATORIA").andExpect(status().isCreated());
        assertThat(inscritos(t.get(0))).isEqualTo(1);
        Cobranca antes = cobranca();
        assertThat(antes.getItens()).hasSize(2);
        assertThat(antes.getValorTotal()).isEqualByComparingTo("300.00");

        POST(ana, "/api/matriculas/" + m1 + "/cancelar", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));
        assertThat(inscritos(t.get(0))).isZero();
        Cobranca depois = cobranca();
        assertThat(depois.getItens()).extracting("disciplinaCodigo").containsExactly("ES102");
        assertThat(depois.getValorTotal()).isEqualByComparingTo("200.00");
        assertThat(depois.getNotificacoes()).isEqualTo(3);

        POST(ana, "/api/matriculas/" + m1 + "/cancelar", null).andExpect(status().isConflict());
        assertThat(inscritos(t.get(0))).isZero();
        GET(ana, "/api/cobrancas/minhas").andExpect(jsonPath("$[0].valorTotal").value(200.0));
    }

    @Test
    @DisplayName("um aluno não cancela a matrícula de outro")
    void cancelarDeOutro() throws Exception {
        abrirPeriodo("2027/1");
        String m = ler(matricular(ana, t.get(0), "OBRIGATORIA"), "$.id");
        criarAluno("bruno", curso);
        POST(token("bruno"), "/api/matriculas/" + m + "/cancelar", null).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("a 60ª matrícula lota a turma, a 61ª é recusada e um cancelamento reabre (RF09, RN04)")
    void lotacao() throws Exception {
        abrirPeriodo("2027/1");
        for (int i = 0; i < 59; i++) {
            alunoDireto("aluno" + i, curso);
            matricular(token("aluno" + i), t.get(0), "OBRIGATORIA").andExpect(status().isCreated());
        }
        String m60 = ler(matricular(ana, t.get(0), "OBRIGATORIA").andExpect(status().isCreated()), "$.id");
        Turma turma = mongo.findById(t.get(0), Turma.class);
        assertThat(turma.getInscritos()).isEqualTo(60);
        assertThat(turma.getStatus()).isEqualTo(StatusTurma.LOTADA);

        alunoDireto("ultimo", curso);
        String ultimo = token("ultimo");
        matricular(ultimo, t.get(0), "OBRIGATORIA").andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("As inscrições de Disciplina ES101 estão encerradas: a turma está lotada."));

        POST(ana, "/api/matriculas/" + m60 + "/cancelar", null).andExpect(status().isOk());
        assertThat(mongo.findById(t.get(0), Turma.class).getStatus()).isEqualTo(StatusTurma.ABERTA);
        matricular(ultimo, t.get(0), "OBRIGATORIA").andExpect(status().isCreated());
    }

    @Test
    @DisplayName("o histórico do aluno lista todas as matrículas com a turma (US14)")
    void minhas() throws Exception {
        abrirPeriodo("2027/1");
        String m = ler(matricular(ana, t.get(0), "OBRIGATORIA"), "$.id");
        matricular(ana, t.get(1), "OPTATIVA");
        POST(ana, "/api/matriculas/" + m + "/cancelar", null);
        GET(ana, "/api/matriculas/minhas").andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.status=='CANCELADA')].turma.disciplina.codigo").value("ES101"))
                .andExpect(jsonPath("$[?(@.status=='ATIVA')].tipo").value("OPTATIVA"));
    }

    private Cobranca cobranca() {
        return mongo.findOne(query(where("alunoId").is(anaId).and("semestre").is("2027/1")), Cobranca.class);
    }
}
