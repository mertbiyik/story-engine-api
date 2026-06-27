package com.example.storyengine.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Seçenek Sonucu (ChoiceConsequence) oluşturma isteği DTO'su.
 *
 * Desteklenen sonuç tipleri (en az biri belirtilmeli):
 *   1. Stat değişikliği → statToModify + modifierValue (ör: "HEALTH" -20)
 *   2. Eşya kazanma     → itemToGive + itemQuantity (ör: "GİZLİ_BELGE" x1)
 *   3. Eşya kaybetme    → itemToRemove + removeQuantity (ör: "ANAHTAR" x1)
 *
 * Kullanım:
 *   POST /api/admin/choices/{choiceId}/consequences
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsequenceRequest {

    // Değiştirilecek stat adı (ör: "HEALTH") — isteğe bağlı
    private String statToModify;

    // Stat değişim miktarı (ör: -20 hasar, +10 iyileşme)
    private Integer modifierValue;

    // Verilecek eşya adı (ör: "GİZLİ_BELGE") — isteğe bağlı
    private String itemToGive;

    // Verilecek eşya miktarı — varsayılan 1
    private Integer itemQuantity;

    // Alınacak eşya adı (ör: "ANAHTAR") — isteğe bağlı
    private String itemToRemove;

    // Alınacak eşya miktarı — varsayılan 1
    private Integer removeQuantity;
}
