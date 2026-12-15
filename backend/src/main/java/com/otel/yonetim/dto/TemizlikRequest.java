package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;

public record TemizlikRequest(

    @NotNull(message = "Oda ID zorunludur")
    @Positive(message = "Geçerli bir oda seçiniz")
    Integer odaId,

    @NotNull(message = "Personel ID zorunludur")
    @Positive(message = "Geçerli bir personel seçiniz")
    Integer personelId

) {}