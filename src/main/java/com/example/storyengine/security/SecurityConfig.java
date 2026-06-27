package com.example.storyengine.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security merkezi konfigürasyon sınıfı.
 *
 * Tasarım kararları:
 *   - CSRF kapalı: REST API olduğu için (stateless, cookie kullanmıyoruz).
 *   - Session STATELESS: Her istek kendi JWT token'ını taşımalı.
 *   - /api/auth/** yolları herkese açık (register/login).
 *   - Diğer tüm endpoint'ler kimlik doğrulama gerektirir.
 *   - JWT Filter, UsernamePasswordAuthenticationFilter'dan ÖNCE çalışır.
 *
 * @EnableMethodSecurity: Controller metodlarında @PreAuthorize("hasRole('ADMIN')") kullanmamızı sağlar.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    /**
     * Ana güvenlik filtre zincirini tanımlar.
     * HTTP isteklerinin hangi kurallara göre kabul/reddedileceğini belirler.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF korumasını kapat — REST API'larda cookie tabanlı saldırı riski yok
                .csrf(AbstractHttpConfigurer::disable)

                // URL bazlı yetkilendirme kuralları
                .authorizeHttpRequests(auth -> auth
                        // Auth endpoint'leri herkese açık (login/register)
                        .requestMatchers("/api/auth/**").permitAll()
                        // Swagger/OpenAPI endpoint'leri herkese açık
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Admin endpoint'leri sadece ADMIN rolüne sahip kullanıcılara açık
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // Diğer tüm istekler kimlik doğrulama gerektirir
                        .anyRequest().authenticated()
                )

                // Oturum yönetimini STATELESS yap — Server-side session tutma, JWT yeterli
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Kimlik doğrulama sağlayıcısını kaydet
                .authenticationProvider(authenticationProvider())

                // JWT filtresini Spring Security'nin kendi filtrelerinden ÖNCE ekle
                // Böylece her istekte önce JWT kontrol edilir
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Şifre kodlayıcısı — BCrypt algoritması kullanır.
     * Register sırasında şifre hashlenirken ve login sırasında
     * girilen şifre ile DB'deki hash karşılaştırılırken kullanılır.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * DAO tabanlı kimlik doğrulama sağlayıcısı.
     * UserDetailsService ile kullanıcıyı yükler,
     * PasswordEncoder ile şifreyi doğrular.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * AuthenticationManager — login endpoint'inde kullanılacak.
     * Spring'in kendi AuthenticationConfiguration'ından çekilir.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
