package com.example.storyengine.controller;

import com.example.storyengine.dto.admin.*;
import com.example.storyengine.entity.*;
import com.example.storyengine.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin Yönetim Controller'ı.
 *
 * Tüm endpoint'ler /api/admin/** altında olduğu için SecurityConfig'deki
 * .requestMatchers("/api/admin/**").hasRole("ADMIN") kuralı ile korunur.
 * Ek güvenlik katmanı olarak @PreAuthorize anotasyonu da kullanılır.
 *
 * Endpoint grupları:
 *   /api/admin/stories/**        → Hikaye CRUD
 *   /api/admin/stories/{id}/nodes → Sahne CRUD (hikayeye bağlı)
 *   /api/admin/nodes/**          → Sahne güncelleme/silme
 *   /api/admin/choices/**        → Seçenek CRUD
 *   /api/admin/choices/{id}/requirements  → Gereksinim yönetimi
 *   /api/admin/choices/{id}/consequences  → Sonuç yönetimi
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // ==========================================================================
    // 1. HİKAYE (STORY) ENDPOINT'LERİ
    // ==========================================================================

    /**
     * Tüm hikayeleri listeler.
     * GET /api/admin/stories
     */
    @GetMapping("/stories")
    public ResponseEntity<List<Story>> getAllStories() {
        return ResponseEntity.ok(adminService.getAllStories());
    }

    /**
     * Belirli bir hikayeyi getirir.
     * GET /api/admin/stories/{id}
     */
    @GetMapping("/stories/{id}")
    public ResponseEntity<Story> getStoryById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getStoryById(id));
    }

    /**
     * Yeni hikaye oluşturur.
     * POST /api/admin/stories
     *
     * Örnek body:
     * { "title": "Kayıp Tapınak", "description": "Antik bir tapınakta geçen macera" }
     */
    @PostMapping("/stories")
    public ResponseEntity<Story> createStory(@Valid @RequestBody StoryRequest request) {
        Story story = adminService.createStory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(story);
    }

    /**
     * Mevcut hikayeyi günceller.
     * PUT /api/admin/stories/{id}
     */
    @PutMapping("/stories/{id}")
    public ResponseEntity<Story> updateStory(
            @PathVariable Long id,
            @Valid @RequestBody StoryRequest request) {
        return ResponseEntity.ok(adminService.updateStory(id, request));
    }

    /**
     * Hikayeyi siler.
     * DELETE /api/admin/stories/{id}
     */
    @DeleteMapping("/stories/{id}")
    public ResponseEntity<Map<String, String>> deleteStory(@PathVariable Long id) {
        adminService.deleteStory(id);
        return ResponseEntity.ok(Map.of("message", "Hikaye başarıyla silindi. ID: " + id));
    }

    // ==========================================================================
    // 2. SAHNE (NODE) ENDPOINT'LERİ
    // ==========================================================================

    /**
     * Belirli bir hikayeye ait tüm sahneleri listeler.
     * GET /api/admin/stories/{storyId}/nodes
     */
    @GetMapping("/stories/{storyId}/nodes")
    public ResponseEntity<List<Node>> getNodesByStoryId(@PathVariable Long storyId) {
        return ResponseEntity.ok(adminService.getNodesByStoryId(storyId));
    }

    /**
     * Belirli bir sahneyi getirir.
     * GET /api/admin/nodes/{id}
     */
    @GetMapping("/nodes/{id}")
    public ResponseEntity<Node> getNodeById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getNodeById(id));
    }

    /**
     * Hikayeye yeni sahne ekler.
     * POST /api/admin/stories/{storyId}/nodes
     *
     * Örnek body:
     * { "sceneText": "Karanlık bir oda. Duvardan su sızıyor...", "isEnding": false }
     */
    @PostMapping("/stories/{storyId}/nodes")
    public ResponseEntity<Node> createNode(
            @PathVariable Long storyId,
            @Valid @RequestBody NodeRequest request) {
        Node node = adminService.createNode(storyId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(node);
    }

    /**
     * Mevcut sahneyi günceller.
     * PUT /api/admin/nodes/{id}
     */
    @PutMapping("/nodes/{id}")
    public ResponseEntity<Node> updateNode(
            @PathVariable Long id,
            @Valid @RequestBody NodeRequest request) {
        return ResponseEntity.ok(adminService.updateNode(id, request));
    }

    /**
     * Sahneyi siler.
     * DELETE /api/admin/nodes/{id}
     */
    @DeleteMapping("/nodes/{id}")
    public ResponseEntity<Map<String, String>> deleteNode(@PathVariable Long id) {
        adminService.deleteNode(id);
        return ResponseEntity.ok(Map.of("message", "Sahne başarıyla silindi. ID: " + id));
    }

    // ==========================================================================
    // 3. SEÇENEK (CHOICE) ENDPOINT'LERİ
    // ==========================================================================

    /**
     * Belirli bir sahneye ait seçenekleri listeler.
     * GET /api/admin/nodes/{nodeId}/choices
     */
    @GetMapping("/nodes/{nodeId}/choices")
    public ResponseEntity<List<Choice>> getChoicesByNodeId(@PathVariable Long nodeId) {
        return ResponseEntity.ok(adminService.getChoicesByNodeId(nodeId));
    }

    /**
     * Yeni seçenek oluşturur — iki sahneyi birbirine bağlar.
     * POST /api/admin/choices
     *
     * Örnek body:
     * {
     *   "choiceText": "Kapıyı aç",
     *   "currentNodeId": 1,
     *   "nextNodeId": 2
     * }
     */
    @PostMapping("/choices")
    public ResponseEntity<Choice> createChoice(@Valid @RequestBody ChoiceRequest request) {
        Choice choice = adminService.createChoice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(choice);
    }

    /**
     * Mevcut seçeneği günceller.
     * PUT /api/admin/choices/{id}
     */
    @PutMapping("/choices/{id}")
    public ResponseEntity<Choice> updateChoice(
            @PathVariable Long id,
            @Valid @RequestBody ChoiceRequest request) {
        return ResponseEntity.ok(adminService.updateChoice(id, request));
    }

    /**
     * Seçeneği siler (ilişkili gereksinim ve sonuçlar da cascade ile silinir).
     * DELETE /api/admin/choices/{id}
     */
    @DeleteMapping("/choices/{id}")
    public ResponseEntity<Map<String, String>> deleteChoice(@PathVariable Long id) {
        adminService.deleteChoice(id);
        return ResponseEntity.ok(Map.of("message", "Seçenek başarıyla silindi. ID: " + id));
    }

    // ==========================================================================
    // 4. GEREKSİNİM (REQUIREMENT) ENDPOINT'LERİ
    // ==========================================================================

    /**
     * Seçeneğin gereksinimlerini listeler.
     * GET /api/admin/choices/{choiceId}/requirements
     */
    @GetMapping("/choices/{choiceId}/requirements")
    public ResponseEntity<List<ChoiceRequirement>> getRequirements(@PathVariable Long choiceId) {
        return ResponseEntity.ok(adminService.getRequirementsByChoiceId(choiceId));
    }

    /**
     * Seçeneğe yeni gereksinim ekler.
     * POST /api/admin/choices/{choiceId}/requirements
     *
     * Örnek body (stat koşulu):
     * { "requiredStat": "SANITY", "minimumValue": 50 }
     *
     * Örnek body (eşya koşulu):
     * { "requiredItem": "ANAHTAR" }
     *
     * Örnek body (her ikisi):
     * { "requiredStat": "SANITY", "minimumValue": 50, "requiredItem": "ANAHTAR" }
     */
    @PostMapping("/choices/{choiceId}/requirements")
    public ResponseEntity<ChoiceRequirement> addRequirement(
            @PathVariable Long choiceId,
            @RequestBody RequirementRequest request) {
        ChoiceRequirement req = adminService.addRequirement(choiceId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(req);
    }

    /**
     * Gereksinimi siler.
     * DELETE /api/admin/requirements/{id}
     */
    @DeleteMapping("/requirements/{id}")
    public ResponseEntity<Map<String, String>> deleteRequirement(@PathVariable Long id) {
        adminService.deleteRequirement(id);
        return ResponseEntity.ok(Map.of("message", "Gereksinim başarıyla silindi. ID: " + id));
    }

    // ==========================================================================
    // 5. SONUÇ (CONSEQUENCE) ENDPOINT'LERİ
    // ==========================================================================

    /**
     * Seçeneğin sonuçlarını listeler.
     * GET /api/admin/choices/{choiceId}/consequences
     */
    @GetMapping("/choices/{choiceId}/consequences")
    public ResponseEntity<List<ChoiceConsequence>> getConsequences(@PathVariable Long choiceId) {
        return ResponseEntity.ok(adminService.getConsequencesByChoiceId(choiceId));
    }

    /**
     * Seçeneğe yeni sonuç ekler.
     * POST /api/admin/choices/{choiceId}/consequences
     *
     * Örnek body (stat değişikliği):
     * { "statToModify": "HEALTH", "modifierValue": -20 }
     *
     * Örnek body (eşya kazanma):
     * { "itemToGive": "GİZLİ_BELGE", "itemQuantity": 1 }
     *
     * Örnek body (karma):
     * {
     *   "statToModify": "HEALTH", "modifierValue": -20,
     *   "itemToGive": "CANAVAR_DİŞİ", "itemQuantity": 1
     * }
     */
    @PostMapping("/choices/{choiceId}/consequences")
    public ResponseEntity<ChoiceConsequence> addConsequence(
            @PathVariable Long choiceId,
            @RequestBody ConsequenceRequest request) {
        ChoiceConsequence consequence = adminService.addConsequence(choiceId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(consequence);
    }

    /**
     * Sonucu siler.
     * DELETE /api/admin/consequences/{id}
     */
    @DeleteMapping("/consequences/{id}")
    public ResponseEntity<Map<String, String>> deleteConsequence(@PathVariable Long id) {
        adminService.deleteConsequence(id);
        return ResponseEntity.ok(Map.of("message", "Sonuç başarıyla silindi. ID: " + id));
    }
}
