package br.pucminas.matriculas.regressao;

import br.pucminas.matriculas.IntegracaoBase;
import br.pucminas.matriculas.service.EncerramentoPeriodoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("regressao")
@DisplayName("Regressão · semestre completo seguindo os casos de uso UC01 a UC17")
class FluxoCompletoRegressaoTest extends IntegracaoBase {

    @Autowired
    private EncerramentoPeriodoService encerramento;

    @Test
    @DisplayName("da preparação do semestre ao encerramento, com cobrança e lista do professor")
    void semestreCompleto() throws Exception {
        String d1 = criarDisciplina("ES101", "890.00");
        String d2 = criarDisciplina("ES102", "850.00");
        String d3 = criarDisciplina("ES103", "640.00");
        String d4 = criarDisciplina("ES104", "600.00");
        String es = criarCurso("Engenharia de Software", d1, d2, d3, d4);
        String carlos = criarProfessor("carlos");
        for (String a : new String[]{"ana", "bruno", "camila", "diego"}) criarAluno(a, es);

        Map<String, String> turma = gerarCurriculo("2027/1", es, carlos, d1, d2, d3, d4);
        String t1 = turma.get(d1), t2 = turma.get(d2), t3 = turma.get(d3), t4 = turma.get(d4);
        abrirPeriodo("2027/1");

        String ana = token("ana"), bruno = token("bruno"), camila = token("camila"), diego = token("diego");
        GET(ana, "/api/matriculas/oferta").andExpect(jsonPath("$.turmas", hasSize(4)));

        for (String aluno : new String[]{ana, bruno, camila, diego}) matricular(aluno, t1, "OBRIGATORIA").andExpect(status().isCreated());
        matricular(ana, t2, "OBRIGATORIA").andExpect(status().isCreated());
        matricular(bruno, t2, "OBRIGATORIA").andExpect(status().isCreated());
        matricular(ana, t3, "OPTATIVA").andExpect(status().isCreated());
        matricular(diego, t3, "OPTATIVA").andExpect(status().isCreated());
        String camilaT3 = ler(matricular(camila, t3, "OPTATIVA").andExpect(status().isCreated()), "$.id");

        POST(camila, "/api/matriculas/" + camilaT3 + "/cancelar", null).andExpect(status().isOk());
        matricular(camila, t3, "OPTATIVA").andExpect(status().isCreated());

        GET(secretaria, "/api/turmas?semestre=2027/1")
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES101')].inscritos").value(4))
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES102')].inscritos").value(2))
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES103')].inscritos").value(3))
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES104')].inscritos").value(0))
                .andExpect(jsonPath("$[*].status", hasSize(4)));

        GET(secretaria, "/api/cobrancas?semestre=2027/1").andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[?(@.alunoNome=='Aluno ana')].cobranca.valorTotal").value(2380.0));

        GET(token("carlos"), "/api/professores/eu/turmas")
                .andExpect(jsonPath("$[?(@.turma.disciplina.codigo=='ES101')].alunos.length()").value(4));

        relogio.definir(HOJE.plusDays(11));
        encerramento.encerrarVencidos();

        GET(secretaria, "/api/turmas?semestre=2027/1")
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES101')].status").value("ATIVA"))
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES102')].status").value("CANCELADA"))
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES103')].status").value("ATIVA"))
                .andExpect(jsonPath("$[?(@.disciplina.codigo=='ES104')].status").value("CANCELADA"));

        GET(ana, "/api/cobrancas/minhas").andExpect(jsonPath("$[0].valorTotal").value(1530.0))
                .andExpect(jsonPath("$[0].itens[*].disciplinaCodigo", hasSize(2)));
        GET(bruno, "/api/cobrancas/minhas").andExpect(jsonPath("$[0].valorTotal").value(890.0));
        GET(ana, "/api/matriculas/minhas")
                .andExpect(jsonPath("$[?(@.turma.disciplina.codigo=='ES102')].status").value("TURMA_CANCELADA"))
                .andExpect(jsonPath("$[?(@.turma.disciplina.codigo=='ES101')].status").value("ATIVA"));

        matricular(ana, t4, "OPTATIVA").andExpect(status().isConflict());
        GET(ana, "/api/periodos/atual").andExpect(status().isNoContent());
        GET(secretaria, "/api/periodos").andExpect(jsonPath("$[0].encerrado").value(true));

        Invariantes.verificar(mongo);
    }
}
