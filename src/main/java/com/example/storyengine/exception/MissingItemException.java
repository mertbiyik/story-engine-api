package com.example.storyengine.exception;

/**
 * Eksik Eşya İstisnası.
 *
 * Oyuncunun envanterinde gerekli eşya olmadığında fırlatılır.
 * Örnek: "Kapıyı aç" seçeneği ANAHTAR gerektiriyor ama oyuncuda yok.
 *
 * HTTP durum kodu: 400 BAD REQUEST
 */
public class MissingItemException extends RuntimeException {

    public MissingItemException(String message) {
        super(message);
    }

    public static MissingItemException of(String itemName) {
        return new MissingItemException(
                "Eksik eşya! \"" + itemName + "\" eşyasına sahip olmalısınız."
        );
    }
}
