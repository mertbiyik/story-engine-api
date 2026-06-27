package com.example.storyengine.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Seçenek Gereksinimi (ChoiceRequirement) oluşturma isteği DTO'su.
 *
 * En az bir koşul türü belirtilmelidir:
 *   1. Stat koşulu  → requiredStat + minimumValue (ör: "SANITY" >= 50)
 *   2. Eşya koşulu  → requiredItem (ör: "ANAHTAR" gerekli)
 *   3. Her ikisi birden
 *
 * Kullanım:
 *   POST /api/admin/choices/{choiceId}/requirements
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequirementRequest {

    // Gereken stat adı (ör: "SANITY") — isteğe bağlı
    private String requiredStat;

    // Gereken minimum stat değeri (ör: 50) — requiredStat dolu ise zorunlu
    private Integer minimumValue;

    // Gereken eşya adı (ör: "ANAHTAR") — isteğe bağlı
    private String requiredItem;
}
