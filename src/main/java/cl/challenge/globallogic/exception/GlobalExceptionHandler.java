package cl.challenge.globallogic.exception;

import cl.challenge.globallogic.dto.response.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handle(Exception e) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now().toString(),
                400,
                e.getMessage()
        );

        return ResponseEntity.badRequest()
                .body(Collections.singletonMap("error", Collections.singletonList(error)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> errors = new ArrayList<>();
        Map<String, Object> errorDetail = new HashMap<>();

        String message = ex.getBindingResult().getFieldErrors().stream()
                .filter(e -> "NotBlank".equals(e.getCode()))
                .map(e -> e.getDefaultMessage())
                .findFirst()
                .orElse(ex.getBindingResult().getAllErrors().get(0).getDefaultMessage());

        errorDetail.put("timestamp", java.time.LocalDateTime.now().toString());
        errorDetail.put("codigo", 400);
        errorDetail.put("detail", message);

        errors.add(errorDetail);
        response.put("error", errors);

        return ResponseEntity.badRequest().body(response);
    }
}

