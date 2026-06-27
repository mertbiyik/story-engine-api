package com.example.storyengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Oyuncu Oturumu (PlayerSession) entity'si.
 * Bir kullanıcının belirli bir hikayadeki ilerlemesini takip eder.
 *
 * İlişkiler:
 *   - Her oturum BİR kullanıcıya aittir (ManyToOne → User).
 *   - Her oturum BİR hikayeye bağlıdır (ManyToOne → Story).
 *   - Her oturum, oyuncunun şu an bulunduğu sahneyi tutar (ManyToOne → Node).
 *
 * Böylece oyuncu uygulamadan çıksa bile kaldığı yerden devam edebilir.
 */
@Entity
@Table(name = "player_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bu oturum hangi kullanıcıya ait?
    // Lazy Fetch: Oturum sorgulandığında User bilgisi gereksiz yere yüklenmez.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Hangi hikaye oynanıyor?
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    // Oyuncunun şu an bulunduğu sahne (Node)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_node_id", nullable = false)
    private Node currentNode;

    // Oturum aktif mi? (Oyun bittiğinde false yapılabilir)
    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    // Oturum oluşturulma zamanı — Hibernate otomatik doldurur
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Son güncelleme zamanı — Her kayıt güncellemesinde otomatik güncellenir
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ========== FAZ 2: Oyuncu Statları ==========
    // Bu oturumdaki tüm stat kayıtları (HEALTH, SANITY, GOLD...)
    // CascadeType.ALL: Oturum silindiğinde stat'lar da silinir
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PlayerStat> stats = new ArrayList<>();

    // ========== FAZ 2: Oyuncu Envanteri ==========
    // Bu oturumdaki tüm envanter kayıtları (ANAHTAR x1, İKSİR x3...)
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PlayerInventory> inventory = new ArrayList<>();
}
