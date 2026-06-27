package com.example.storyengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Oyuncu Envanter (PlayerInventory) entity'si.
 *
 * Oyuncunun çantasındaki eşyaları takip eder.
 * Örnek: ANAHTAR x1, İKSİR x3, GİZLİ_BELGE x1
 *
 * İlişki: ManyToOne → PlayerSession
 *   - Bir oturumun birden fazla envanter kaydı olabilir.
 *   - Her envanter kaydı tek bir oturuma aittir.
 *
 * Tasarım kararı: Aynı eşyadan birden fazla varsa quantity artar,
 * ayrı kayıt oluşturulmaz. UniqueConstraint bunu garanti eder.
 */
@Entity
@Table(name = "player_inventory",
        // Aynı oturumda aynı eşya adı iki kez olmasın — quantity ile takip edilir
        uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "item_name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bu envanter kaydı hangi oturuma ait?
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private PlayerSession session;

    // Eşya adı — serbest metin (ör: "ANAHTAR", "GİZLİ_BELGE", "İKSİR")
    @Column(name = "item_name", nullable = false)
    private String itemName;

    // Eşya miktarı — varsayılan 1
    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;
}
