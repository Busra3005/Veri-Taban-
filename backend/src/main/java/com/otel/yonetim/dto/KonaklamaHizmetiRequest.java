package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;

public record KonaklamaHizmetiRequest(

    @NotNull(message = "Hizmet ID zorunludur")
    @Positive(message = "Geçerli bir hizmet seçiniz")
    Integer hizmetId,

    @NotNull(message = "Adet zorunludur")
    @Min(value = 1, message = "Adet en az 1 olmalıdır")
    Integer adet

) {}