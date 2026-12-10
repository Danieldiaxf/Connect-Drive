package br.com.connectdrive.exceptions;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.slf4j.LoggerFactory;
import org.springframework.dao.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {
    private final FalhaController controller = new FalhaController();
    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    static Stream<Arguments> erros() {
        return Stream.of(
                Arguments.of(new UserNotFound("Usuǭrio nǜo encontrado."), 404, "USUARIO_NAO_ENCONTRADO"),
                Arguments.of(new DataIntegrityViolationException("SQL secreto"), 409, "CONFLITO_DADOS"),
                Arguments.of(new DuplicateKeyException("SQL secreto"), 409, "CONFLITO_DADOS"),
                Arguments.of(new DataAccessResourceFailureException("SQL secreto"), 503, "BANCO_INDISPONIVEL"),
                Arguments.of(new CannotCreateTransactionException("SQL secreto"), 503, "BANCO_INDISPONIVEL"),
                Arguments.of(new CannotAcquireLockException("SQL secreto"), 503, "BANCO_INDISPONIVEL"),
                Arguments.of(new QueryTimeoutException("SQL secreto"), 503, "BANCO_INDISPONIVEL"),
                Arguments.of(new InvalidDataAccessResourceUsageException("SQL secreto"), 500, "ERRO_BANCO_DADOS"),
                Arguments.of(new IllegalStateException("detalhe secreto"), 500, "ERRO_INTERNO"),
                Arguments.of(new IllegalArgumentException("Dados inválidos."), 400, "REQUISICAO_INVALIDA"),
                Arguments.of(new ResponseStatusException(HttpStatus.NOT_FOUND, "detalhe secreto"), 404, "ROTA_NAO_ENCONTRADA"),
                Arguments.of(new ResponseStatusException(HttpStatus.valueOf(413), "detalhe secreto"), 413, "REQUISICAO_MUITO_GRANDE"),
                Arguments.of(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "detalhe secreto"), 503, "SERVICO_INDISPONIVEL")
        );
    }

    @ParameterizedTest
    @MethodSource("erros")
    void deveMapearExcecoesSemExporDetalhes(RuntimeException erro, int httpStatus, String codigo) throws Exception {
        controller.erro = erro;
        mvc.perform(get("/falha"))
                .andExpect(status().is(httpStatus))
                .andExpect(jsonPath("$", aMapWithSize(3)))
                .andExpect(jsonPath("$.codigo").value(codigo))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp", matchesPattern("^\\d{4}-.*Z$")))
                .andExpect(content().string(not(containsString("secreto"))))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void devePreservar405EHeaderAllow() throws Exception {
        mvc.perform(post("/falha"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("GET")))
                .andExpect(jsonPath("$.codigo").value("METODO_NAO_PERMITIDO"));
    }

    @Test
    void deveTratarRotaInexistente() throws Exception {
        mvc.perform(get("/rota-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("ROTA_NAO_ENCONTRADA"));
    }

    @Test
    void devePreservar406() throws Exception {
        mvc.perform(get("/json").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void deveRegistrarContextoEstruturadoECausaDeFalhaInterna() throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            controller.erro = new IllegalStateException("causa técnica");
            mvc.perform(get("/falha/12345678901")).andExpect(status().isInternalServerError());
            ILoggingEvent evento = appender.list.get(0);
            assertEquals(Level.ERROR, evento.getLevel());
            assertNotNull(evento.getThrowableProxy());
            assertTrue(evento.getKeyValuePairs().stream()
                    .anyMatch(pair -> pair.key.equals("codigo") && pair.value.equals("ERRO_INTERNO")));
            assertTrue(evento.getKeyValuePairs().stream()
                    .anyMatch(pair -> pair.key.equals("rota") && pair.value.equals("/falha/{cpf}")));
            assertFalse(evento.getKeyValuePairs().toString().contains("12345678901"));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @RestController
    static class FalhaController {
        RuntimeException erro;

        @GetMapping("/falha")
        public void falhar() {
            throw erro;
        }

        @GetMapping("/falha/{cpf}")
        public void falharComCpf(@PathVariable String cpf) {
            throw erro;
        }

        @GetMapping(value = "/json", produces = "application/json")
        public String json() {
            return "{}";
        }
    }
}
