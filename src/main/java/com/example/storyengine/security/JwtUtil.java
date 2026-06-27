package com.example.storyengine.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT (JSON Web Token) yardımcı sınıfı.
 *
 * Sorumlulukları:
 *   1. Token üretmek (generateToken)
 *   2. Token'dan kullanıcı adını çıkarmak (extractUsername)
 *   3. Token'ın geçerli olup olmadığını doğrulamak (isTokenValid)
 *
 * Token yapısı: Header.Payload.Signature
 *   - Payload içinde: subject (username), iat (oluşturma zamanı), exp (son kullanma zamanı)
 */
@Component
public class JwtUtil {

    // Gizli anahtar — application.properties'den okunur
    // Bu anahtar token'ları imzalamak ve doğrulamak için kullanılır
    @Value("${jwt.secret}")
    private String secretKey;

    // Token geçerlilik süresi (milisaniye cinsinden) — varsayılan 24 saat
    @Value("${jwt.expiration}")
    private long expirationTime;

    // ========== PUBLIC API ==========

    /**
     * Verilen kullanıcı için JWT token üretir.
     * Token payload'ına kullanıcı adı (subject) eklenir.
     *
     * @param userDetails Giriş yapan kullanıcının bilgileri
     * @return İmzalanmış JWT token string'i
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();
        return buildToken(extraClaims, userDetails);
    }

    /**
     * Token'dan kullanıcı adını (subject) çıkarır.
     * Bu bilgi, gelen istekleri hangi kullanıcıya ait olduğunu belirlemek için kullanılır.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Token'ın geçerli olup olmadığını kontrol eder.
     * İki kriter:
     *   1. Token'daki kullanıcı adı, verilen UserDetails ile eşleşmeli.
     *   2. Token'ın süresi dolmamış olmalı.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // ========== PRIVATE YARDIMCI METODLAR ==========

    /**
     * Token oluşturma motorunun kalbi.
     * Claims (payload verileri) + subject + tarihleri ayarlayıp imzalar.
     */
    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)                                          // Ek payload verileri
                .subject(userDetails.getUsername())                            // Ana tanımlayıcı: kullanıcı adı
                .issuedAt(new Date(System.currentTimeMillis()))               // Token oluşturma zamanı
                .expiration(new Date(System.currentTimeMillis() + expirationTime)) // Son kullanma zamanı
                .signWith(getSigningKey())                                    // HMAC-SHA256 ile imzala
                .compact();                                                   // String'e dönüştür
    }

    /**
     * Token'dan belirli bir claim (bilgi parçası) çıkarır.
     * Genel amaçlı — herhangi bir claim fonksiyonu ile kullanılabilir.
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Token'daki tüm claim'leri çözer ve döner.
     * İmza doğrulaması burada yapılır — hatalı/sahte token'lar burada yakalanır.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())  // İmza doğrulama anahtarı
                .build()
                .parseSignedClaims(token)     // Token'ı çöz
                .getPayload();                // Payload (claims) kısmını al
    }

    /**
     * Token'ın süresinin dolup dolmadığını kontrol eder.
     */
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    /**
     * application.properties'deki Base64 kodlanmış secret key'den
     * HMAC-SHA signing key'i oluşturur.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
