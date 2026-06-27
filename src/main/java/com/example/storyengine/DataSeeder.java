package com.example.storyengine;

import com.example.storyengine.entity.*;
import com.example.storyengine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Uygulama başladığında veritabanını test verileriyle doldurur.
 * Eğer veritabanında hiç hikaye yoksa bu verileri ekler.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StoryRepository storyRepository;
    private final NodeRepository nodeRepository;
    private final ChoiceRepository choiceRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Eğer veritabanında hikaye varsa, ekleme yapma (veri zaten var)
        if (storyRepository.count() > 0) {
            return;
        }

        System.out.println("TEST VERİLERİ YÜKLENİYOR...");

        // 1. Admin Kullanıcısı Oluştur
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(User.builder()
                    .username("admin")
                    .email("admin@storyengine.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build());
        }

        // 2. Normal Oyuncu Oluştur
        if (!userRepository.existsByUsername("oyuncu")) {
            userRepository.save(User.builder()
                    .username("oyuncu")
                    .email("oyuncu@storyengine.com")
                    .password(passwordEncoder.encode("oyuncu123"))
                    .role(Role.USER)
                    .build());
        }

        // 3. Hikaye Oluştur
        Story story = new Story();
        story.setTitle("Kayıp Tapınak Macerası");
        story.setDescription("Eski bir tapınakta hayatta kalma mücadelesi. (RPG Test Hikayesi)");
        story = storyRepository.save(story);

        // 4. Sahneleri Oluştur (Nodes)
        Node node1 = new Node();
        node1.setStory(story);
        node1.setSceneText("Karanlık bir mağaranın girişindesin. İçeriden ürkütücü sesler geliyor. Yerde bir meşale var.");
        node1.setIsEnding(false);
        node1 = nodeRepository.save(node1);

        Node node2 = new Node();
        node2.setStory(story);
        node2.setSceneText("Meşaleyi aldın ve içeri girdin. Karşına iki kapı çıktı.");
        node2.setIsEnding(false);
        node2 = nodeRepository.save(node2);

        Node node3 = new Node();
        node3.setStory(story);
        node3.setSceneText("Sol kapıdan girdin ancak içerideki zehirli gazdan etkilendin! (Canın azaldı). Şimdi karanlık bir koridordasın.");
        node3.setIsEnding(false);
        node3 = nodeRepository.save(node3);

        Node node4 = new Node();
        node4.setStory(story);
        node4.setSceneText("Sağ kapı kilitli görünüyor. Belki büyüyle veya bir anahtarla açabilirsin.");
        node4.setIsEnding(false);
        node4 = nodeRepository.save(node4);
        
        Node nodeEnd = new Node();
        nodeEnd.setStory(story);
        nodeEnd.setSceneText("Zorlukları aştın ve tapınağın hazinesini buldun! OYUN BİTTİ.");
        nodeEnd.setIsEnding(true);
        nodeEnd = nodeRepository.save(nodeEnd);

        // 5. Seçenekler (Choices) ve RPG Sonuçları/Gereksinimleri
        
        // Node 1 -> Node 2 (Meşaleyi al ve gir)
        Choice choice1 = new Choice();
        choice1.setChoiceText("Meşaleyi alıp mağaraya gir");
        choice1.setCurrentNode(node1);
        choice1.setNextNode(node2);
        // Sonuç: Envantere "MEŞALE" ekle
        choice1.getConsequences().add(ChoiceConsequence.builder()
                .choice(choice1)
                .itemToGive("MEŞALE")
                .itemQuantity(1)
                .build());
        choiceRepository.save(choice1);

        // Node 2 -> Node 3 (Sol kapıdan gir - Zehirli)
        Choice choice2 = new Choice();
        choice2.setChoiceText("Sol kapıdan ilerle");
        choice2.setCurrentNode(node2);
        choice2.setNextNode(node3);
        // Sonuç: HEALTH 20 azalır
        choice2.getConsequences().add(ChoiceConsequence.builder()
                .choice(choice2)
                .statToModify("HEALTH")
                .modifierValue(-20)
                .build());
        choiceRepository.save(choice2);

        // Node 2 -> Node 4 (Sağ kapıyı incele)
        Choice choice3 = new Choice();
        choice3.setChoiceText("Sağ kapıyı incele");
        choice3.setCurrentNode(node2);
        choice3.setNextNode(node4);
        choiceRepository.save(choice3);

        // Node 4 -> Node End (Kapıyı sihirle kırarak aç - Sanity Gerektirir)
        Choice choice4 = new Choice();
        choice4.setChoiceText("Zihnini zorlayarak büyü yap ve kapıyı patlat");
        choice4.setCurrentNode(node4);
        choice4.setNextNode(nodeEnd);
        // Gereksinim: SANITY >= 50
        choice4.getRequirements().add(ChoiceRequirement.builder()
                .choice(choice4)
                .requiredStat("SANITY")
                .minimumValue(50)
                .build());
        // Sonuç: SANITY 30 azalır
        choice4.getConsequences().add(ChoiceConsequence.builder()
                .choice(choice4)
                .statToModify("SANITY")
                .modifierValue(-30)
                .build());
        choiceRepository.save(choice4);

        System.out.println("TEST VERİLERİ BAŞARIYLA YÜKLENDİ!");
        System.out.println("Kullanıcılar: admin/admin123 , oyuncu/oyuncu123");
    }
}
