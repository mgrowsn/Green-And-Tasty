package com.epam.edp.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String MESSAGE = "message";

    // FOR API that have role but NO API found in Dispatcher Servlet
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", 404);
        body.put("error", "Not Found");
        body.put(MESSAGE, "The requested API does not exist.");
        body.put("path", ex.getRequestURL());

        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Object> badCredentials(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleException(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> handleBadRequest(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Object> handleConflictException(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Object> handleForbiddenException(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(MethodNotAllowedException.class)
    public ResponseEntity<Object> handleMethodNotAllowed(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(PayloadException.class)
    public ResponseEntity<Object> handlePayloadException(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.PAYLOAD_TOO_LARGE);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFoundException(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Object> handleUnauthorizedException(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UnprocessableException.class)
    public ResponseEntity<Object> handleUnProcessableException(Exception ex){
        return new ResponseEntity<>(Map.of(MESSAGE,ex.getMessage()), HttpStatus.UNPROCESSABLE_ENTITY);
    }

}
