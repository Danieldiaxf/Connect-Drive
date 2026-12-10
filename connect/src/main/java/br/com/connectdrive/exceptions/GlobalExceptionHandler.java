package br.com.connectdrive.exceptions;

import br.com.connectdrive.dto.resp.ErroResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(UserNotFound.class)
    public ResponseEntity<Object> handleUserNotFound(UserNotFound ex, WebRequest request) {
        return responder(ex, HttpStatus.NOT_FOUND, "USUARIO_NAO_ENCONTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<Object> handleCredenciaisInvalidas(CredenciaisInvalidasException ex, WebRequest request) {
        return responder(ex, HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS", ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        return responder(ex, HttpStatus.BAD_REQUEST, "REQUISICAO_INVALIDA", ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
        return responder(ex, HttpStatus.CONFLICT, "CONFLITO_DADOS",
                "Os dados informados conflitam com um registro existente ou uma restrição do banco.", request);
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class,
            TransientDataAccessException.class})
    public ResponseEntity<Object> handleDatabaseUnavailable(Exception ex, WebRequest request) {
        return responder(ex, HttpStatus.SERVICE_UNAVAILABLE, "BANCO_INDISPONIVEL",
                "Não foi possível acessar o banco de dados neste momento. Tente novamente mais tarde.", request);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Object> handleDatabaseError(DataAccessException ex, WebRequest request) {
        return responder(ex, HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_BANCO_DADOS",
                "Não foi possível concluir a operação no banco de dados.", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedError(Exception ex, WebRequest request) {
        return responder(ex, HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_INTERNO",
                "Erro interno do servidor.", request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ErroResponseDTO erro = identificarErro(ex, status);
        registrar(ex, status, erro.codigo(), request);

        return super.handleExceptionInternal(ex, erro, headers, status, request);
    }

    private ErroResponseDTO identificarErro(Exception ex, HttpStatusCode status) {
        if (ex instanceof MethodArgumentNotValidException validacao) {
            return criarErro("VALIDACAO_DADOS", mensagemDeValidacao(validacao));
        }

        if (ex instanceof HttpMessageNotReadableException naoLegivel) {
            IllegalArgumentException ilegal = encontrarCausa(naoLegivel, IllegalArgumentException.class);
            if (ilegal != null) {
                return criarErro("REQUISICAO_INVALIDA", ilegal.getMessage());
            }
            return criarErro("REQUISICAO_INVALIDA",
                    "JSON inválido, corpo ausente ou valor incompatível com o campo informado.");
        }

        if (ex instanceof MethodArgumentTypeMismatchException parametro) {
            IllegalArgumentException ilegal = encontrarCausa(parametro, IllegalArgumentException.class);
            if (ilegal != null) {
                return criarErro("PARAMETRO_INVALIDO", ilegal.getMessage());
            }
            return criarErro("PARAMETRO_INVALIDO",
                    "O parâmetro '" + parametro.getName() + "' possui um formato inválido.");
        }

        return switch (status.value()) {
            case 400 -> criarErro("REQUISICAO_INVALIDA", "Requisição inválida.");
            case 404 -> criarErro("ROTA_NAO_ENCONTRADA", "O recurso solicitado não foi encontrado.");
            case 405 -> criarErro("METODO_NAO_PERMITIDO", "O método HTTP não é permitido para este recurso.");
            case 406 -> criarErro("RESPOSTA_NAO_ACEITAVEL", "O formato de resposta solicitado não é suportado.");
            case 413 -> criarErro("REQUISICAO_MUITO_GRANDE", "A requisição excede o tamanho permitido.");
            case 415 -> criarErro("MIDIA_NAO_SUPORTADA", "O tipo de conteúdo enviado não é suportado.");
            case 503 -> criarErro("SERVICO_INDISPONIVEL", "Serviço temporariamente indisponível.");
            default -> status.is5xxServerError()
                    ? criarErro("ERRO_INTERNO", "Erro interno do servidor.")
                    : criarErro("ERRO_HTTP", "Não foi possível atender à requisição.");
        };
    }

    private String mensagemDeValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .distinct()
                .sorted()
                .collect(Collectors.joining("; "));

        return mensagem.isEmpty() ? "Os dados informados são inválidos." : mensagem;
    }

    private ErroResponseDTO criarErro(String codigo, String mensagem) {
        return new ErroResponseDTO(codigo, mensagem, Instant.now());
    }

    private ResponseEntity<Object> responder(Exception ex, HttpStatus status, String codigo,
            String mensagem, WebRequest request) {
        registrar(ex, status, codigo, request);
        return ResponseEntity.status(status).body(criarErro(codigo, mensagem));
    }

    private <T extends Throwable> T encontrarCausa(Throwable ex, Class<T> tipo) {
        Throwable atual = ex;
        while (atual != null) {
            if (tipo.isInstance(atual)) {
                return tipo.cast(atual);
            }
            atual = atual.getCause();
        }
        return null;
    }

    private void registrar(Exception ex, HttpStatusCode status, String codigo, WebRequest request) {
        String metodo = "desconhecido";
        Object rota = "sem_rota";
        if (request instanceof ServletWebRequest servletRequest) {
            metodo = servletRequest.getRequest().getMethod();
            Object pattern = servletRequest.getRequest().getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
            if (pattern != null) {
                rota = pattern;
            }
        }

        var evento = status.is5xxServerError() ? log.atError().setCause(ex) : log.atWarn();
        evento.addKeyValue("codigo", codigo)
                .addKeyValue("status", status.value())
                .addKeyValue("metodo", metodo)
                .addKeyValue("rota", rota)
                .addKeyValue("excecao", ex.getClass().getSimpleName())
                .log("Falha ao processar requisição");
    }
}
