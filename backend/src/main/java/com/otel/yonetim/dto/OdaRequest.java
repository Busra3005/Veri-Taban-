package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;

public record OdaRequest(

    @NotBlank(message = "Oda numarası zorunludur")
    @Size(max = 10)
    String odaNo,

    @NotNull(message = "Kat bilgisi zorunludur")
    Integer kat,

    @NotNull(message = "Oda tipi zorunludur")
    @Positive(message = "Geçerli bir oda tipi seçiniz")
    Integer tipId

) {}