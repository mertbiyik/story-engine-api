package com.example.storyengine.service;

import com.example.storyengine.dto.AuthResponse;
import com.example.storyengine.dto.LoginRequest;
import com.example.storyengine.dto.RegisterRequest;
import com.example.storyengine.entity.Role;
import com.example.storyengine.entity.User;
import com.example.storyengine.exception.DuplicateResourceException;
import com.example.storyengine.exception.ResourceNotFoundException;
import com.example.storyengine.repository.UserRepository;
import com.example.storyengine.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kimlik Doğrulama Servisi.
 *
 * İki ana operasyon:
 *   1. register → Yeni kullanıcı kaydı oluşturur, JWT token döner.
 *   2. login    → Mevcut kullanıcıyı doğrular, JWT token döner.
 *
 * İş Kuralları:
 *   - Kullanıcı adı ve e-posta benzersiz olmalıdır.
 *   - Şifre BCrypt ile hashlenip saklanır.
 *   - Varsayılan rol: USER (ADMIN ancak DB'den elle atanabilir).
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    /**
     * Yeni kullanıcı kaydı oluşturur.
     *
     * Akış:
     *   1. Kullanıcı adı ve e-posta mükerrer kontrolü yapılır.
     *   2. Şifre BCrypt ile hashlenir.
     *   3. User entity'si oluşturulup veritabanına kaydedilir.
     *   4. JWT token üretilip AuthResponse olarak dönülür.
     *
     * @param request Register DTO (username, email, password)
     * @return AuthResponse (token, username, role, message)
     * @throws RuntimeException Kullanıcı adı veya e-posta zaten mevcutsa
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Mükerrer kullanıcı adı kontrolü
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Bu kullanıcı adı zaten kullanılıyor: " + request.getUsername());
        }

        // Mükerrer e-posta kontrolü
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Bu e-posta adresi zaten kullanılıyor: " + request.getEmail());
        }

        // User entity'sini oluştur — şifreyi BCrypt ile hashle
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER) // Varsayılan rol: normal oyuncu
                .build();

        // Veritabanına kaydet
        userRepository.save(user);

        // JWT token üret
        String token = jwtUtil.generateToken(user);

        // Yanıtı oluştur ve dön
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .message("Kayıt başarılı! Hoş geldiniz, " + user.getUsername())
                .build();
    }

    /**
     * Mevcut kullanıcı girişini doğrular.
     *
     * Akış:
     *   1. AuthenticationManager ile kullanıcı adı + şifre doğrulanır.
     *      (Başarısız olursa Spring Security otomatik exception fırlatır)
     *   2. Kullanıcı veritabanından yüklenir.
     *   3. JWT token üretilip döndürülür.
     *
     * @param request Login DTO (username, password)
     * @return AuthResponse (token, username, role, message)
     */
    public AuthResponse login(LoginRequest request) {
        // Spring Security'nin AuthenticationManager'ı ile kimlik doğrulama
        // Şifre yanlışsa BadCredentialsException fırlatılır
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // Doğrulama başarılı — kullanıcıyı veritabanından çek
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + request.getUsername()));

        // JWT token üret
        String token = jwtUtil.generateToken(user);

        // Yanıtı oluştur ve dön
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .message("Giriş başarılı! Tekrar hoş geldiniz, " + user.getUsername())
                .build();
    }
}
