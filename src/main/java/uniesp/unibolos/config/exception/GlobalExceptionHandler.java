package uniesp.unibolos.config.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import uniesp.unibolos.shared.exception.RegraNegocioException;

import java.net.URI;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail tratarConflitoDeIntegridade(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Um registro com os dados informados já existe ou viola uma restrição de integridade.");
        problem.setTitle("Conflito de dados");
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException exception,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Recurso não encontrado");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("recurso", exception.getRecurso());
        problem.setProperty("identificador", exception.getIdentificador());
        return problem;
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail tratarRegraNegocio(RegraNegocioException exception, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                exception.getMessage());
        problem.setTitle("Regra de negócio violada");
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException exception, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Erro na validação dos campos informados");
        problem.setTitle("Dados de requisição inválidos");
        problem.setInstance(URI.create(request.getRequestURI()));

        Map<String, String> erros = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                erros.put(error.getField(), error.getDefaultMessage()));
        problem.setProperty("erros", erros);
        return problem;
    }

    @ExceptionHandler(BindException.class)
    public ProblemDetail tratarErroDeConversaoDeParametro(BindException exception, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Um ou mais parâmetros da consulta são inválidos.");
        problem.setTitle("Parâmetros inválidos");
        problem.setInstance(URI.create(request.getRequestURI()));

        Map<String, String> erros = new HashMap<>();
        for (FieldError erro : exception.getBindingResult().getFieldErrors()) {
            Class<?> tipo = exception.getBindingResult().getFieldType(erro.getField());
            String detalhe = tipo != null && tipo.isEnum()
                    ? "Valor inválido. Valores aceitos: " + valoresEnum(tipo) + "."
                    : erro.getDefaultMessage();
            erros.put(erro.getField(), detalhe);
        }
        problem.setProperty("erros", erros);
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail tratarTipoDeParametroInvalido(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request) {
        Class<?> tipo = exception.getRequiredType();
        String detalhe = tipo != null && tipo.isEnum()
                ? "O parâmetro '%s' deve ser um destes valores: %s."
                        .formatted(exception.getName(), valoresEnum(tipo))
                : "O parâmetro '%s' possui um formato inválido."
                        .formatted(exception.getName());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalhe);
        problem.setTitle("Parâmetro inválido");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("parametro", exception.getName());
        return problem;
    }

    private String valoresEnum(Class<?> tipo) {
        return String.join(", ", Arrays.stream(tipo.getEnumConstants())
                .map(Object::toString)
                .toList());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail tratarCorpoRequisicaoInvalido(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Verifique os tipos, formatos e valores informados no corpo da requisição.");
        problem.setTitle("Dados de requisição inválidos");
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
