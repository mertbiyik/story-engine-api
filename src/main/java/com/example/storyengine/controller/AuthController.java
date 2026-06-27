package com.example.storyengine.controller;

import com.example.storyengine.dto.AuthResponse;
import com.example.storyengine.dto.LoginRequest;
import com.example.storyengine.dto.RegisterRequest;
import com.example.storyengine.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kimlik Doğrulama Controller'ı.
 *
 * Endpoint'ler:
 *   POST /api/auth/register → Yeni kullanıcı kaydı
 *   POST /api/auth/login    → Mevcut kullanıcı girişi
 *
 * Bu endpoint'ler SecurityConfig'de permitAll() olarak tanımlandığı için
 * JWT token gerektirmezler. Herkes erişebilir.
 *
 * @Valid anotasyonu DTO'daki validation anotasyonlarını (@NotBlank, @Email vb.) tetikler.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Yeni kullanıcı kaydı oluşturur.
     *
     * Başarılı kayıt → 201 CREATED + JWT token
     * Hatalı input → 400 BAD REQUEST (validation hataları)
     * Mükerrer kayıt → 400 BAD REQUEST (kullanıcı adı/e-posta mevcut)
     *
     * Örnek istek:
     * POST /api/auth/register
     * {
     *   "username": "maceraci_oyuncu",
     *   "email": "oyuncu@example.com",
     *   "password": "guclu_sifre_123"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Mevcut kullanıcı girişi yapar.
     *
     * Başarılı giriş → 200 OK + JWT token
     * Hatalı kimlik bilgileri → 401 UNAUTHORIZED
     *
     * Örnek istek:
     * POST /api/auth/login
     * {
     *   "username": "maceraci_oyuncu",
     *   "password": "guclu_sifre_123"
     * }
     *
     * Dönen token'ı sonraki isteklerde şu şekilde kullanın:
     * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
