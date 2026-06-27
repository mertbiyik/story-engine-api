package com.example.storyengine.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Hikaye oluşturma/güncelleme isteği DTO'su.
 *
 * Kullanım:
 *   POST /api/admin/stories      → Yeni hikaye oluştur
 *   PUT  /api/admin/stories/{id} → Mevcut hikayeyi güncelle
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StoryRequest {

    @NotBlank(message = "Hikaye başlığı boş olamaz")
    @Size(max = 255, message = "Başlık en fazla 255 karakter olabilir")
    private String title;

    @Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir")
    private String description;
}
