package io.github.hchauhandev.evolution.web;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * The one place that turns a failure into a reply.
 *
 * <p>The format is the standard one for web APIs, "problem details" (RFC 9457). The parent class already produces it
 * for every error Spring MVC raises itself, such as a missing parameter or an unknown address.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** Adds which value was wrong and why. Spring's own reply only says that validation failed. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ex.getBody();
        problem.setProperty("errors", invalidValues(ex));
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    /** Anything nobody planned for. The log gets the cause; the caller must not, because it can reveal internals. */
    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected failure while answering a request", ex);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on our side. Please try again.");
    }

    private static List<InvalidValue> invalidValues(HandlerMethodValidationException ex) {
        return ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> new InvalidValue(nameOf(result), error.getDefaultMessage())))
                .toList();
    }

    private static String nameOf(ParameterValidationResult result) {
        return result.getMethodParameter().getParameterName();
    }

    private record InvalidValue(String field, String message) {}
}
