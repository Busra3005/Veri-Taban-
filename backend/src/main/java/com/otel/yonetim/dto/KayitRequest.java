package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record KayitRequest(

    @NotBlank(message = "Ad zorunludur")
    @Size(max = 50)
    String ad,

    @NotBlank(message = "Soyad zorunludur")
    @Size(max = 50)
    String soyad,

    @NotBlank(message = "Kimlik numarası zorunludur")
    @Size(max = 20)
    String kimlikNo,

    @Size(max = 20)
    String telefon,

    @NotBlank(message = "E-posta zorunludur")
    @Email(message = "Geçerli bir e-posta giriniz")
    @Size(max = 100)
    String eposta,

    @NotBlank(message = "Şifre zorunludur")
    @Size(min = 8, message = "Şifre en az 8 karakter olmalıdır")
    String sifre,

    @Past(message = "Doğum tarihi geçmişte olmalıdır")
    LocalDate dogumTarihi

) {}