package com.mkam.kursinis.api;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.InvalidLoginException;
import com.mkam.kursinis.db.RecordConflictException;
import com.mkam.kursinis.db.RecordNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestControllerAdvice
public class ApiErrors extends ResponseEntityExceptionHandler {
    public record ErrorResponse(int status, String message) {
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Object> unauthorized(UnauthorizedException error) {
        return response(401, error.getMessage());
    }

    @ExceptionHandler(InvalidLoginException.class)
    public ResponseEntity<Object> badLogin(InvalidLoginException error) {
        return response(401, error.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> forbidden(AccessDeniedException error) {
        return response(403, error.getMessage());
    }

    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<Object> missing(RecordNotFoundException error) {
        return response(404, error.getMessage());
    }

    @ExceptionHandler(RecordConflictException.class)
    public ResponseEntity<Object> conflict(RecordConflictException error) {
        return response(409, error.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> invalid(IllegalArgumentException error) {
        return response(400, error.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception error, Object body,
                                                             HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = switch (status.value()) {
            case 400 -> "Netinkamas JSON arba užklausos parametras.";
            case 404 -> "Išteklius nerastas.";
            case 405 -> "HTTP metodas neleidžiamas.";
            case 415 -> "Naudokite Content-Type: application/json.";
            default -> "Užklausos apdoroti nepavyko.";
        };
        return new ResponseEntity<>(new ErrorResponse(status.value(), message), headers, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && (sql.getErrorCode() == 1062
                    || sql.getErrorCode() == 1451 || sql.getErrorCode() == 1452)) {
                return response(409, "Įrašas jau egzistuoja arba yra susietas su kitais įrašais.");
            }
        }
        Logger.getLogger(ApiErrors.class.getName()).log(Level.SEVERE, "API operacija nepavyko", error);
        return response(500, "Vidinė serverio klaida.");
    }

    private ResponseEntity<Object> response(int status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, message));
    }
}
