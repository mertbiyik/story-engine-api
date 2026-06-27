package com.example.storyengine.exception;

/**
 * Geçersiz Oyun Aksiyonu İstisnası.
 *
 * Oyuncunun geçersiz bir oyun eylemi yapmaya çalıştığında fırlatılır.
 * Örnekler:
 *   - Sona ermiş bir oturumda seçim yapma
 *   - Başka bir sahnenin seçeneğini seçme
 *   - Geçersiz gereksinim/sonuç tanımı oluşturma
 *
 * HTTP durum kodu: 400 BAD REQUEST
 */
public class InvalidGameActionException extends RuntimeException {

    public InvalidGameActionException(String message) {
        super(message);
    }
}
