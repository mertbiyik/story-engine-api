package com.example.storyengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Kullanıcı (User) entity'si.
 * Spring Security'nin UserDetails arayüzünü implemente eder,
 * böylece Security mekanizması doğrudan bu sınıfı kullanarak
 * kimlik doğrulama ve yetkilendirme yapabilir.
 *
 * Veritabanı tablosu: "users"
 * username ve email alanları benzersiz (unique) olmalıdır.
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kullanıcı adı — giriş yaparken kullanılacak
    @Column(nullable = false, unique = true)
    private String username;

    // E-posta adresi — benzersiz olmalı
    @Column(nullable = false, unique = true)
    private String email;

    // Şifre — BCrypt ile hashlenmiş olarak saklanacak
    @Column(nullable = false)
    private String password;

    // Kullanıcının rolü: USER veya ADMIN
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Role role = Role.USER;

    // ========== UserDetails Arayüz Metodları ==========

    /**
     * Spring Security'ye bu kullanıcının yetkilerini (authorities) bildirir.
     * "ROLE_" ön eki Spring Security konvansiyonudur.
     * Örn: Role.ADMIN → "ROLE_ADMIN" yetkisi olarak döner.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * Hesap süresi dolmuş mu? (false döndürülürse giriş engellenir)
     * Şimdilik aktif tutuyoruz → true.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Hesap kilitli mi? (false döndürülürse giriş engellenir)
     * Şimdilik kilitsiz tutuyoruz → true.
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Kimlik bilgileri (credentials) süresi dolmuş mu?
     * Şimdilik aktif tutuyoruz → true.
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Hesap aktif mi? (false döndürülürse giriş engellenir)
     * Şimdilik aktif tutuyoruz → true.
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
