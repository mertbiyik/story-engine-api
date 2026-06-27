package com.example.storyengine.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sahne (Node) oluşturma/güncelleme isteği DTO'su.
 *
 * Kullanım:
 *   POST /api/admin/stories/{storyId}/nodes → Hikayeye yeni sahne ekle
 *   PUT  /api/admin/nodes/{id}              → Mevcut sahneyi güncelle
 *
 * isEnding=true yapılan sahneler hikayenin bitiş noktalarıdır.
 * Oyuncu bu sahneye geldiğinde oturum otomatik kapanır.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NodeRequest {

    @NotBlank(message = "Sahne metni boş olamaz")
    private String sceneText;

    @NotNull(message = "Bitiş sahnesi olup olmadığı belirtilmelidir")
    private Boolean isEnding;
}
