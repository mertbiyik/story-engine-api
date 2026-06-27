package com.example.storyengine.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Kimlik Doğrulama Filtresi.
 *
 * Her HTTP isteği bu filtreden geçer (OncePerRequestFilter).
 * İşlem akışı:
 *   1. "Authorization" header'ından JWT token'ı çıkar.
 *   2. Token'dan kullanıcı adını çöz.
 *   3. Kullanıcıyı veritabanından yükle.
 *   4. Token geçerliyse, Spring Security Context'e kimlik bilgisini kaydet.
 *   5. Böylece Controller katmanında @AuthenticationPrincipal ile kullanıcıya erişilebilir.
 *
 * Eğer token yoksa veya geçersizse, filtre hiçbir şey yapmadan isteği sonraki filtreye iletir.
 * (Spring Security'nin kendi kuralları devreye girerek 401/403 döner)
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Authorization header'ını al
        final String authHeader = request.getHeader("Authorization");

        // Header yoksa veya "Bearer " ile başlamıyorsa → token yok, devam et
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. "Bearer " ön ekini kaldırarak saf token'ı çıkar
        final String jwt = authHeader.substring(7);

        // 3. Token'dan kullanıcı adını çöz
        final String username = jwtUtil.extractUsername(jwt);

        // 4. Kullanıcı adı varsa VE henüz Security Context'te kimlik doğrulaması yapılmamışsa
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 5. Kullanıcıyı veritabanından yükle
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 6. Token geçerli mi kontrol et (kullanıcı adı eşleşiyor + süre dolmamış)
            if (jwtUtil.isTokenValid(jwt, userDetails)) {

                // 7. Spring Security'nin anlayacağı Authentication token'ı oluştur
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,      // Principal (kim?)
                                null,             // Credentials (şifre artık gerekli değil)
                                userDetails.getAuthorities()  // Yetkiler (ROLE_USER, ROLE_ADMIN)
                        );

                // 8. İstek detaylarını (IP, session ID vb.) ekle
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 9. Kimlik bilgisini Security Context'e kaydet
                // Artık bu istek boyunca kullanıcı "giriş yapmış" kabul edilir
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 10. Filtre zincirindeki sonraki filtreye isteği ilet
        filterChain.doFilter(request, response);
    }
}
