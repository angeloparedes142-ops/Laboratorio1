package pe.edu.utp.techlab.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.utp.techlab.exception.CategoryNotFoundException;
import pe.edu.utp.techlab.exception.CourseNotFoundException;
import pe.edu.utp.techlab.exception.DuplicateCourseTitleException;
import pe.edu.utp.techlab.exception.InvalidCourseDataException;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = CourseController.class)
public class CourseApiExceptionHandler {

    @ExceptionHandler(CourseNotFoundException.class)
    public ProblemDetail handleNotFound(CourseNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Recurso no encontrado");
        pd.setType(URI.create("https://techlab.utp.edu.pe/errors/not-found"));
        return pd;
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ProblemDetail handleCategoryNotFound(CategoryNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Categoría no válida");
        pd.setType(URI.create("https://techlab.utp.edu.pe/errors/invalid-category"));
        return pd;
    }

    @ExceptionHandler(DuplicateCourseTitleException.class)
    public ProblemDetail handleDuplicate(DuplicateCourseTitleException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Conflicto de entidad");
        pd.setType(URI.create("https://techlab.utp.edu.pe/errors/duplicate-title"));
        return pd;
    }

    @ExceptionHandler(InvalidCourseDataException.class)
    public ProblemDetail handleInvalidData(InvalidCourseDataException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Datos inválidos");
        pd.setType(URI.create("https://techlab.utp.edu.pe/errors/invalid-data"));
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "La solicitud contiene campos inválidos.");
        pd.setTitle("Error de validación");
        pd.setType(URI.create("https://techlab.utp.edu.pe/errors/validation-error"));
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        pd.setProperty("invalidParams", errors);
        return pd;
    }
}
