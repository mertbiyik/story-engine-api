package com.example.storyengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Seçenek DTO'su — Tek bir seçeneğin client'a gönderilecek formunu temsil eder.
 *
 * Eski sistemde seçenekler sadece Map<Long, String> (ID → Metin) olarak dönüyordu.
 * Artık her seçenek şu ek bilgileri de taşır:
 *   - locked: Oyuncunun gerekli koşulları sağlayıp sağlamadığı
 *   - lockReason: Neden kilitli olduğunu açıklayan mesaj
 *
 * Örnek JSON çıktısı:
 * {
 *   "id": 5,
 *   "text": "Büyü yap ve kapıyı aç",
 *   "locked": true,
 *   "lockReason": "SANITY en az 50 olmalı (Mevcut: 30)"
 * }
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChoiceDTO {

    private Long id;        // Seçenek ID'si
    private String text;    // Seçenek metni (ör: "Kapıyı aç")
    private boolean locked; // Koşullar sağlanmıyor mu? true ise seçilemez
    private String lockReason; // Kilitliyse sebebi (ör: "ANAHTAR gerekli")
}
