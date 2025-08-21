package org.example.javaprj;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler({ IllegalArgumentException.class, HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class, DataIntegrityViolationException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(Exception ex) {
        String msg = ex.getMessage();
        if (ex instanceof MethodArgumentNotValidException manv && !manv.getBindingResult().getAllErrors().isEmpty()) {
            msg = manv.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        }
        return Map.of("error", msg);
    }

    @ExceptionHandler(ResponseStatusException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> status(ResponseStatusException ex) {
        return Map.of("error", ex.getReason() == null ? ex.getMessage() : ex.getReason());
    }

    // chặn rơi xuống 500 mà không rõ lý do
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> fallback(Exception ex) {
        ex.printStackTrace(); // log ra console để bạn thấy stacktrace
        return Map.of("error", "Internal error: " + ex.getClass().getSimpleName());
    }
}
