package br.pucminas.matriculas.integracao;

import br.pucminas.matriculas.IntegracaoBase;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.Turma;
import br.pucminas.matriculas.service.EncerramentoPeriodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integracao")
@DisplayName("Integração · encerramento do período (RF10, RN05, US08)")
class EncerramentoIntegracaoTest extends IntegracaoBase {

    @Autowired
    private EncerramentoPeriodoService encerramento;

    private String popular;
    private String vazia;
    private String quaseVazia;
    private String periodo;
    private String curso;
    private String d4;
    private String professor;
    private String ana;

    @BeforeEach
    void cenario() throws Exception {
        String d1 = criarDisciplina("ES101", "100.00");
        String d2 = criarDisciplina("ES102", "200.00");
        String d3 = criarDisciplina("ES103", "300.00");
        d4 = criarDisciplina("ES104", "400.00");
        curso = criarCurso("Engenharia de Software", d1, d2, d3, d4);
        professor = criarProfessor("carlos");
        Map<String, String> turmas = gerarCurriculo("2027/1", curso, professor, d1, d2, d3);
        popular = turmas.get(d1);
        quaseVazia = turmas.get(d2);
        vazia = turmas.get(d3);
        periodo = abrirPeriodo("2027/1");

        for (String login : new String[]{"ana", "bruno", "camila"}) {
            criarAluno(login, curso);
            matricular(token(login), popular, "OBRIGATORIA").andExpect(status().isCreated());
        }
        ana = token("ana");
        matricular(ana, quaseVazia, "OPTATIVA").andExpect(status().isCreated());
        matricular(token("bruno"), quaseVazia, "OPTATIVA").andExpect(status().isCreated());
    }

    @Test
    @DisplayName("3 ou mais alunos ativam a turma; menos que isso a cancela, com as matrículas e a cobrança")
    void encerrarManual() throws Exception {
        POST(secretaria, "/api/periodos/" + periodo + "/encerrar", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.encerrado").value(true));

        assertThat(mongo.findById(popular, Turma.class).getStatus()).isEqualTo(StatusTurma.ATIVA);
        assertThat(mongo.findById(quaseVazia, Turma.class).getStatus()).isEqualTo(StatusTurma.CANCELADA);
        assertThat(mongo.findById(vazia, Turma.class).getStatus()).isEqualTo(StatusTurma.CANCELADA);

        assertThat(mongo.find(query(where("turmaId").is(quaseVazia)), Matricula.class))
                .extracting(Matricula::getStatus).containsOnly(StatusMatricula.TURMA_CANCELADA);
        assertThat(mongo.find(query(where("turmaId").is(popular)), Matricula.class))
                .extracting(Matricula::getStatus).containsOnly(StatusMatricula.ATIVA);

        String anaId = ler(GET(ana, "/api/auth/eu"), "$.id");
        Cobranca c = mongo.findOne(query(where("alunoId").is(anaId)), Cobranca.class);
        assertThat(c.getItens()).extracting("disciplinaCodigo").containsExactly("ES101");
        assertThat(c.getValorTotal()).isEqualByComparingTo("100.00");

        POST(secretaria, "/api/periodos/" + periodo + "/encerrar", null).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("depois do encerramento ninguém se matricula, cancela ou muda o currículo")
    void depoisDoEncerramento() throws Exception {
        String m = ler(GET(ana, "/api/matriculas/minhas"), "$[0].id");
        POST(secretaria, "/api/periodos/" + periodo + "/encerrar", null).andExpect(status().isOk());

        criarAluno("diego", curso);
        matricular(token("diego"), popular, "OBRIGATORIA").andExpect(status().isConflict());
        POST(ana, "/api/matriculas/" + m + "/cancelar", null).andExpect(status().isConflict());

        String curriculo = ler(GET(secretaria, "/api/curriculos?semestre=2027/1"), "$[0].id");
        GET(secretaria, "/api/curriculos/" + curriculo).andExpect(jsonPath("$.editavel").value(false));
        POST(secretaria, "/api/curriculos/" + curriculo + "/turmas", json("disciplinaId", d4, "professorId", professor))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("o agendador encerra sozinho o período que passou do fim, e só ele")
    void encerramentoAutomatico() {
        encerramento.encerrarVencidos();
        assertThat(mongo.findById(periodo, PeriodoMatricula.class).isEncerrado()).isFalse();

        relogio.definir(HOJE.plusDays(11));
        encerramento.encerrarVencidos();
        PeriodoMatricula p = mongo.findById(periodo, PeriodoMatricula.class);
        assertThat(p.isEncerrado()).isTrue();
        assertThat(p.getEncerradoEm()).isEqualTo(HOJE.plusDays(11));
        assertThat(mongo.findById(popular, Turma.class).getStatus()).isEqualTo(StatusTurma.ATIVA);
    }
}
