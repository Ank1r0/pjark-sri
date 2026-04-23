package edu.pja.s22734.spring04secutiry.error;

import edu.pja.s22734.spring04secutiry.dto.ValidationErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@ControllerAdvice
public class restErrorsHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorMessage> handleValidationError(MethodArgumentNotValidException e)
    {
        Map<String, List<String>> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.groupingBy(FieldError::getField,
                        Collectors.mapping(FieldError::getDefaultMessage,Collectors.toList())));

        ValidationErrorMessage validationErrorMessage = ValidationErrorMessage.builder()
                .errors(errors)
                .build();
        return new ResponseEntity<>(validationErrorMessage, HttpStatus.BAD_REQUEST);
    }
}
