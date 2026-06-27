package com.example.storyengine.repository;

import com.example.storyengine.entity.PlayerInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PlayerInventory entity'si için veritabanı erişim katmanı.
 */
@Repository
public interface PlayerInventoryRepository extends JpaRepository<PlayerInventory, Long> {

    // Belirli bir oturumdaki tüm envanter kayıtlarını getir
    List<PlayerInventory> findBySessionId(Long sessionId);

    // Belirli bir oturumdaki belirli bir eşyayı getir (ör: session 5'in ANAHTAR'ı)
    Optional<PlayerInventory> findBySessionIdAndItemName(Long sessionId, String itemName);
}
