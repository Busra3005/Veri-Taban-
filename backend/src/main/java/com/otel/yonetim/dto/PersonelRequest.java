package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record PersonelRequest(

    @NotBlank(message = "Ad zorunludur")
    @Size(max = 50)
    String ad,

    @NotBlank(message = "Soyad zorunludur")
    @Size(max = 50)
    String soyad,

    @NotBlank(message = "Görev zorunludur")
    @Pattern(
        regexp = "resepsiyon|kat_gorevlisi|yonetici",
        message = "Geçersiz personel görevi"
    )
    String gorev,

    @NotNull(message = "İşe giriş tarihi zorunludur")
    LocalDate iseGirisTarihi

) {}
