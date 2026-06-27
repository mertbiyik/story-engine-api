package com.example.storyengine.repository;

import com.example.storyengine.entity.PlayerSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PlayerSession entity'si için veritabanı erişim katmanı.
 * Oyuncunun aktif oturumlarını ve belirli bir hikayedeki ilerlemesini sorgulamak için kullanılır.
 */
@Repository
public interface PlayerSessionRepository extends JpaRepository<PlayerSession, Long> {

    // Belirli bir kullanıcının belirli bir hikaydeki aktif oturumunu bul
    // Kullanım: Oyuncu aynı hikayeye tekrar girdiğinde kaldığı yerden devam etsin
    Optional<PlayerSession> findByUserIdAndStoryIdAndActiveTrue(Long userId, Long storyId);

    // Bir kullanıcının tüm aktif oturumlarını listele
    // Kullanım: "Devam Et" menüsü için mevcut oyunları göster
    List<PlayerSession> findByUserIdAndActiveTrue(Long userId);

    // Belirli bir kullanıcının belirli bir hikayedeki tüm oturumlarını listele (aktif/pasif fark etmez)
    List<PlayerSession> findByUserIdAndStoryId(Long userId, Long storyId);
}
