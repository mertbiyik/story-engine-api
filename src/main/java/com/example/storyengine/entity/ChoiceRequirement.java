package com.example.storyengine.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Seçenek Gereksinimi (ChoiceRequirement) entity'si.
 *
 * Bir seçeneğin (Choice) görünür/erişilebilir olması için
 * oyuncunun karşılaması gereken koşulları tanımlar.
 *
 * Desteklenen koşul tipleri:
 *   1. Stat Koşulu  → "SANITY >= 50 olmalı"   (requiredStat + minimumValue)
 *   2. Eşya Koşulu  → "ANAHTAR'a sahip olmalı" (requiredItem)
 *   3. Her ikisi birden → "SANITY >= 50 VE ANAHTAR'a sahip olmalı"
 *
 * İlişki: ManyToOne → Choice
 *   - Bir seçeneğin birden fazla gereksinimi olabilir.
 *   - Her gereksinim tek bir seçeneğe aittir.
 *
 * Kullanım senaryosu:
 *   Sahne: "Karanlık bir kapı önündesiniz."
 *   Seçenek: "Kapıyı aç" → Gereksinim: requiredItem="ANAHTAR"
 *   Seçenek: "Büyü yap"  → Gereksinim: requiredStat="SANITY", minimumValue=50
 *
 * Eğer oyuncu koşulu karşılamıyorsa, API bu seçeneği ya döndürmez
 * ya da locked=true bayrağıyla döndürür.
 */
@Entity
@Table(name = "choice_requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChoiceRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bu gereksinim hangi seçeneğe ait?
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choice_id", nullable = false)
    @JsonIgnore // Choice→Requirements→Choice sonsuz döngüsünü engeller
    private Choice choice;

    // Gereken stat adı (ör: "SANITY", "HEALTH") — null olabilir (sadece eşya gereksinimi varsa)
    @Column(name = "required_stat")
    private String requiredStat;

    // Gereken minimum stat değeri (ör: 50)
    // requiredStat null değilse bu alan da dolu olmalı
    @Column(name = "minimum_value")
    private Integer minimumValue;

    // Gereken eşya adı (ör: "ANAHTAR") — null olabilir (sadece stat gereksinimi varsa)
    @Column(name = "required_item")
    private String requiredItem;
}
