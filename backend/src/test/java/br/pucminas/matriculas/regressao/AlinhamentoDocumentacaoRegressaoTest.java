package br.pucminas.matriculas.regressao;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("regressao")
@DisplayName("Regressão · diagramas UML v2 e README alinhados ao código")
class AlinhamentoDocumentacaoRegressaoTest {

    private static final String PACOTE = "br.pucminas.matriculas.";
    private static final Pattern CLASSE = Pattern.compile("(?:abstract\\s+)?class\\s+(\\w+)(?:\\s+<<[^>]*>>)?\\s*(\\{([^}]*)})?");
    private static final Pattern ENUM = Pattern.compile("enum\\s+(\\w+)\\s*\\{([^}]*)}");
    private static final Pattern GETTER = Pattern.compile("^(get|set|is)[A-Z].*");

    private static Path docs;
    private static Path readme;

    @BeforeAll
    static void localizar() {
        Path raiz = Files.exists(Path.of("docs")) ? Path.of(".") : Path.of("..");
        docs = raiz.resolve("docs/uml/v2");
        readme = raiz.resolve("README.md");
        Assumptions.assumeTrue(Files.isDirectory(docs) && Files.exists(readme),
                "Documentação não encontrada a partir de " + Path.of("").toAbsolutePath());
    }

    private static String ler(Path p) throws IOException {
        return Files.readString(p).replace("{static}", "");
    }

    private static Map<String, String> classes(String puml) {
        Map<String, String> mapa = new LinkedHashMap<>();
        Matcher m = CLASSE.matcher(puml);
        while (m.find()) mapa.put(m.group(1), m.group(3) == null ? "" : m.group(3));
        return mapa;
    }

    private static Set<String> achar(String texto, String regex) {
        Matcher m = Pattern.compile(regex).matcher(texto);
        Set<String> s = new HashSet<>();
        while (m.find()) s.add(m.group(1));
        return s;
    }

    private static Set<String> metodosPublicos(Class<?> c) {
        return Arrays.stream(c.getDeclaredMethods())
                .filter(m -> Modifier.isPublic(m.getModifiers()) && !Modifier.isStatic(m.getModifiers()) && !m.isSynthetic())
                .map(Method::getName).collect(Collectors.toSet());
    }

    @Test
    @DisplayName("diagrama de domínio: mesmos atributos, métodos e constantes do pacote model")
    void dominio() throws Exception {
        String puml = ler(docs.resolve("classes-dominio.puml"));
        Map<String, String> classes = classes(puml);
        assertThat(classes).isNotEmpty();
        for (var e : classes.entrySet()) {
            Class<?> c = Class.forName(PACOTE + "model." + e.getKey());
            Set<String> atributosDiagrama = achar(e.getValue(), "[-+]\\s*(\\w+)\\s*:");
            Set<String> atributosCodigo = Arrays.stream(c.getDeclaredFields()).filter(f -> !f.isSynthetic())
                    .map(Field::getName).collect(Collectors.toSet());
            assertThat(atributosCodigo).as("atributos de %s", e.getKey()).isEqualTo(atributosDiagrama);

            Set<String> metodosDiagrama = achar(e.getValue(), "(\\w+)\\(");
            Set<String> comportamento = metodosPublicos(c).stream()
                    .filter(n -> !GETTER.matcher(n).matches() || metodosDiagrama.contains(n)).collect(Collectors.toSet());
            assertThat(comportamento).as("métodos de %s", e.getKey()).isEqualTo(metodosDiagrama);
        }

        Matcher en = ENUM.matcher(puml);
        int enums = 0;
        while (en.find()) {
            enums++;
            Class<?> c = Class.forName(PACOTE + "model." + en.group(1));
            Set<String> constantes = achar(en.group(2), "(?m)^\\s*([A-Z_]+)\\b");
            assertThat(Arrays.stream(c.getEnumConstants()).map(Object::toString).collect(Collectors.toSet()))
                    .as("constantes de %s", en.group(1)).isEqualTo(constantes);
        }
        long enumsNoCodigo;
        try (var arquivos = Files.list(Path.of("src/main/java/br/pucminas/matriculas/model"))) {
            enumsNoCodigo = arquivos.filter(a -> {
                try {
                    return Files.readString(a).contains("public enum ");
                } catch (IOException ex) {
                    return false;
                }
            }).count();
        }
        assertThat(enums).as("todos os enums do model estão no diagrama").isEqualTo(enumsNoCodigo);

        assertThat(puml).contains("MAXIMO_ALUNOS : int = 60", "MINIMO_ALUNOS : int = 3", "OBRIGATORIA(4)", "OPTATIVA(2)");
    }

    @Test
    @DisplayName("diagrama de camadas: controllers, services e segurança com os mesmos métodos públicos")
    void camadas() throws Exception {
        String puml = ler(docs.resolve("classes-camadas.puml"));
        Matcher pacote = Pattern.compile("package (\\w+) \\{(.*?)\\n}", Pattern.DOTALL).matcher(puml);
        int total = 0;
        while (pacote.find()) {
            for (var e : classes(pacote.group(2)).entrySet()) {
                total++;
                Class<?> c = Class.forName(PACOTE + pacote.group(1) + "." + e.getKey());
                Set<String> diagrama = achar(e.getValue(), "(\\w+)\\(");
                diagrama.remove("Scheduled");
                assertThat(metodosPublicos(c)).as("métodos de %s", e.getKey()).isEqualTo(diagrama);
            }
        }
        assertThat(total).as("classes no diagrama de camadas").isGreaterThan(20);
        for (String pasta : List.of("controller", "service", "security")) {
            long noCodigo;
            try (var arquivos = Files.list(Path.of("src/main/java/br/pucminas/matriculas", pasta))) {
                noCodigo = arquivos.count();
            }
            assertThat(puml.split("package " + pasta + " \\{")[1].split("\\n}")[0])
                    .as("todas as classes de %s estão no diagrama", pasta)
                    .satisfies(trecho -> assertThat(CLASSE.matcher(trecho).results().count()).isEqualTo(noCodigo));
        }
    }

    @Test
    @DisplayName("diagrama de DTOs: os records têm os mesmos campos")
    void dtos() throws Exception {
        Map<String, String> classes = classes(ler(docs.resolve("classes-dto.puml")));
        try (var arquivos = Files.list(Path.of("src/main/java/br/pucminas/matriculas/dto"))) {
            assertThat(classes).as("todos os DTOs estão no diagrama").hasSize((int) arquivos.count());
        }
        for (var e : classes.entrySet()) {
            Class<?> c = Class.forName(PACOTE + "dto." + e.getKey());
            assertThat(c.isRecord()).isTrue();
            List<String> diagrama = Pattern.compile("(?m)^\\s*(\\w+)\\s*:").matcher(e.getValue()).results()
                    .map(r -> r.group(1)).toList();
            assertThat(Arrays.stream(c.getRecordComponents()).map(RecordComponent::getName).toList())
                    .as("campos de %s", e.getKey()).isEqualTo(diagrama);
        }
    }

    @ParameterizedTest(name = "o README documenta {0}")
    @ValueSource(strings = {"RF", "RN", "US"})
    @DisplayName("o README mantém os requisitos, regras e histórias numerados")
    void readmeNumerado(String prefixo) throws Exception {
        String texto = Files.readString(readme);
        int quantos = switch (prefixo) {
            case "RF" -> 12;
            case "RN" -> 10;
            default -> 15;
        };
        IntStream.rangeClosed(1, quantos).mapToObj(i -> String.format("%s%02d", prefixo, i))
                .forEach(codigo -> assertThat(texto).as("README cita %s", codigo).contains(codigo));
        assertThat(texto).doesNotContain(String.format("%s%02d ", prefixo, quantos + 1));
    }

    @Test
    @DisplayName("o diagrama de casos de uso tem UC01 a UC17 e os atores do enunciado")
    void casosDeUso() throws Exception {
        String puml = ler(docs.resolve("casos-de-uso.puml"));
        IntStream.rangeClosed(1, 17).forEach(i -> assertThat(puml).contains(String.format("UC%02d ", i)));
        assertThat(puml).contains("actor \"Aluno\"", "actor \"Professor\"", "actor \"Secretaria\"", "Sistema de\\nCobranças");
    }

    @Test
    @DisplayName("a tabela de rotas do README corresponde aos endpoints dos controllers")
    void rotasDoReadme() throws Exception {
        Map<String, Set<String>> codigo = endpoints();
        String texto = Files.readString(readme);
        String tabela = texto.substring(texto.indexOf("#### 3. Principais rotas"), texto.indexOf("## 🧪 Testes"));
        Matcher linha = Pattern.compile("(?m)^\\| ((?:`[A-Z]+` ?)+) \\| (.+?) \\|").matcher(tabela);
        Set<String> documentadas = new HashSet<>();
        int linhas = 0;
        while (linha.find()) {
            linhas++;
            Set<String> metodos = achar(linha.group(1), "`([A-Z]+)`");
            Set<String> caminhos = achar(linha.group(2), "`(/api[^`]*)`").stream()
                    .map(c -> normalizar(c.replaceAll("\\?.*", ""))).collect(Collectors.toSet());
            for (String caminho : caminhos) {
                assertThat(codigo).as("rota %s documentada existe", caminho).containsKey(caminho);
                assertThat(codigo.get(caminho)).as("métodos de %s", caminho).containsAnyElementsOf(metodos);
            }
            for (String metodo : metodos)
                assertThat(codigo.entrySet().stream().anyMatch(e -> e.getValue().contains(metodo)
                        && caminhos.stream().anyMatch(c -> e.getKey().startsWith(c))))
                        .as("%s em alguma rota de %s", metodo, caminhos).isTrue();
            documentadas.addAll(caminhos);
        }
        assertThat(linhas).isGreaterThan(5);
        for (String endpoint : codigo.keySet())
            assertThat(documentadas.stream().anyMatch(endpoint::startsWith))
                    .as("endpoint %s aparece no README", endpoint).isTrue();
    }

    private static String normalizar(String caminho) {
        return caminho.replaceAll("\\{[^}]+}", "{}");
    }

    private static Map<String, Set<String>> endpoints() throws Exception {
        Map<String, Set<String>> mapa = new LinkedHashMap<>();
        try (var arquivos = Files.list(Path.of("src/main/java/br/pucminas/matriculas/controller"))) {
            for (Path arquivo : arquivos.toList()) {
                Class<?> c = Class.forName(PACOTE + "controller." + arquivo.getFileName().toString().replace(".java", ""));
                RequestMapping base = c.getAnnotation(RequestMapping.class);
                if (base == null) continue;
                for (Method m : c.getDeclaredMethods()) {
                    String[][] mapeamentos = {
                            m.isAnnotationPresent(GetMapping.class) ? new String[]{"GET", primeiro(m.getAnnotation(GetMapping.class).value())} : null,
                            m.isAnnotationPresent(PostMapping.class) ? new String[]{"POST", primeiro(m.getAnnotation(PostMapping.class).value())} : null,
                            m.isAnnotationPresent(PutMapping.class) ? new String[]{"PUT", primeiro(m.getAnnotation(PutMapping.class).value())} : null,
                            m.isAnnotationPresent(DeleteMapping.class) ? new String[]{"DELETE", primeiro(m.getAnnotation(DeleteMapping.class).value())} : null};
                    for (String[] mp : mapeamentos) {
                        if (mp == null) continue;
                        mapa.computeIfAbsent(normalizar(base.value()[0] + mp[1]), k -> new HashSet<>()).add(mp[0]);
                    }
                }
            }
        }
        return mapa;
    }

    private static String primeiro(String[] valores) {
        return valores.length == 0 ? "" : valores[0];
    }
}
