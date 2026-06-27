package com.example.storyengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Oturum DTO'su — Oyuncunun aktif oturumlarını listelemek için kullanılır.
 *
 * "Devam Et" menüsünde gösterilecek bilgileri taşır:
 *   - Hangi hikaye oynanıyor?
 *   - Oyuncu şu an hangi sahnede?
 *   - Ne zaman başlamış, en son ne zaman oynamış?
 *
 * Örnek JSON çıktısı:
 * {
 *   "sessionId": 1,
 *   "storyId": 3,
 *   "storyTitle": "Kayıp Tapınak",
 *   "currentNodeId": 12,
 *   "active": true,
 *   "createdAt": "2025-06-27T10:30:00",
 *   "updatedAt": "2025-06-27T14:15:22"
 * }
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionDTO {

    private Long sessionId;        // Oturum ID'si
    private Long storyId;          // Hikaye ID'si
    private String storyTitle;     // Hikaye başlığı (ör: "Kayıp Tapınak")
    private Long currentNodeId;    // Oyuncunun şu anki sahne ID'si
    private boolean active;        // Oturum aktif mi?
    private LocalDateTime createdAt;  // Oturum başlangıç zamanı
    private LocalDateTime updatedAt;  // Son oynama zamanı
}
