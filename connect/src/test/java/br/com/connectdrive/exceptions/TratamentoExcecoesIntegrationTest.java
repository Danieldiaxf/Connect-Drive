package br.com.connectdrive.exceptions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class TratamentoExcecoesIntegrationTest {
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18")
            .withDatabaseName("connectdrive")
            .withUsername("connectdrive")
            .withPassword("connectdrive");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {"/usuario/999999", "/usuario/CPF/00000000000", "/usuario/Email/ausente@example.com",
            "/aluno/matricula/ausente", "/instrutor/cnh/00000000000"})
    void consultasIndividuaisAusentesRetornam404(String rota) throws Exception {
        mvc.perform(get(rota))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("USUARIO_NAO_ENCONTRADO"))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isString());
    }

    @Test
    void excluirUsuarioAusenteRetorna404() throws Exception {
        mvc.perform(delete("/usuario/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("USUARIO_NAO_ENCONTRADO"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/usuario/abc", "/instrutor/sexo/INVALIDO", "/instrutor/nota/abc", "/aluno/categoria/INVALIDA"})
    void parametrosIncompativeisRetornam400(String rota) throws Exception {
        mvc.perform(get(rota))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/aluno", "/instrutor"})
    void camposObrigatoriosAusentesRetornam400(String rota) throws Exception {
        mvc.perform(post(rota).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO_DADOS"))
                .andExpect(jsonPath("$.mensagem", containsString("nome: Por favor, informe o seu nome")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "{\"sexo\":\"INVALIDO\"}", "{\"dataNasc\":\"ontem\"}"})
    void corpoInvalidoRetorna400(String corpo) throws Exception {
        mvc.perform(post("/aluno").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
    }

    @Test
    void camposInvalidosNaoExpoemValoresRejeitados() throws Exception {
        mvc.perform(post("/aluno").contentType(MediaType.APPLICATION_JSON)
                        .content(aluno("12345678901", "email-secreto-invalido").replace("Aluno Teste", " ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO_DADOS"))
                .andExpect(jsonPath("$.mensagem", containsString("email:")))
                .andExpect(jsonPath("$.mensagem", containsString("nome:")))
                .andExpect(content().string(not(containsString("email-secreto-invalido"))));
    }

    @Test
    void tipoDeConteudoIncorretoRetorna415() throws Exception {
        mvc.perform(post("/aluno").contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.codigo").value("MIDIA_NAO_SUPORTADA"));
    }

    @Test
    void recursoInexistenteRetorna404Padronizado() throws Exception {
        mvc.perform(get("/api-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("ROTA_NAO_ENCONTRADA"));
    }

    @Test
    void listasVaziasContinuamSendoSucesso() throws Exception {
        mvc.perform(get("/aluno/categoria/E"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/instrutor/nota/9999"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void cpfEEmailDuplicadosRetornam409SemExporSql() throws Exception {
        mvc.perform(post("/aluno").contentType(MediaType.APPLICATION_JSON)
                        .content(aluno("52998224725", "primeiro@example.com")))
                .andExpect(status().isNoContent());
        mvc.perform(post("/aluno").contentType(MediaType.APPLICATION_JSON)
                        .content(aluno("52998224725", "segundo@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLITO_DADOS"))
                .andExpect(content().string(not(containsString("INSERT"))));
        mvc.perform(post("/aluno").contentType(MediaType.APPLICATION_JSON)
                        .content(aluno("11144477735", "primeiro@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLITO_DADOS"));
        mvc.perform(get("/usuario/CPF/52998224725"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Aluno Teste"));
    }

    @Test
    void cnhDuplicadaRetorna409SemDeixarUsuarioParcial() throws Exception {
        mvc.perform(post("/instrutor").contentType(MediaType.APPLICATION_JSON)
                        .content(instrutor("12345678909", "instrutor1@example.com")))
                .andExpect(status().isOk());
        mvc.perform(post("/instrutor").contentType(MediaType.APPLICATION_JSON)
                        .content(instrutor("39053344705", "instrutor2@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLITO_DADOS"));
        mvc.perform(get("/usuario/CPF/39053344705"))
                .andExpect(status().isNotFound());
    }

    private String aluno(String cpf, String email) {
        return """
                {"nome":"Aluno Teste","cpf":"%s","dataNasc":"2000-01-15","sexo":"MASCULINO",
                 "email":"%s","senha":"SenhaTeste123!","telefone":"61999990000",
                 "cidade":"Brasilia","uf":"DF","categoriaPretendida":"B"}
                """.formatted(cpf, email);
    }

    private String instrutor(String cpf, String email) {
        return """
                {"nome":"Instrutor Teste","cpf":"%s","dataNasc":"1990-01-15","sexo":"FEMININO",
                 "email":"%s","senha":"SenhaTeste123!","telefone":"61999990000",
                 "cidade":"Brasilia","uf":"DF","numCnh":"55555555555","categoriaCnh":"B",
                 "carro":"Fiat Argo","placaCarro":"ABC1D23","precoHora":100.00,"anosExperiencia":5}
                """.formatted(cpf, email);
    }
}
