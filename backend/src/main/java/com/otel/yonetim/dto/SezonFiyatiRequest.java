package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SezonFiyatiRequest(

    @NotNull(message = "Oda tipi zorunludur")
    @Positive(message = "Geçerli bir oda tipi seçiniz")
    Integer tipId,

    @NotNull(message = "Başlangıç tarihi zorunludur")
    LocalDate baslangic,

    @NotNull(message = "Bitiş tarihi zorunludur")
    LocalDate bitis,

    @NotNull(message = "Gecelik fiyat zorunludur")
    @DecimalMin(value = "0.00",
            message = "Fiyat negatif olamaz")
    @Digits(integer = 8, fraction = 2)
    BigDecimal gecelikFiyat

) {}