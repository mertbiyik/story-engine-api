package com.example.storyengine.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Seçenek Sonucu (ChoiceConsequence) entity'si.
 *
 * Oyuncu bir seçenek seçtiğinde uygulanacak etkileri tanımlar.
 * Bir seçeneğin birden fazla sonucu olabilir.
 *
 * Desteklenen sonuç tipleri:
 *   1. Stat Değişikliği → "HEALTH -20" (statToModify + modifierValue)
 *      - Pozitif değer: stat artar (ör: iyileşme)
 *      - Negatif değer: stat azalır (ör: hasar)
 *   2. Eşya Kazanma     → "GİZLİ_BELGE +1" (itemToGive + itemQuantity)
 *   3. Eşya Kaybetme    → "ANAHTAR -1" (itemToRemove + removeQuantity)
 *   4. Birden fazla sonuç aynı anda uygulanabilir
 *
 * Kullanım senaryosu:
 *   Seçenek: "Canavarla savaş"
 *   Sonuç 1: statToModify="HEALTH", modifierValue=-20 → Canından 20 düşer
 *   Sonuç 2: itemToGive="CANAVAR_DİŞİ", itemQuantity=1  → Eşya kazanır
 *
 * İlişki: ManyToOne → Choice
 */
@Entity
@Table(name = "choice_consequences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChoiceConsequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bu sonuç hangi seçeneğe ait?
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choice_id", nullable = false)
    @JsonIgnore // Choice→Consequences→Choice sonsuz döngüsünü engeller
    private Choice choice;

    // ========== Stat Değişikliği ==========

    // Değiştirilecek stat adı (ör: "HEALTH", "SANITY") — null olabilir
    @Column(name = "stat_to_modify")
    private String statToModify;

    // Stat değişim miktarı (ör: -20 hasar, +10 iyileşme)
    @Column(name = "modifier_value")
    private Integer modifierValue;

    // ========== Eşya Kazanma ==========

    // Verilecek eşya adı (ör: "GİZLİ_BELGE") — null olabilir
    @Column(name = "item_to_give")
    private String itemToGive;

    // Verilecek eşya miktarı — varsayılan 1
    @Column(name = "item_quantity")
    @Builder.Default
    private Integer itemQuantity = 1;

    // ========== Eşya Kaybetme ==========

    // Alınacak (kaybedilecek) eşya adı (ör: "ANAHTAR") — null olabilir
    @Column(name = "item_to_remove")
    private String itemToRemove;

    // Alınacak eşya miktarı — varsayılan 1
    @Column(name = "remove_quantity")
    @Builder.Default
    private Integer removeQuantity = 1;
}
