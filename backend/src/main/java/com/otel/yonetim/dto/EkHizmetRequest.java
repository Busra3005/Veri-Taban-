package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record EkHizmetRequest(

    @NotBlank(message = "Hizmet adı zorunludur")
    @Size(max = 50)
    String hizmetAdi,

    @NotNull(message = "Birim fiyat zorunludur")
    @DecimalMin(value = "0.00",
            message = "Fiyat negatif olamaz")
    @Digits(integer = 8, fraction = 2)
    BigDecimal birimFiyat

) {}