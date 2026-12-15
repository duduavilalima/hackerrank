package com.example.hackerrank.practice.api.trades.exception;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * S01/S02 — Tratamento global de erros no padrão RFC 9457 ({@link ProblemDetail}).
 *
 * <p>Toda resposta de erro tem {@code Content-Type: application/problem+json} e os campos
 * {@code type}, {@code title}, {@code status} e {@code detail}:
 * <ul>
 *   <li>Validação → 400, com a extensão {@code errors} ({@code { "campo": "mensagem" }}, como no S01).</li>
 *   <li>Paginação inválida (S03) → 400, também com a extensão {@code errors}.</li>
 *   <li>Trade inexistente → 404, com a extensão {@code message = "Trade not found"} (S01).</li>
 *   <li>JSON malformado ou com tipo errado → 400, {@code title = "Malformed request"}.</li>
 *   <li>Exceção inesperada → 500 genérico. Os detalhes vão só para o log, nunca para o corpo.</li>
 * </ul>
 *
 * <p>Estende {@link ResponseEntityExceptionHandler} para que as exceções padrão do Spring MVC
 * (405, 415, 406, parâmetro com tipo errado etc.) também saiam como ProblemDetail com o status
 * certo, em vez de caírem no handler genérico de {@code Exception} e virarem 500.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s02--tratamento-global-de-erros-e-problem-details--20-min">Enunciado S02</a>
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Identificadores estáveis dos tipos de problema (RFC 9457, membro {@code type}). */
    static final URI VALIDATION_ERROR = URI.create("urn:problem-type:validation-error");
    static final URI MALFORMED_REQUEST = URI.create("urn:problem-type:malformed-request");
    static final URI INVALID_PAGE_REQUEST = URI.create("urn:problem-type:invalid-page-request");
    static final URI TRADE_NOT_FOUND = URI.create("urn:problem-type:trade-not-found");
    static final URI INTERNAL_ERROR = URI.create("urn:problem-type:internal-error");

    /** Falha de {@code @Valid}: 400 com a extensão {@code errors}. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // Uma mensagem por campo (a primeira); o nome sai em snake_case, como no JSON.
            errors.putIfAbsent(toSnakeCase(error.getField()), error.getDefaultMessage());
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Request validation failed for " + errors.size() + " field(s)");
        problem.setType(VALIDATION_ERROR);
        problem.setTitle("Validation failed");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    /** Corpo ilegível: JSON quebrado, campo com tipo errado ({@code "shares": "muitas"}) ou corpo ausente. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        // A mensagem do Jackson não vai para o corpo: ela expõe nomes de classes internas.
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Request body is missing or is not valid JSON for this resource");
        problem.setType(MALFORMED_REQUEST);
        problem.setTitle("Malformed request");
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    /** Trade inexistente: 404, mantendo a extensão {@code message} do contrato do S01. */
    @ExceptionHandler(TradeNotFoundException.class)
    public ProblemDetail handleTradeNotFound(TradeNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "Trade with id " + ex.getId() + " was not found");
        problem.setType(TRADE_NOT_FOUND);
        problem.setTitle("Trade not found");
        problem.setProperty("message", ex.getMessage());
        return problem;
    }

    /** S03 — {@code page}, {@code size} ou {@code sort} inválidos: 400 com a extensão {@code errors}. */
    @ExceptionHandler(InvalidPageRequestException.class)
    public ProblemDetail handleInvalidPageRequest(InvalidPageRequestException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Invalid value for " + ex.getErrors().size() + " pagination parameter(s)");
        problem.setType(INVALID_PAGE_REQUEST);
        problem.setTitle("Invalid pagination parameters");
        problem.setProperty("errors", ex.getErrors());
        return problem;
    }

    /**
     * Qualquer outra exceção: 500 com mensagem genérica. O stack trace e a mensagem original
     * podem conter dados sensíveis, então ficam só no log do servidor.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error while handling request", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.");
        problem.setType(INTERNAL_ERROR);
        problem.setTitle("Internal server error");
        return problem;
    }

    /** {@code userId} → {@code user_id}: o erro usa o mesmo nome de campo que o cliente enviou. */
    private static String toSnakeCase(String field) {
        return field.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }
}
