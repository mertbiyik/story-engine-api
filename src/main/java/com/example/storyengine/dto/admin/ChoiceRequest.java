package com.example.storyengine.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Seçenek (Choice) oluşturma/güncelleme isteği DTO'su.
 *
 * Bir seçenek iki sahneyi birbirine bağlar:
 *   currentNodeId → Kararın verildiği sahne
 *   nextNodeId    → Karar sonrası gidilecek sahne
 *
 * Kullanım:
 *   POST /api/admin/choices                → Yeni seçenek oluştur
 *   PUT  /api/admin/choices/{id}           → Mevcut seçeneği güncelle
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChoiceRequest {

    @NotBlank(message = "Seçenek metni boş olamaz")
    private String choiceText;

    @NotNull(message = "Mevcut sahne ID'si belirtilmelidir")
    private Long currentNodeId;

    @NotNull(message = "Sonraki sahne ID'si belirtilmelidir")
    private Long nextNodeId;
}
