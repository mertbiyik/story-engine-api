package com.example.storyengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Kimlik doğrulama yanıt DTO'su.
 * Başarılı login/register sonrası client'a döndürülür.
 *
 * İçerik:
 *   - token: JWT access token (Authorization header'da kullanılacak)
 *   - username: Giriş yapan kullanıcının adı
 *   - role: Kullanıcının rolü (USER/ADMIN)
 *   - message: İşlem sonucu bilgi mesajı
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String username;
    private String role;
    private String message;
}
