package br.com.portal.sistemadj.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Captura qualquer RuntimeException lancada pelos Services (regras de negocio)
    // e devolve uma resposta JSON organizada, em vez do erro 500 padrao do Spring.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> tratarRegraDeNegocio(RuntimeException excecao) {
        Map<String, String> corpo = new HashMap<>();
        corpo.put("erro", excecao.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }
}