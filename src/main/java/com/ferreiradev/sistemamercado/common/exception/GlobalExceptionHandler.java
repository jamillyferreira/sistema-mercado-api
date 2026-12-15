package com.ferreiradev.sistemamercado.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

   @ExceptionHandler(ResourceNotFoundException.class)
   public ProblemDetail handleNotFound(ResourceNotFoundException exception) {
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.NOT_FOUND,
              exception.getMessage()
      );
      problemDetail.setTitle("Recurso não encontrado");
      problemDetail.setType(URI.create("urn:problem-type:resource-not-found"));
      problemDetail.setProperty("timestamp", Instant.now());

      return problemDetail;
   }

   @ExceptionHandler(BusinessException.class)
   public ProblemDetail handleBusinessException(BusinessException exception) {
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.UNPROCESSABLE_CONTENT,
              exception.getMessage()
      );
      problemDetail.setTitle("Regra de negócio violada");
      problemDetail.setType(URI.create("urn:problem-type:business-exception"));
      problemDetail.setProperty("timestamp", Instant.now());
      return problemDetail;
   }

   @ExceptionHandler(ResourceConflictException.class)
   public ProblemDetail handleResourceConflictException(ResourceConflictException exception) {
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.CONFLICT,
              exception.getMessage()
      );
      problemDetail.setTitle("Conflito de dados");
      problemDetail.setType(URI.create("urn:problem-type:resource-conflict"));
      problemDetail.setProperty("timestamp", Instant.now());
      return problemDetail;
   }

   @ExceptionHandler(MethodArgumentNotValidException.class)
   public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.BAD_REQUEST,
              "Um ou mais campos estão inválidos. Corrija e tente novamente."
      );
      problemDetail.setTitle("Erro de validação");
      problemDetail.setType(URI.create("urn:problem-type:validation-error"));
      problemDetail.setProperty("timestamp", Instant.now());

      Map<String, String> fields = ex.getBindingResult().getFieldErrors()
              .stream()
              .collect(Collectors.toMap(
                      FieldError::getField,
                      fieldError -> fieldError.getDefaultMessage() != null
                              ? fieldError.getDefaultMessage()
                              : "Campo inválido",
                      (existingValue, newValue) -> existingValue
              ));
      problemDetail.setProperty("fields", fields);
      return problemDetail;
   }

   @ExceptionHandler(InvalidCredentialsException.class)
   public ProblemDetail handleInvalidCredentialsException(InvalidCredentialsException ex) {
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.UNAUTHORIZED,
              ex.getMessage()
      );
      problemDetail.setTitle("Falha na autenticação");
      problemDetail.setType(URI.create("urn:problem-type:invalid-credentials"));
      problemDetail.setProperty("timestamp", Instant.now());
      return problemDetail;
   }

   @ExceptionHandler(AccessDeniedException.class)
   public ProblemDetail handleAccessDeniedException(AccessDeniedException ex) {
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.FORBIDDEN,
              "Você não tem permissão para realizar esta ação"
      );
      problemDetail.setTitle("Acesso negado");
      problemDetail.setType(URI.create("urn:problem-type:access-denied"));
      problemDetail.setProperty("timestamp", Instant.now());
      return problemDetail;
   }

}