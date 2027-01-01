package com.sky.handler;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Objects;

/**
 * Global exception handler, handles business exceptions thrown in the project
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handle business exceptions
     *
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result<?> exceptionHandler(BaseException ex) {
        log.error("Error message: {}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    // RequestBody parameter exception
    // When triggered: when @Valid is used to validate @RequestBody parameters, and the request body violates a constraint (e.g. empty field, wrong length), this exception is thrown.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Class-level validation (e.g. @MultiFieldAssociationCheck) may have no FieldError, so we cannot call requireNonNull
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String errorField = fieldError != null ? fieldError.getField() : "(object)";
        log.error("Error message: {}", ex.getObjectName() + " field " + errorField + " has an invalid value");
        return Result.error(ex.getBindingResult().getAllErrors().get(0).getDefaultMessage());
    }

    // RequestParams or PathVariable parameter exception
    // When @Validated is used in a Controller to validate RequestParams or PathVariable parameters and a constraint is violated, this exception is thrown
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<String> handleValidationExceptions(ConstraintViolationException e) {
        log.error("Error message: {}", e.getLocalizedMessage());
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .findFirst()
                .orElse("Parameter validation failed");
        return Result.error(message);
    }

    // When @ModelAttribute binds query parameters or form data to an object and binding fails (e.g. type conversion error or constraint violation), this exception is thrown
    // When not using @RequestParams, @PathVariable, @RequestBody, the default is @ModelAttribute
    @ExceptionHandler(BindException.class)
    public Result<String> handleValidationExceptions(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        if (fieldError == null) {
            // Class-level validation error, no specific field
            String message = e.getBindingResult().getAllErrors().isEmpty()
                    ? "Parameter validation failed"
                    : e.getBindingResult().getAllErrors().get(0).getDefaultMessage();
            log.error("Error: validation error: {}", message);
            return Result.error(message);
        }
        // Get the field name
        String fieldName = fieldError.getField();
        // Get the error code (to tell type conversion failures from validation failures)
        String errorCode = fieldError.getCode();
        // Return a different error message depending on the error code
        if ("typeMismatch".equals(errorCode)) {
            // Type conversion failed
            String requireTypeName = Objects.requireNonNull(e.getFieldType(fieldName)).getSimpleName();
            String errorMessage = String.format("Field '%s' expected type %s", fieldName, requireTypeName);
            log.error("Error: type conversion error: {}", errorMessage);
            return Result.error(errorMessage);
        } else {
            // Validation failed
            String validationMessage = fieldError.getDefaultMessage();
            String errorMessage = String.format("Field '%s' validation failed: %s", fieldName, validationMessage);
            log.error("Error: validation error: {}", errorMessage);
            return Result.error(validationMessage);
        }
    }

    // When @RequestBody receives parameters, HttpMessageNotReadableException means type conversion failed
    // Need to tell a type conversion error apart from malformed JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> exceptionHandler(HttpMessageNotReadableException exception) {
        Throwable throwable = exception.getCause(); // Get the root cause
        if (throwable instanceof InvalidFormatException) {
            InvalidFormatException e = (InvalidFormatException) throwable;
            log.error("Type conversion error", e);
            String simpleName = e.getTargetType().getSimpleName();
            return Result.error("Type error, expected type: " + simpleName + ", input value: [" + e.getValue() + "]");
        } else if (throwable instanceof JsonParseException) {
            log.error("Invalid JSON format", exception);
            return Result.error("Invalid JSON format, please check");
        } else {
            log.error("Failed to parse request body", exception);
            return Result.error("Failed to parse request body");
        }
    }

    // RequestParams missing value exception
    // Triggered when a required query parameter (@RequestParam) or path parameter (@PathVariable) is missing
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<String> exceptionHandler(MissingServletRequestParameterException exception) {
        String name = exception.getParameterName();
        log.error("Error message: {}", name + " parameter is missing");
        return Result.error(name + " parameter is missing");
    }

    // RequestParams or PathVariable parameter type mismatch exception
    // Triggered when a query or path parameter type does not match the type declared in the Controller method
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<String> exceptionHandler(MethodArgumentTypeMismatchException exception) {
        String name = exception.getName();
        String requiredTypeName = Objects.requireNonNull(exception.getRequiredType()).getSimpleName();
        log.error("Error message: {}", name + " type mismatch, expected type: " + requiredTypeName);
        return Result.error(name + " type mismatch, expected type: " + requiredTypeName);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<String> exceptionHandler(HttpRequestMethodNotSupportedException exception) {
        log.error("Error message: {}", exception.getMessage());
        return Result.error("Unsupported request method");
    }

    // Unexpected exception: the full stack trace is only logged; internal details (SQL, class names, null pointers, etc.) are not returned to the client
    @ExceptionHandler({Exception.class})
    public Result<?> exceptionHandler(Exception e) {
        log.error("Error message: ", e);
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }

}
