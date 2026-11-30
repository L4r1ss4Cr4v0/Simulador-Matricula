package br.pucminas.matriculas.integracao;

import br.pucminas.matriculas.IntegracaoBase;
import br.pucminas.matriculas.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integracao")
@DisplayName("Integração · Spring Security e login (RF01, RN08, US01)")
class SegurancaIntegracaoTest extends IntegracaoBase {

    private String aluno;
    private String professor;

    @BeforeEach
    void cenario() throws Exception {
        String curso = criarCurso("Engenharia de Software", criarDisciplina("ES101", "800.00"));
        criarAluno("ana", curso);
        criarProfessor("carlos");
        aluno = token("ana");
        professor = token("carlos");
    }

    @Test
    @DisplayName("o login devolve token e usuário, nunca a senha")
    void loginSemSenhaNaResposta() throws Exception {
        POST(null, "/api/auth/login", json("login", "ANA", "senha", SENHA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.usuario.perfil").value("ALUNO"))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist());
        GET(secretaria, "/api/alunos").andExpect(jsonPath("$[0].senha").doesNotExist());
    }

    @Test
    @DisplayName("a senha fica no banco apenas como hash BCrypt")
    void senhaComHash() {
        Usuario u = mongo.findOne(query(where("login").is("ana")), Usuario.class);
        assertThat(u.getSenha()).startsWith("$2").isNotEqualTo(SENHA);
    }

    @Test
    @DisplayName("usuário ou senha errados respondem 401 com a mesma mensagem")
    void credenciaisErradas() throws Exception {
        POST(null, "/api/auth/login", json("login", "ana", "senha", "errada123"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuário ou senha inválidos."));
        POST(null, "/api/auth/login", json("login", "nao.existe", "senha", SENHA))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuário ou senha inválidos."));
    }

    @Test
    @DisplayName("campos vazios no login respondem 400 com a mensagem do campo")
    void loginVazio() throws Exception {
        POST(null, "/api/auth/login", json("login", "", "senha", SENHA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Informe o usuário."));
    }

    @Test
    @DisplayName("5 erros seguidos bloqueiam o login (429)")
    void bloqueio() throws Exception {
        criarProfessor("bloqueado");
        for (int i = 0; i < 5; i++)
            POST(null, "/api/auth/login", json("login", "bloqueado", "senha", "errada123")).andExpect(status().isUnauthorized());
        POST(null, "/api/auth/login", json("login", "bloqueado", "senha", SENHA))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value("Muitas tentativas erradas. Tente de novo em 5 min."));
    }

    @Test
    @DisplayName("sem token, as rotas protegidas respondem 401")
    void semToken() throws Exception {
        GET(null, "/api/cursos").andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        GET(null, "/api/matriculas/oferta").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("token adulterado responde 401")
    void tokenAdulterado() throws Exception {
        GET(aluno.substring(0, aluno.length() - 3) + "abc", "/api/auth/eu").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("cada perfil acessa só as próprias funções (403 nas demais)")
    void perfis() throws Exception {
        GET(aluno, "/api/cursos").andExpect(status().isForbidden());
        GET(aluno, "/api/professores/eu/turmas").andExpect(status().isForbidden());
        GET(professor, "/api/matriculas/oferta").andExpect(status().isForbidden());
        GET(professor, "/api/alunos").andExpect(status().isForbidden());
        GET(secretaria, "/api/matriculas/oferta").andExpect(status().isForbidden());
        GET(secretaria, "/api/cobrancas/minhas").andExpect(status().isForbidden());

        GET(aluno, "/api/matriculas/oferta").andExpect(status().isOk());
        GET(professor, "/api/professores/eu/turmas").andExpect(status().isOk());
        GET(secretaria, "/api/cursos").andExpect(status().isOk());
    }

    @Test
    @DisplayName("/auth/eu identifica o usuário pelo token")
    void eu() throws Exception {
        GET(aluno, "/api/auth/eu").andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("ana"))
                .andExpect(jsonPath("$.perfil").value("ALUNO"));
    }

    @Test
    @DisplayName("CORS aceita o front-end configurado e recusa outras origens")
    void cors() throws Exception {
        mvc.perform(options("/api/auth/login").header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
        mvc.perform(options("/api/auth/login").header(HttpHeaders.ORIGIN, "http://site-estranho.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }
}
