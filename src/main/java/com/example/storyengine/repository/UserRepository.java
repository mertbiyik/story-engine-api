package com.example.storyengine.repository;

import com.example.storyengine.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User entity'si için veritabanı erişim katmanı.
 * Spring Data JPA, metod isimlerinden otomatik SQL sorgusu üretir.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Kullanıcı adıyla arama — Login işleminde kullanılacak
    Optional<User> findByUsername(String username);

    // E-posta ile arama — Kayıt sırasında mükerrer kontrolü için
    Optional<User> findByEmail(String email);

    // Kullanıcı adı zaten var mı? — Register validasyonu
    boolean existsByUsername(String username);

    // E-posta zaten var mı? — Register validasyonu
    boolean existsByEmail(String email);
}
