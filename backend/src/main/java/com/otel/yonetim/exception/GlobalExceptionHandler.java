package com.otel.yonetim.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<Map<String, Object>> hataOlustur(
            int status, String mesaj) {

        Map<String, Object> cevap = new LinkedHashMap<>();

        cevap.put("zaman", LocalDateTime.now());
        cevap.put("status", status);
        cevap.put("hata", mesaj);

        return ResponseEntity.status(status).body(cevap);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> durumHatasi(
            ResponseStatusException ex) {

        String mesaj = ex.getReason() != null
                ? ex.getReason()
                : "İşlem gerçekleştirilemedi.";

        return hataOlustur(
                ex.getStatusCode().value(),
                mesaj
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> dogrulamaHatasi(
            MethodArgumentNotValidException ex) {

        String mesaj = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(hata -> hata.getDefaultMessage())
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse("Geçersiz veri gönderildi.");

        return hataOlustur(
                HttpStatus.BAD_REQUEST.value(),
                mesaj
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> gecersizBilgi(
            IllegalArgumentException ex) {

        return hataOlustur(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> yetkiHatasi(
            AccessDeniedException ex) {

        return hataOlustur(
                HttpStatus.FORBIDDEN.value(),
                "Bu işlem için yetkiniz bulunmamaktadır."
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> veritabaniHatasi(
            DataIntegrityViolationException ex) {

        return hataOlustur(
                HttpStatus.CONFLICT.value(),
                "İşlem veritabanı kurallarıyla çakışıyor."
        );
    }
}