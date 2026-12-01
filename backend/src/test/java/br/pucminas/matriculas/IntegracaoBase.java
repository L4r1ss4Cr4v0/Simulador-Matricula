package br.pucminas.matriculas;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.service.AuthService;
import com.jayway.jsonpath.JsonPath;
import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = {MatriculasApplication.class, IntegracaoBase.Configuracao.class})
public abstract class IntegracaoBase {

    public static final String SENHA = "senha123";
    public static final LocalDateTime HOJE = LocalDateTime.of(2027, 1, 20, 10, 0);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private static final MongoServer MONGO = new MongoServer(new MemoryBackend());
    private static final String URI = MONGO.bindAndGetConnectionString();

    @TestConfiguration
    public static class Configuracao {
        @Bean
        @Primary
        public RelogioDeTeste relogioDeTeste() {
            return new RelogioDeTeste(HOJE);
        }

        @Bean
        @Primary
        public EmailFalso emailFalso() {
            return new EmailFalso();
        }
    }

    @DynamicPropertySource
    static void propriedades(DynamicPropertyRegistry registro) {
        registro.add("spring.mongodb.uri", () -> URI);
        registro.add("spring.data.mongodb.uri", () -> URI);
        registro.add("app.seed", () -> "false");
        registro.add("app.jwt.secret", () -> "segredo-dos-testes-de-integracao-com-32-caracteres");
        registro.add("app.cors.origins", () -> "http://localhost:5173");
    }

    @Autowired
    protected WebApplicationContext contexto;
    @Autowired
    protected MongoTemplate mongo;
    @Autowired
    protected RelogioDeTeste relogio;
    @Autowired
    protected AuthService auth;
    @Autowired
    protected PasswordEncoder encoder;
    @Autowired
    protected EmailFalso emails;

    protected MockMvc mvc;
    protected String secretaria;
    private String hashSenha;

    @BeforeEach
    void prepararBase() throws Exception {
        for (String colecao : mongo.getCollectionNames()) mongo.getCollection(colecao).deleteMany(new Document());
        relogio.definir(HOJE);
        emails.limpar();
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        if (hashSenha == null) hashSenha = encoder.encode(SENHA);

        Secretaria s = new Secretaria();
        s.setNome("Secretaria de Teste");
        auth.definirCredenciais(s, "secretaria", SENHA);
        mongo.insert(s);
        secretaria = token("secretaria");
    }

    protected String token(String login) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("login", login, "senha", SENHA)))
                .andExpect(status().isOk()).andReturn();
        return JsonPath.read(corpo(r), "$.token");
    }

    protected ResultActions pedir(MockHttpServletRequestBuilder req, String token, String corpo) throws Exception {
        if (token != null) req.header("Authorization", "Bearer " + token);
        if (corpo != null) req.contentType(MediaType.APPLICATION_JSON).content(corpo);
        return mvc.perform(req);
    }

    protected ResultActions GET(String token, String url) throws Exception {
        return pedir(get(url), token, null);
    }

    protected ResultActions POST(String token, String url, String corpo) throws Exception {
        return pedir(post(url), token, corpo);
    }

    protected ResultActions PUT(String token, String url, String corpo) throws Exception {
        return pedir(put(url), token, corpo);
    }

    protected ResultActions DELETE(String token, String url) throws Exception {
        return pedir(delete(url), token, null);
    }

    protected static String corpo(MvcResult r) {
        return new String(r.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }

    protected static <T> T ler(ResultActions r, String caminho) {
        return JsonPath.read(corpo(r.andReturn()), caminho);
    }

    protected static String json(Object... chavesEValores) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < chavesEValores.length; i += 2) {
            if (i > 0) sb.append(',');
            sb.append('"').append(chavesEValores[i]).append("\":").append(valor(chavesEValores[i + 1]));
        }
        return sb.append('}').toString();
    }

    private static String valor(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (v instanceof List<?> l) return l.stream().map(IntegracaoBase::valor).collect(Collectors.joining(",", "[", "]"));
        if (v instanceof RawJson raw) return raw.texto();
        return '"' + v.toString().replace("\"", "\\\"") + '"';
    }

    public record RawJson(String texto) {
    }

    protected static String data(LocalDateTime d) {
        return d.format(DATA);
    }

    protected String criarDisciplina(String codigo, String valor) throws Exception {
        return ler(POST(secretaria, "/api/disciplinas", json("codigo", codigo, "nome", "Disciplina " + codigo,
                "creditos", 4, "valor", new RawJson(valor))).andExpect(status().isCreated()), "$.id");
    }

    protected String criarCurso(String nome, String... disciplinaIds) throws Exception {
        return ler(POST(secretaria, "/api/cursos", json("nome", nome, "creditos", 200,
                "disciplinaIds", Arrays.asList(disciplinaIds))).andExpect(status().isCreated()), "$.id");
    }

    protected String criarProfessor(String login) throws Exception {
        return ler(POST(secretaria, "/api/professores", json("nome", "Prof " + login, "login", login,
                "senha", SENHA, "titulacao", "Doutor")).andExpect(status().isCreated()), "$.id");
    }

    protected String criarAluno(String login, String cursoId) throws Exception {
        return ler(POST(secretaria, "/api/alunos", json("nome", "Aluno " + login, "login", login, "senha", SENHA,
                "matricula", "RA-" + login, "email", login + "@teste.br", "cursoId", cursoId))
                .andExpect(status().isCreated()), "$.id");
    }

    protected String alunoDireto(String login, String cursoId) {
        Aluno a = new Aluno();
        a.setNome("Aluno " + login);
        a.setLogin(login);
        a.setMatricula("RA-" + login);
        a.setCursoId(cursoId);
        a.setSenha(hashSenha);
        return mongo.insert(a).getId();
    }

    protected String abrirPeriodo(String semestre) throws Exception {
        return ler(POST(secretaria, "/api/periodos", json("semestre", semestre,
                "inicio", data(relogio.agoraLocal().minusHours(1)),
                "fim", data(relogio.agoraLocal().plusDays(10)))).andExpect(status().isCreated()), "$.id");
    }

    protected Map<String, String> gerarCurriculo(String semestre, String cursoId, String professorId,
                                                 String... disciplinaIds) throws Exception {
        List<RawJson> turmas = Arrays.stream(disciplinaIds)
                .map(d -> new RawJson(json("disciplinaId", d, "professorId", professorId))).toList();
        ResultActions r = POST(secretaria, "/api/curriculos", json("semestre", semestre, "cursoId", cursoId,
                "turmas", turmas)).andExpect(status().isCreated());
        List<String> disciplinas = ler(r, "$.turmas[*].disciplina.id");
        List<String> ids = ler(r, "$.turmas[*].id");
        Map<String, String> turmaPorDisciplina = new LinkedHashMap<>();
        for (int i = 0; i < ids.size(); i++) turmaPorDisciplina.put(disciplinas.get(i), ids.get(i));
        return turmaPorDisciplina;
    }

    protected ResultActions matricular(String tokenAluno, String turmaId, String tipo) throws Exception {
        return POST(tokenAluno, "/api/matriculas", json("turmaId", turmaId, "tipo", tipo));
    }

    protected int inscritos(String turmaId) {
        return mongo.findById(turmaId, br.pucminas.matriculas.model.Turma.class).getInscritos();
    }
}
