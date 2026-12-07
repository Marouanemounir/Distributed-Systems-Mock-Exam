package ma.enset.inventoryservice.command.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(basePackages = "ma.enset.inventoryservice.command.controllers")
public class ErrorHandling {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handle(Exception e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        String message = String.valueOf(cause.getMessage());
        // Axon Server prefixe les erreurs distantes ; on ne renvoie que le message metier
        int idx = message.indexOf("component: ");
        if (idx >= 0) message = message.substring(idx + "component: ".length());
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }
}
