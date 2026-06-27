package com.example.storyengine.service;

import com.example.storyengine.dto.ChoiceDTO;
import com.example.storyengine.dto.PlayerProfileResponse;
import com.example.storyengine.dto.SceneResponse;
import com.example.storyengine.dto.SessionDTO;
import com.example.storyengine.entity.*;
import com.example.storyengine.exception.*;
import com.example.storyengine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Hikaye ve RPG İş Mantığı Servisi.
 *
 * FAZ 3 ile tamamen yeniden kurgulandı:
 *   - Session-aware: Her işlem bir PlayerSession üzerinden yapılır.
 *   - Stat kontrolü: Seçenekler oyuncunun statlarına göre filtrelenir.
 *   - Sonuç uygulama: Seçim yapıldığında stat/envanter değişiklikleri uygulanır.
 *
 * Ana metodlar:
 *   1. startStory    → Yeni oturum başlatır veya mevcut oturuma devam eder.
 *   2. makeChoice    → Seçim yapar, sonuçları uygular, sonraki sahneyi döner.
 *   3. prepareScene  → Sahne + stat + envanter + filtrelenmiş seçenekler paketini hazırlar.
 *   4. getActiveSession → Oyuncunun aktif oturumlarını listeler.
 */
@Service
@RequiredArgsConstructor
public class StoryService {

    // ========== Repository Bağımlılıkları ==========
    private final NodeRepository nodeRepository;
    private final ChoiceRepository choiceRepository;
    private final PlayerSessionRepository sessionRepository;
    private final PlayerStatRepository statRepository;
    private final PlayerInventoryRepository inventoryRepository;
    private final StoryRepository storyRepository;

    // ========== VARSAYILAN BAŞLANGIÇ STATLARI ==========
    // Yeni bir oyun başladığında oyuncuya verilen varsayılan statlar
    private static final Map<String, Integer> DEFAULT_STATS = Map.of(
            "HEALTH", 100,  // Can puanı
            "SANITY", 100,  // Akıl sağlığı
            "GOLD", 0       // Altın
    );

    // ==========================================================================
    // 1. OYUNU BAŞLATMA / DEVAM ETME METODU
    // ==========================================================================

    /**
     * Belirtilen hikayeyi başlatır veya mevcut oturuma devam eder.
     *
     * Akış:
     *   1. Hikayenin var olup olmadığını kontrol et.
     *   2. Oyuncunun bu hikayede aktif bir oturumu var mı bak.
     *      - Varsa → Kaldığı yerden devam et (mevcut sahneyi döndür).
     *      - Yoksa → Yeni oturum oluştur, başlangıç statlarını ata, ilk sahneyi döndür.
     *
     * @param storyId Başlatılacak hikayenin ID'si
     * @param user    Giriş yapmış kullanıcı (JWT'den çözülmüş)
     * @return SceneResponse — Sahne metni + statlar + envanter + seçenekler
     */
    @Transactional
    public SceneResponse startStory(Long storyId, User user) {
        // Hikayenin var olduğunu doğrula
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> ResourceNotFoundException.of("Hikaye", storyId));

        // Oyuncunun bu hikayede aktif oturumu var mı kontrol et
        var existingSession = sessionRepository
                .findByUserIdAndStoryIdAndActiveTrue(user.getId(), storyId);

        if (existingSession.isPresent()) {
            // Mevcut oturuma devam et — kaldığı sahneden devam eder
            PlayerSession session = existingSession.get();
            return prepareScene(session.getCurrentNode(), session);
        }

        // Yeni oturum oluştur — hikayenin ilk sahnesini bul
        Node firstNode = nodeRepository.findFirstByStoryIdOrderByIdAsc(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Bu hikayede sahne bulunamadı!"));

        // PlayerSession kaydını oluştur
        PlayerSession newSession = PlayerSession.builder()
                .user(user)
                .story(story)
                .currentNode(firstNode)
                .active(true)
                .build();
        sessionRepository.save(newSession);

        // Başlangıç statlarını ata (HEALTH=100, SANITY=100, GOLD=0)
        initializeDefaultStats(newSession);

        return prepareScene(firstNode, newSession);
    }

    // ==========================================================================
    // 2. KARAR VERME VE İLERLEME METODU
    // ==========================================================================

    /**
     * Oyuncunun seçimini işler, sonuçları uygular ve sonraki sahneyi döndürür.
     *
     * Akış:
     *   1. Seçeneğin var olduğunu doğrula.
     *   2. Oturumun aktif ve bu seçeneğe ait sahneyle uyumlu olduğunu kontrol et.
     *   3. Seçenek gereksinimlerini kontrol et (stat/eşya koşulları).
     *   4. Sonuçları uygula (stat değişikliği, eşya ver/al).
     *   5. Oturumun mevcut sahnesini güncelle.
     *   6. Eğer sonraki sahne bir bitiş sahnesi ise, oturumu kapat.
     *   7. Yeni sahneyi hazırlayıp döndür.
     *
     * @param choiceId  Seçilen seçeneğin ID'si
     * @param sessionId Oyuncunun aktif oturum ID'si
     * @param user      Giriş yapmış kullanıcı
     * @return SceneResponse
     */
    @Transactional
    public SceneResponse makeChoice(Long choiceId, Long sessionId, User user) {
        // 1. Seçeneği ve oturumu bul
        Choice choice = choiceRepository.findById(choiceId)
                .orElseThrow(() -> ResourceNotFoundException.of("Seçim", choiceId));

        PlayerSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> ResourceNotFoundException.of("Oturum", sessionId));

        // 2. Güvenlik kontrolü — bu oturum bu kullanıcıya ait mi?
        if (!session.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("Bu oturum size ait değil!");
        }

        // 3. Oturum aktif mi?
        if (!session.getActive()) {
            throw new InvalidGameActionException("Bu oturum zaten sona ermiş!");
        }

        // 4. Seçenek bu sahneden mi? (Oyuncu başka bir sahnenin seçeneğini seçmeye çalışıyor olabilir)
        if (!choice.getCurrentNode().getId().equals(session.getCurrentNode().getId())) {
            throw new InvalidGameActionException("Bu seçenek mevcut sahnenize ait değil!");
        }

        // 5. Seçenek gereksinimlerini kontrol et
        List<ChoiceRequirement> requirements = choice.getRequirements();
        if (!requirements.isEmpty()) {
            validateRequirements(requirements, session);
        }

        // 6. Seçenek sonuçlarını uygula (stat değişikliği, eşya ver/al)
        List<ChoiceConsequence> consequences = choice.getConsequences();
        if (!consequences.isEmpty()) {
            applyConsequences(consequences, session);
        }

        // 7. Oturumun mevcut sahnesini güncelle — bir sonraki sahneye geç
        Node nextNode = choice.getNextNode();
        session.setCurrentNode(nextNode);

        // 8. Eğer bitiş sahnesi ise oturumu kapat
        if (Boolean.TRUE.equals(nextNode.getIsEnding())) {
            session.setActive(false);
        }

        // 9. Oturumu kaydet
        sessionRepository.save(session);

        // 10. Yeni sahneyi hazırlayıp döndür
        return prepareScene(nextNode, session);
    }

    // ==========================================================================
    // 3. AKTİF OTURUMLARI LİSTELEME & OYUNCU PROFİLİ
    // ==========================================================================

    /**
     * Kullanıcının tüm aktif oturumlarını DTO listesi olarak döner.
     * Çıplak entity dışarı sızmaz — sadece client'ın ihtiyaç duyduğu alanlar döner.
     * "Devam Et" menüsünde kullanılmak üzere tasarlandı.
     */
    public List<SessionDTO> getActiveSessions(User user) {
        List<PlayerSession> sessions = sessionRepository.findByUserIdAndActiveTrue(user.getId());
        return sessions.stream()
                .map(this::convertToSessionDTO)
                .collect(Collectors.toList());
    }

    /**
     * Oyuncunun profil bilgilerini ve aktif oturumlarını döner.
     * /api/story/profile endpoint'inden çağrılır.
     */
    public PlayerProfileResponse getPlayerProfile(User user) {
        List<SessionDTO> activeSessions = getActiveSessions(user);

        return PlayerProfileResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .activeSessions(activeSessions)
                .build();
    }

    /**
     * Belirli bir oturumun anlık stat ve envanter bilgilerini döner.
     * /api/story/session/{sessionId}/status endpoint'inden çağrılır.
     * Sahne bilgisi de dahil edilir — oyuncunun mevcut durumunun tam resmi.
     */
    @Transactional(readOnly = true)
    public SceneResponse getSessionStatus(Long sessionId, User user) {
        PlayerSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> ResourceNotFoundException.of("Oturum", sessionId));

        // Güvenlik kontrolü — bu oturum bu kullanıcıya ait mi?
        if (!session.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("Bu oturum size ait değil!");
        }

        return prepareScene(session.getCurrentNode(), session);
    }

    /**
     * PlayerSession entity'sini SessionDTO'ya dönüştürür.
     * Entity'nin iç ilişkilerini (User, Story, Node) istemciye sızdırmadan
     * sadece gerekli alanları kopyalar.
     */
    private SessionDTO convertToSessionDTO(PlayerSession session) {
        return SessionDTO.builder()
                .sessionId(session.getId())
                .storyId(session.getStory().getId())
                .storyTitle(session.getStory().getTitle())
                .currentNodeId(session.getCurrentNode().getId())
                .active(session.getActive())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }

    // ==========================================================================
    // 4. SAHNE HAZIRLAMA (CORE RPG MOTORU)
    // ==========================================================================

    /**
     * Sahne yanıt paketini hazırlar — RPG motorunun en kritik metodu.
     *
     * Bu metod şunları yapar:
     *   1. Sahne metnini alır.
     *   2. Oyuncunun güncel statlarını ve envanterini yükler.
     *   3. Bu sahnedeki seçenekleri getirir.
     *   4. Her seçenek için gereksinimleri kontrol eder:
     *      - Gereksinimler karşılanıyorsa → locked=false
     *      - Karşılanmıyorsa → locked=true + lockReason
     *   5. Tüm bilgileri SceneResponse DTO'suna paketler.
     *
     * @param node    Gösterilecek sahne
     * @param session Oyuncunun mevcut oturumu
     * @return SceneResponse
     */
    private SceneResponse prepareScene(Node node, PlayerSession session) {
        // 1. Oyuncunun güncel statlarını yükle → Map<StatAdı, Değer>
        Map<String, Integer> statsMap = loadPlayerStats(session.getId());

        // 2. Oyuncunun envanterini yükle → Map<EşyaAdı, Miktar>
        Map<String, Integer> inventoryMap = loadPlayerInventory(session.getId());

        // 3. Bu sahnedeki seçenekleri getir
        List<Choice> choices = choiceRepository.findByCurrentNodeId(node.getId());

        // 4. Her seçeneği ChoiceDTO'ya dönüştür (locked/unlocked kontrolüyle)
        List<ChoiceDTO> choiceDTOs = new ArrayList<>();
        for (Choice choice : choices) {
            ChoiceDTO dto = evaluateChoice(choice, statsMap, inventoryMap);
            choiceDTOs.add(dto);
        }

        // 5. SceneResponse paketini oluştur ve döndür
        return SceneResponse.builder()
                .text(node.getSceneText())
                .isEnding(Boolean.TRUE.equals(node.getIsEnding()))
                .sessionId(session.getId())
                .playerStats(statsMap)
                .playerInventory(inventoryMap)
                .availableChoices(choiceDTOs)
                .build();
    }

    // ==========================================================================
    // 5. YARDIMCI METODLAR
    // ==========================================================================

    /**
     * Yeni oturuma varsayılan başlangıç statlarını atar.
     * DEFAULT_STATS map'indeki her stat için bir PlayerStat kaydı oluşturur.
     */
    private void initializeDefaultStats(PlayerSession session) {
        DEFAULT_STATS.forEach((statName, statValue) -> {
            PlayerStat stat = PlayerStat.builder()
                    .session(session)
                    .statName(statName)
                    .statValue(statValue)
                    .build();
            statRepository.save(stat);
        });
    }

    /**
     * Oyuncunun statlarını veritabanından yükleyip Map'e dönüştürür.
     * LinkedHashMap ile sıralı tutulur (ekleme sırasına göre).
     */
    private Map<String, Integer> loadPlayerStats(Long sessionId) {
        return statRepository.findBySessionId(sessionId).stream()
                .collect(Collectors.toMap(
                        PlayerStat::getStatName,
                        PlayerStat::getStatValue,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    /**
     * Oyuncunun envanterini veritabanından yükleyip Map'e dönüştürür.
     */
    private Map<String, Integer> loadPlayerInventory(Long sessionId) {
        return inventoryRepository.findBySessionId(sessionId).stream()
                .collect(Collectors.toMap(
                        PlayerInventory::getItemName,
                        PlayerInventory::getQuantity,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    /**
     * Tek bir seçeneği değerlendirir — gereksinimlerini kontrol edip ChoiceDTO üretir.
     *
     * Her gereksinim için:
     *   - Stat koşulu varsa → Oyuncunun stat'ı minimum değerin üstünde mi?
     *   - Eşya koşulu varsa → Oyuncunun envanterinde bu eşya var mı?
     *   - Herhangi bir koşul başarısızsa → locked=true, sebep mesajı oluşturulur.
     */
    private ChoiceDTO evaluateChoice(Choice choice, Map<String, Integer> stats, Map<String, Integer> inventory) {
        List<ChoiceRequirement> requirements = choice.getRequirements();
        List<String> failReasons = new ArrayList<>();

        for (ChoiceRequirement req : requirements) {
            // Stat koşulunu kontrol et
            if (req.getRequiredStat() != null && req.getMinimumValue() != null) {
                int currentValue = stats.getOrDefault(req.getRequiredStat(), 0);
                if (currentValue < req.getMinimumValue()) {
                    failReasons.add(
                            req.getRequiredStat() + " en az " + req.getMinimumValue()
                                    + " olmalı (Mevcut: " + currentValue + ")"
                    );
                }
            }

            // Eşya koşulunu kontrol et
            if (req.getRequiredItem() != null) {
                int itemCount = inventory.getOrDefault(req.getRequiredItem(), 0);
                if (itemCount <= 0) {
                    failReasons.add(
                            "\"" + req.getRequiredItem() + "\" eşyası gerekli"
                    );
                }
            }
        }

        // Sonucu ChoiceDTO olarak döndür
        boolean isLocked = !failReasons.isEmpty();
        String lockReason = isLocked ? String.join(" | ", failReasons) : null;

        return ChoiceDTO.builder()
                .id(choice.getId())
                .text(choice.getChoiceText())
                .locked(isLocked)
                .lockReason(lockReason)
                .build();
    }

    /**
     * Seçenek gereksinimlerini doğrular.
     * makeChoice sırasında çağrılır — eğer gereksinimler karşılanmıyorsa
     * RuntimeException fırlatılır ve seçim işlemi iptal edilir.
     *
     * Bu, API'nin client tarafında bypass edilmesini engeller.
     * (Client locked=true olan bir seçeneği POST ederse burada yakalanır)
     */
    private void validateRequirements(List<ChoiceRequirement> requirements, PlayerSession session) {
        Map<String, Integer> stats = loadPlayerStats(session.getId());
        Map<String, Integer> inventory = loadPlayerInventory(session.getId());

        for (ChoiceRequirement req : requirements) {
            // Stat koşulunu kontrol et
            if (req.getRequiredStat() != null && req.getMinimumValue() != null) {
                int currentValue = stats.getOrDefault(req.getRequiredStat(), 0);
                if (currentValue < req.getMinimumValue()) {
                    throw InsufficientStatException.of(req.getRequiredStat(), req.getMinimumValue(), currentValue);
                }
            }

            // Eşya koşulunu kontrol et
            if (req.getRequiredItem() != null) {
                int itemCount = inventory.getOrDefault(req.getRequiredItem(), 0);
                if (itemCount <= 0) {
                    throw MissingItemException.of(req.getRequiredItem());
                }
            }
        }
    }

    /**
     * Seçenek sonuçlarını oyuncunun oturumuna uygular.
     *
     * Üç tip sonuç desteklenir:
     *   1. Stat Değişikliği → modifierValue kadar artır/azalt
     *   2. Eşya Kazanma    → Envantere eşya ekle veya miktarını artır
     *   3. Eşya Kaybetme   → Envanterden eşya çıkar (miktar 0'a düşerse sil)
     */
    private void applyConsequences(List<ChoiceConsequence> consequences, PlayerSession session) {
        for (ChoiceConsequence consequence : consequences) {

            // --- Stat Değişikliği ---
            if (consequence.getStatToModify() != null && consequence.getModifierValue() != null) {
                applyStatChange(session, consequence.getStatToModify(), consequence.getModifierValue());
            }

            // --- Eşya Kazanma ---
            if (consequence.getItemToGive() != null) {
                int qty = consequence.getItemQuantity() != null ? consequence.getItemQuantity() : 1;
                giveItem(session, consequence.getItemToGive(), qty);
            }

            // --- Eşya Kaybetme ---
            if (consequence.getItemToRemove() != null) {
                int qty = consequence.getRemoveQuantity() != null ? consequence.getRemoveQuantity() : 1;
                removeItem(session, consequence.getItemToRemove(), qty);
            }
        }
    }

    /**
     * Belirtilen stat'ın değerini modifierValue kadar değiştirir.
     * Stat bulunamazsa yeni kayıt oluşturulur.
     * Stat değeri 0'ın altına düşmez (minimum 0).
     */
    private void applyStatChange(PlayerSession session, String statName, int modifierValue) {
        var statOpt = statRepository.findBySessionIdAndStatName(session.getId(), statName);

        PlayerStat stat;
        if (statOpt.isPresent()) {
            stat = statOpt.get();
            // Yeni değeri hesapla — minimum 0 (negatife düşmesin)
            int newValue = Math.max(0, stat.getStatValue() + modifierValue);
            stat.setStatValue(newValue);
        } else {
            // Stat yoksa yeni oluştur (ör: hikaye tasarımcısı yeni bir stat eklemiş)
            int initialValue = Math.max(0, modifierValue);
            stat = PlayerStat.builder()
                    .session(session)
                    .statName(statName)
                    .statValue(initialValue)
                    .build();
        }
        statRepository.save(stat);
    }

    /**
     * Oyuncunun envanterine eşya ekler.
     * Eşya zaten varsa miktarını artırır, yoksa yeni kayıt oluşturur.
     */
    private void giveItem(PlayerSession session, String itemName, int quantity) {
        var itemOpt = inventoryRepository.findBySessionIdAndItemName(session.getId(), itemName);

        PlayerInventory item;
        if (itemOpt.isPresent()) {
            item = itemOpt.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            item = PlayerInventory.builder()
                    .session(session)
                    .itemName(itemName)
                    .quantity(quantity)
                    .build();
        }
        inventoryRepository.save(item);
    }

    /**
     * Oyuncunun envanterinden eşya çıkarır.
     * Miktar 0'a düşerse kayıt veritabanından silinir.
     */
    private void removeItem(PlayerSession session, String itemName, int quantity) {
        var itemOpt = inventoryRepository.findBySessionIdAndItemName(session.getId(), itemName);

        if (itemOpt.isPresent()) {
            PlayerInventory item = itemOpt.get();
            int newQuantity = item.getQuantity() - quantity;

            if (newQuantity <= 0) {
                // Eşya tükendi — veritabanından sil
                inventoryRepository.delete(item);
            } else {
                item.setQuantity(newQuantity);
                inventoryRepository.save(item);
            }
        }
        // Eşya yoksa sessizce geç (hata fırlatmaya gerek yok)
    }
}