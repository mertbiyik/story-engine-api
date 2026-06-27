package com.example.storyengine.service;

import com.example.storyengine.dto.admin.*;
import com.example.storyengine.entity.*;
import com.example.storyengine.exception.*;
import com.example.storyengine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Admin Yönetim Servisi.
 *
 * Sadece ADMIN rolüne sahip kullanıcılar tarafından kullanılır.
 * Hikaye dünyasını yaratmak ve düzenlemek için gerekli tüm CRUD operasyonlarını sağlar.
 *
 * Sorumluluklar:
 *   1. Hikaye (Story) CRUD
 *   2. Sahne (Node) CRUD — Hikayeye bağlı
 *   3. Seçenek (Choice) CRUD — Sahneleri birbirine bağlar
 *   4. Gereksinim (ChoiceRequirement) yönetimi — Seçeneğe bağlı
 *   5. Sonuç (ChoiceConsequence) yönetimi — Seçeneğe bağlı
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final StoryRepository storyRepository;
    private final NodeRepository nodeRepository;
    private final ChoiceRepository choiceRepository;
    private final ChoiceRequirementRepository requirementRepository;
    private final ChoiceConsequenceRepository consequenceRepository;

    // ==========================================================================
    // 1. HİKAYE (STORY) CRUD
    // ==========================================================================

    /**
     * Tüm hikayeleri listeler.
     * Admin panelinde hikaye yönetimi ana sayfası için kullanılır.
     */
    public List<Story> getAllStories() {
        return storyRepository.findAll();
    }

    /**
     * Belirli bir hikayeyi ID ile getirir.
     */
    public Story getStoryById(Long id) {
        return storyRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Hikaye", id));
    }

    /**
     * Yeni hikaye oluşturur.
     *
     * @param request StoryRequest DTO (title, description)
     * @return Oluşturulan Story entity'si
     */
    @Transactional
    public Story createStory(StoryRequest request) {
        Story story = new Story();
        story.setTitle(request.getTitle());
        story.setDescription(request.getDescription());
        return storyRepository.save(story);
    }

    /**
     * Mevcut hikayeyi günceller.
     *
     * @param id      Güncellenecek hikayenin ID'si
     * @param request StoryRequest DTO
     * @return Güncellenen Story entity'si
     */
    @Transactional
    public Story updateStory(Long id, StoryRequest request) {
        Story story = getStoryById(id);
        story.setTitle(request.getTitle());
        story.setDescription(request.getDescription());
        return storyRepository.save(story);
    }

    /**
     * Hikayeyi siler.
     * Dikkat: Cascade ayarları yoksa ilişkili sahneler/seçenekler önce silinmelidir.
     */
    @Transactional
    public void deleteStory(Long id) {
        Story story = getStoryById(id);
        storyRepository.delete(story);
    }

    // ==========================================================================
    // 2. SAHNE (NODE) CRUD
    // ==========================================================================

    /**
     * Belirli bir hikayeye ait tüm sahneleri listeler.
     * Hikaye düzenleyicide sahne listesi için kullanılır.
     */
    public List<Node> getNodesByStoryId(Long storyId) {
        // Hikayenin var olduğunu doğrula
        getStoryById(storyId);
        return nodeRepository.findByStoryId(storyId);
    }

    /**
     * Belirli bir sahneyi ID ile getirir.
     */
    public Node getNodeById(Long id) {
        return nodeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Sahne", id));
    }

    /**
     * Belirli bir hikayeye yeni sahne ekler.
     *
     * @param storyId Sahnenin ekleneceği hikaye ID'si
     * @param request NodeRequest DTO (sceneText, isEnding)
     * @return Oluşturulan Node entity'si
     */
    @Transactional
    public Node createNode(Long storyId, NodeRequest request) {
        Story story = getStoryById(storyId);

        Node node = new Node();
        node.setStory(story);
        node.setSceneText(request.getSceneText());
        node.setIsEnding(request.getIsEnding());
        return nodeRepository.save(node);
    }

    /**
     * Mevcut sahneyi günceller.
     */
    @Transactional
    public Node updateNode(Long id, NodeRequest request) {
        Node node = getNodeById(id);
        node.setSceneText(request.getSceneText());
        node.setIsEnding(request.getIsEnding());
        return nodeRepository.save(node);
    }

    /**
     * Sahneyi siler.
     */
    @Transactional
    public void deleteNode(Long id) {
        Node node = getNodeById(id);
        nodeRepository.delete(node);
    }

    // ==========================================================================
    // 3. SEÇENEK (CHOICE) CRUD
    // ==========================================================================

    /**
     * Belirli bir sahneye ait tüm seçenekleri listeler.
     */
    public List<Choice> getChoicesByNodeId(Long nodeId) {
        return choiceRepository.findByCurrentNodeId(nodeId);
    }

    /**
     * Yeni seçenek oluşturur — iki sahneyi birbirine bağlar.
     *
     * @param request ChoiceRequest DTO (choiceText, currentNodeId, nextNodeId)
     * @return Oluşturulan Choice entity'si
     */
    @Transactional
    public Choice createChoice(ChoiceRequest request) {
        // Mevcut ve sonraki sahnelerin var olduğunu doğrula
        Node currentNode = getNodeById(request.getCurrentNodeId());
        Node nextNode = getNodeById(request.getNextNodeId());

        Choice choice = new Choice();
        choice.setChoiceText(request.getChoiceText());
        choice.setCurrentNode(currentNode);
        choice.setNextNode(nextNode);
        return choiceRepository.save(choice);
    }

    /**
     * Mevcut seçeneği günceller.
     */
    @Transactional
    public Choice updateChoice(Long id, ChoiceRequest request) {
        Choice choice = choiceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Seçenek", id));

        Node currentNode = getNodeById(request.getCurrentNodeId());
        Node nextNode = getNodeById(request.getNextNodeId());

        choice.setChoiceText(request.getChoiceText());
        choice.setCurrentNode(currentNode);
        choice.setNextNode(nextNode);
        return choiceRepository.save(choice);
    }

    /**
     * Seçeneği siler.
     * CascadeType.ALL sayesinde ilişkili requirement ve consequence'lar da silinir.
     */
    @Transactional
    public void deleteChoice(Long id) {
        Choice choice = choiceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Seçenek", id));
        choiceRepository.delete(choice);
    }

    // ==========================================================================
    // 4. GEREKSİNİM (CHOICE REQUIREMENT) YÖNETİMİ
    // ==========================================================================

    /**
     * Belirli bir seçeneğin tüm gereksinimlerini listeler.
     */
    public List<ChoiceRequirement> getRequirementsByChoiceId(Long choiceId) {
        return requirementRepository.findByChoiceId(choiceId);
    }

    /**
     * Seçeneğe yeni gereksinim ekler.
     *
     * En az bir koşul türü belirtilmelidir:
     *   - Stat koşulu (requiredStat + minimumValue)
     *   - Eşya koşulu (requiredItem)
     *
     * @param choiceId Gereksinimin ekleneceği seçenek ID'si
     * @param request  RequirementRequest DTO
     * @return Oluşturulan ChoiceRequirement entity'si
     */
    @Transactional
    public ChoiceRequirement addRequirement(Long choiceId, RequirementRequest request) {
        Choice choice = choiceRepository.findById(choiceId)
                .orElseThrow(() -> ResourceNotFoundException.of("Seçenek", choiceId));

        // En az bir koşul türü belirtilmeli
        if (request.getRequiredStat() == null && request.getRequiredItem() == null) {
            throw new InvalidGameActionException("En az bir koşul türü belirtilmelidir (stat veya eşya)!");
        }

        // Stat koşulu varsa minimumValue zorunlu
        if (request.getRequiredStat() != null && request.getMinimumValue() == null) {
            throw new InvalidGameActionException("Stat koşulu belirtildiğinde minimumValue zorunludur!");
        }

        ChoiceRequirement requirement = ChoiceRequirement.builder()
                .choice(choice)
                .requiredStat(request.getRequiredStat())
                .minimumValue(request.getMinimumValue())
                .requiredItem(request.getRequiredItem())
                .build();

        return requirementRepository.save(requirement);
    }

    /**
     * Gereksinimi siler.
     */
    @Transactional
    public void deleteRequirement(Long id) {
        ChoiceRequirement requirement = requirementRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Gereksinim", id));
        requirementRepository.delete(requirement);
    }

    // ==========================================================================
    // 5. SONUÇ (CHOICE CONSEQUENCE) YÖNETİMİ
    // ==========================================================================

    /**
     * Belirli bir seçeneğin tüm sonuçlarını listeler.
     */
    public List<ChoiceConsequence> getConsequencesByChoiceId(Long choiceId) {
        return consequenceRepository.findByChoiceId(choiceId);
    }

    /**
     * Seçeneğe yeni sonuç ekler.
     *
     * En az bir sonuç türü belirtilmelidir:
     *   - Stat değişikliği (statToModify + modifierValue)
     *   - Eşya kazanma (itemToGive)
     *   - Eşya kaybetme (itemToRemove)
     *
     * @param choiceId Sonucun ekleneceği seçenek ID'si
     * @param request  ConsequenceRequest DTO
     * @return Oluşturulan ChoiceConsequence entity'si
     */
    @Transactional
    public ChoiceConsequence addConsequence(Long choiceId, ConsequenceRequest request) {
        Choice choice = choiceRepository.findById(choiceId)
                .orElseThrow(() -> ResourceNotFoundException.of("Seçenek", choiceId));

        // En az bir sonuç türü belirtilmeli
        if (request.getStatToModify() == null
                && request.getItemToGive() == null
                && request.getItemToRemove() == null) {
            throw new InvalidGameActionException(
                    "En az bir sonuç türü belirtilmelidir (stat değişikliği, eşya verme veya eşya alma)!"
            );
        }

        // Stat değişikliği varsa modifierValue zorunlu
        if (request.getStatToModify() != null && request.getModifierValue() == null) {
            throw new InvalidGameActionException("Stat değişikliği belirtildiğinde modifierValue zorunludur!");
        }

        ChoiceConsequence consequence = ChoiceConsequence.builder()
                .choice(choice)
                .statToModify(request.getStatToModify())
                .modifierValue(request.getModifierValue())
                .itemToGive(request.getItemToGive())
                .itemQuantity(request.getItemQuantity() != null ? request.getItemQuantity() : 1)
                .itemToRemove(request.getItemToRemove())
                .removeQuantity(request.getRemoveQuantity() != null ? request.getRemoveQuantity() : 1)
                .build();

        return consequenceRepository.save(consequence);
    }

    /**
     * Sonucu siler.
     */
    @Transactional
    public void deleteConsequence(Long id) {
        ChoiceConsequence consequence = consequenceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Sonuç", id));
        consequenceRepository.delete(consequence);
    }
}
