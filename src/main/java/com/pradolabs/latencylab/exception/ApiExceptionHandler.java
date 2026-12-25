package com.pradolabs.latencylab.exception;

import com.pradolabs.latencylab.config.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StringUtils;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Object> handleUserNotFound(UserNotFoundException ex, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Usuário não encontrado");
        problem.setProperty("code", "user_not_found");
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        List<Map<String, Object>> details = ex.getConstraintViolations().stream()
                .map(violation -> detail(
                        violation.getPropertyPath().toString(),
                        violation.getMessage(),
                        "invalid"))
                .toList();
        return handleExceptionInternal(ex, validationProblem(details), new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        String requestId = requestId(request);
        log.error("Erro inesperado [requestId={}]", requestId, ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno inesperado.");
        problem.setTitle("Erro interno");
        problem.setProperty("code", "internal_error");
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        List<Map<String, Object>> details = ex.getBindingResult().getFieldErrors().stream()
                .map(this::fieldErrorDetail)
                .toList();
        return handleExceptionInternal(ex, validationProblem(details), headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        List<Map<String, Object>> details = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> detail(
                                parameterName(result),
                                error.getDefaultMessage(),
                                errorCode(error))))
                .toList();
        if (details.isEmpty()) {
            details = ex.getAllErrors().stream()
                    .map(error -> detail(null, error.getDefaultMessage(), errorCode(error)))
                    .toList();
        }
        return handleExceptionInternal(ex, validationProblem(details), headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        String name = ex instanceof MethodArgumentTypeMismatchException mismatch
                ? mismatch.getName()
                : (ex.getPropertyName() != null ? ex.getPropertyName() : "parâmetro");
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "O parâmetro '%s' possui um valor inválido.".formatted(name));
        problem.setTitle("Parâmetro inválido");
        problem.setProperty("code", "invalid_parameter");
        problem.setProperty("details", List.of(detail(name, "Valor inválido.", "invalid_format")));
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request
    ) {
        ProblemDetail problem;
        if (body instanceof ProblemDetail existingProblem) {
            problem = existingProblem;
        } else if (body == null) {
            problem = ProblemDetail.forStatusAndDetail(statusCode, "A requisição não pôde ser processada.");
        } else {
            return super.handleExceptionInternal(ex, body, headers, statusCode, request);
        }

        enrichProblem(problem, ex, statusCode, request);
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        return super.handleExceptionInternal(ex, problem, responseHeaders, statusCode, request);
    }

    private ProblemDetail validationProblem(List<Map<String, Object>> details) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "A validação da requisição falhou.");
        problem.setTitle("Erro de validação");
        problem.setProperty("code", "validation_error");
        problem.setProperty("details", details);
        return problem;
    }

    private void enrichProblem(
            ProblemDetail problem,
            Exception ex,
            HttpStatusCode status,
            WebRequest request
    ) {
        if (problem.getInstance() == null) {
            problem.setInstance(URI.create(requestPath(request)));
        }
        Map<String, Object> properties = problem.getProperties();
        if (properties == null || !properties.containsKey("code")) {
            problem.setProperty("code", defaultCode(ex, status));
        }
        problem.setProperty("requestId", requestId(request));
    }

    private String defaultCode(Exception ex, HttpStatusCode status) {
        if (ex instanceof MethodArgumentNotValidException
                || ex instanceof HandlerMethodValidationException
                || ex instanceof ConstraintViolationException) {
            return "validation_error";
        }
        if (ex instanceof TypeMismatchException || ex instanceof MissingServletRequestParameterException) {
            return "invalid_parameter";
        }
        if (ex instanceof HttpMessageNotReadableException) {
            return "malformed_request";
        }
        if (ex instanceof NoResourceFoundException || ex instanceof NoHandlerFoundException) {
            return "not_found";
        }
        return switch (status.value()) {
            case 400 -> "bad_request";
            case 404 -> "not_found";
            case 405 -> "method_not_allowed";
            case 406 -> "not_acceptable";
            case 415 -> "unsupported_media_type";
            default -> status.is5xxServerError() ? "internal_error" : "http_error";
        };
    }

    private Map<String, Object> fieldErrorDetail(FieldError error) {
        return detail(error.getField(), error.getDefaultMessage(), error.getCode());
    }

    private Map<String, Object> detail(String field, String message, String code) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("field", field != null ? field : "request");
        detail.put("message", message != null ? message : "Valor inválido.");
        detail.put("code", code != null ? code : "invalid");
        return detail;
    }

    private String parameterName(ParameterValidationResult result) {
        var parameter = result.getMethodParameter();
        RequestParam requestParam = parameter.getParameterAnnotation(RequestParam.class);
        if (requestParam != null && StringUtils.hasText(requestParam.name())) {
            return requestParam.name();
        }
        PathVariable pathVariable = parameter.getParameterAnnotation(PathVariable.class);
        if (pathVariable != null && StringUtils.hasText(pathVariable.value())) {
            return pathVariable.value();
        }
        return parameter.getParameterName() != null
                ? parameter.getParameterName()
                : "arg" + parameter.getParameterIndex();
    }

    private String errorCode(MessageSourceResolvable error) {
        String[] codes = error.getCodes();
        return codes != null && codes.length > 0 ? codes[0] : "invalid";
    }

    private String requestPath(WebRequest request) {
        if (request instanceof ServletWebRequest servletRequest) {
            return servletRequest.getRequest().getRequestURI();
        }
        return "/";
    }

    private String requestId(WebRequest request) {
        if (request instanceof ServletWebRequest servletRequest) {
            HttpServletRequest httpRequest = servletRequest.getRequest();
            return RequestIdFilter.resolve(httpRequest);
        }
        return UUID.randomUUID().toString();
    }
}
