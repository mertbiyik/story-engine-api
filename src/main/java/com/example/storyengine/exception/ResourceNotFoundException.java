package com.example.storyengine.exception;

/**
 * Kaynak Bulunamadı İstisnası.
 *
 * Veritabanında aranan bir kaynağın (Story, Node, Choice, User, Session vb.)
 * bulunamadığı durumlarda fırlatılır.
 *
 * HTTP durum kodu: 404 NOT FOUND
 *
 * Kullanım örnekleri:
 *   - "Hikaye bulunamadı! ID: 99"
 *   - "Sahne bulunamadı! ID: 5"
 *   - "Kullanıcı bulunamadı: maceraci_oyuncu"
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Kolay kullanım için fabrika metodu.
     * Örnek: ResourceNotFoundException.of("Hikaye", 99L)
     * → "Hikaye bulunamadı! ID: 99"
     */
    public static ResourceNotFoundException of(String resourceName, Long id) {
        return new ResourceNotFoundException(resourceName + " bulunamadı! ID: " + id);
    }
}
