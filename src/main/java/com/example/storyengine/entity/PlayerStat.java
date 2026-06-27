package com.example.storyengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Oyuncu İstatistik (PlayerStat) entity'si.
 *
 * Her oyuncu oturumunun (PlayerSession) birden fazla stat'ı olabilir.
 * Örnek stat'lar: HEALTH=100, SANITY=80, GOLD=50
 *
 * İlişki: ManyToOne → PlayerSession
 *   - Bir oturumun birden fazla stat'ı olabilir (HEALTH, SANITY, GOLD...).
 *   - Her stat kaydı tek bir oturuma aittir.
 *
 * Tasarım kararı: Stat'lar sabit bir enum yerine String olarak tutulur.
 * Böylece yeni stat tipleri eklemek için kod değişikliği gerekmez.
 * Hikaye tasarımcısı istediği stat ismini kullanabilir (ör: "KORKU", "ŞEREF").
 */
@Entity
@Table(name = "player_stats",
        // Aynı oturumda aynı stat adı iki kez olmasın
        uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "stat_name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bu stat hangi oturuma ait?
    // Lazy Fetch: Stat sorgulandığında session objesi gereksiz yere yüklenmez
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private PlayerSession session;

    // Stat adı — serbest metin (ör: "HEALTH", "SANITY", "GOLD", "KORKU")
    @Column(name = "stat_name", nullable = false)
    private String statName;

    // Stat'ın anlık değeri (ör: 100, 80, 50)
    @Column(name = "stat_value", nullable = false)
    @Builder.Default
    private Integer statValue = 0;
}
