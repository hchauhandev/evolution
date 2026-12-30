package io.github.hchauhandev.evolution.web;

import io.github.hchauhandev.evolution.application.PlanNotFoundException;
import io.github.hchauhandev.evolution.application.ai.AiSwitchedOffException;
import io.github.hchauhandev.evolution.application.ai.DailyLimitReachedException;
import io.github.hchauhandev.evolution.application.ai.ModelUnavailableException;
import io.github.hchauhandev.evolution.application.ai.UnusableReplyException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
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

    /** The same addition for values sent in the body. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ex.getBody();
        problem.setProperty(
                "errors",
                ex.getBindingResult().getFieldErrors().stream()
                        .map(error -> new InvalidValue(error.getField(), error.getDefaultMessage()))
                        .toList());
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @ExceptionHandler(PlanNotFoundException.class)
    ProblemDetail handlePlanNotFound(PlanNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(AiSwitchedOffException.class)
    ProblemDetail handleAiSwitchedOff() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, "AI features are switched off for now. Everything else works.");
    }

    @ExceptionHandler(DailyLimitReachedException.class)
    ProblemDetail handleDailyLimitReached(DailyLimitReachedException ex) {
        return modelFailure(
                ex,
                HttpStatus.SERVICE_UNAVAILABLE,
                "The AI has answered as many questions as it can for one day. Please come back tomorrow.");
    }

    @ExceptionHandler(ModelUnavailableException.class)
    ProblemDetail handleModelUnavailable(ModelUnavailableException ex) {
        return modelFailure(
                ex,
                HttpStatus.SERVICE_UNAVAILABLE,
                "The AI cannot be reached right now. Please try again in a few minutes.");
    }

    @ExceptionHandler(UnusableReplyException.class)
    ProblemDetail handleUnusableReply(UnusableReplyException ex) {
        return modelFailure(
                ex, HttpStatus.BAD_GATEWAY, "The AI did not give a complete answer this time. Please ask once more.");
    }

    /** Nobody is signed in. The security rules send their refusals here too. */
    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail handleNotSignedIn() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Please sign in first.");
    }

    /** Most often a request that did not come from this app's own page. */
    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleNotAllowed() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "This request is not allowed.");
    }

    /** Anything nobody planned for. The log gets the cause; the caller must not, because it can reveal internals. */
    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected failure while answering a request", ex);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on our side. Please try again.");
    }

    /** Logs the reason only. The cause can repeat what the person wrote, and goals are personal. */
    private static ProblemDetail modelFailure(RuntimeException ex, HttpStatus status, String wordsForThePerson) {
        log.warn("A question to the model has no usable answer: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(status, wordsForThePerson);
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
