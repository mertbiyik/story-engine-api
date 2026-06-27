package com.example.storyengine.repository;

import com.example.storyengine.entity.PlayerStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PlayerStat entity'si için veritabanı erişim katmanı.
 */
@Repository
public interface PlayerStatRepository extends JpaRepository<PlayerStat, Long> {

    // Belirli bir oturumdaki tüm statları getir
    List<PlayerStat> findBySessionId(Long sessionId);

    // Belirli bir oturumdaki belirli bir stat'ı getir (ör: session 5'in HEALTH'i)
    Optional<PlayerStat> findBySessionIdAndStatName(Long sessionId, String statName);
}
