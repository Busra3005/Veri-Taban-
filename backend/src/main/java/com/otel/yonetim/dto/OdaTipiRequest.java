package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record OdaTipiRequest(

    @NotBlank(message = "Oda tipi adı zorunludur")
    @Size(max = 30)
    String tipAdi,

    @NotNull(message = "Kapasite zorunludur")
    @Min(value = 1, message = "Kapasite en az 1 olmalıdır")
    Integer kapasite,

    String aciklama,

    @NotNull(message = "Temel fiyat zorunludur")
    @DecimalMin(value = "0.00",
            message = "Fiyat negatif olamaz")
    @Digits(integer = 8, fraction = 2)
    BigDecimal temelFiyat

) {}