package com.example.storyengine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Hata Yanıt DTO'su — Tüm API hatalarında döndürülen standart format.
 *
 * @JsonInclude(NON_NULL): null olan alanlar JSON çıktısına dahil edilmez.
 * Böylece validation hataları olmayan yanıtlarda "validationErrors" alanı görünmez.
 *
 * Örnek JSON çıktısı (basit hata):
 * {
 *   "timestamp": "2025-06-27T14:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Hikaye bulunamadı! ID: 99",
 *   "path": "/api/story/start/99"
 * }
 *
 * Örnek JSON çıktısı (validation hatası):
 * {
 *   "timestamp": "2025-06-27T14:30:00",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Giriş verileri doğrulanamadı",
 *   "path": "/api/auth/register",
 *   "validationErrors": [
 *     "Kullanıcı adı boş olamaz",
 *     "Geçerli bir e-posta adresi giriniz"
 *   ]
 * }
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private LocalDateTime timestamp;  // Hatanın oluştuğu zaman
    private int status;               // HTTP durum kodu (ör: 404, 400, 403)
    private String error;             // Durum açıklaması (ör: "Not Found")
    private String message;           // Detaylı hata mesajı
    private String path;              // Hatanın oluştuğu endpoint yolu
    private List<String> validationErrors; // @Valid hataları (opsiyonel)
}
