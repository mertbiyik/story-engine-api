package com.example.storyengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Oyuncu Profil Yanıt DTO'su.
 *
 * Oyuncunun genel bilgilerini ve aktif oturumlarını döndürür.
 * /api/story/profile endpoint'inden döner.
 *
 * Örnek JSON çıktısı:
 * {
 *   "userId": 1,
 *   "username": "maceraci_oyuncu",
 *   "email": "oyuncu@example.com",
 *   "role": "USER",
 *   "activeSessions": [ ... ]
 * }
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerProfileResponse {

    private Long userId;
    private String username;
    private String email;
    private String role;

    // Oyuncunun aktif oturumları — "Devam Et" menüsü için
    private List<SessionDTO> activeSessions;
}
