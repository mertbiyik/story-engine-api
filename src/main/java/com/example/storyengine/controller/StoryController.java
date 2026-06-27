package com.example.storyengine.controller;

import com.example.storyengine.dto.PlayerProfileResponse;
import com.example.storyengine.dto.SceneResponse;
import com.example.storyengine.dto.SessionDTO;
import com.example.storyengine.entity.User;
import com.example.storyengine.service.StoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Hikaye API Controller'ı — FAZ 3 ile tamamen güncellendi.
 *
 * Artık tüm endpoint'ler kimlik doğrulama gerektirir.
 * @AuthenticationPrincipal ile JWT'den çözülmüş User objesi otomatik enjekte edilir.
 *
 * Endpoint'ler:
 *   POST /api/story/start/{storyId}              → Hikayeyi başlat / devam et
 *   POST /api/story/choose/{choiceId}?sessionId=X → Seçim yap
 *   GET  /api/story/profile                      → Oyuncu profili + aktif oturumlar
 *   GET  /api/story/sessions                     → Aktif oturumları listele
 *   GET  /api/story/session/{sessionId}/status    → Oturum anlık durum bilgisi
 *
 * Örnek kullanım (Postman):
 *   Header: Authorization: Bearer eyJhbGciOiJIUzI1NiI...
 */
@RestController
@RequestMapping("/api/story")
@RequiredArgsConstructor
public class StoryController {

    private final StoryService storyService;

    /**
     * Hikayeyi başlatır veya oyuncunun aktif oturumuna devam eder.
     *
     * - Eğer oyuncunun bu hikayede aktif bir oturumu varsa → kaldığı sahneyi döndürür.
     * - Yoksa → yeni oturum oluşturur, başlangıç statlarını atar, ilk sahneyi döndürür.
     *
     * @param storyId Başlatılacak hikayenin ID'si
     * @param user    JWT'den çözülmüş kullanıcı (Spring Security otomatik enjekte eder)
     *
     * Örnek istek:
     *   POST http://localhost:8081/api/story/start/1
     *   Header: Authorization: Bearer {token}
     */
    @PostMapping("/start/{storyId}")
    public ResponseEntity<SceneResponse> startStory(
            @PathVariable Long storyId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(storyService.startStory(storyId, user));
    }

    /**
     * Oyuncunun seçimini işler ve sonraki sahneyi döndürür.
     *
     * - Seçenek gereksinimleri kontrol edilir (stat/eşya koşulları).
     * - Sonuçlar uygulanır (stat değişikliği, eşya kazanma/kaybetme).
     * - Oturum güncellenir ve yeni sahne döndürülür.
     *
     * @param choiceId  Seçilen seçeneğin ID'si (path variable)
     * @param sessionId Oyuncunun aktif oturum ID'si (query parameter)
     * @param user      JWT'den çözülmüş kullanıcı
     *
     * Örnek istek:
     *   POST http://localhost:8081/api/story/choose/5?sessionId=1
     *   Header: Authorization: Bearer {token}
     */
    @PostMapping("/choose/{choiceId}")
    public ResponseEntity<SceneResponse> makeChoice(
            @PathVariable Long choiceId,
            @RequestParam Long sessionId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(storyService.makeChoice(choiceId, sessionId, user));
    }

    // ==========================================================================
    // FAZ 4: PROFİL VE OTURUM YÖNETİM ENDPOINT'LERİ
    // ==========================================================================

    /**
     * Oyuncunun profil bilgilerini ve aktif oturumlarını döndürür.
     *
     * Örnek istek:
     *   GET http://localhost:8081/api/story/profile
     *   Header: Authorization: Bearer {token}
     */
    @GetMapping("/profile")
    public ResponseEntity<PlayerProfileResponse> getProfile(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(storyService.getPlayerProfile(user));
    }

    /**
     * Oyuncunun aktif oturumlarını listeler.
     * "Devam Et" menüsü için kullanılır.
     *
     * Örnek istek:
     *   GET http://localhost:8081/api/story/sessions
     *   Header: Authorization: Bearer {token}
     */
    @GetMapping("/sessions")
    public ResponseEntity<List<SessionDTO>> getActiveSessions(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(storyService.getActiveSessions(user));
    }

    /**
     * Belirli bir oturumun anlık durum bilgisini döndürür.
     * Oyuncunun mevcut sahne metni, statları, envanteri ve seçenekleri görünür.
     *
     * Örnek istek:
     *   GET http://localhost:8081/api/story/session/1/status
     *   Header: Authorization: Bearer {token}
     */
    @GetMapping("/session/{sessionId}/status")
    public ResponseEntity<SceneResponse> getSessionStatus(
            @PathVariable Long sessionId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(storyService.getSessionStatus(sessionId, user));
    }
}