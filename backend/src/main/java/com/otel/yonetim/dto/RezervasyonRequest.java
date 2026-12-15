package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RezervasyonRequest(

    @NotNull(message = "Oda seçimi zorunludur")
    @Positive(message = "Geçerli bir oda seçiniz")
    Integer odaId,

    @Positive(message = "Geçerli bir misafir seçiniz")
    Integer misafirId,

    @NotNull(message = "Giriş tarihi zorunludur")
    @FutureOrPresent(message = "Giriş tarihi geçmişte olamaz")
    LocalDate girisTarihi,

    @NotNull(message = "Çıkış tarihi zorunludur")
    @Future(message = "Çıkış tarihi gelecekte olmalıdır")
    LocalDate cikisTarihi,

    @NotNull(message = "Kişi sayısı zorunludur")
    @Min(value = 1, message = "En az bir kişi olmalıdır")
    Integer kisiSayisi

) {}
