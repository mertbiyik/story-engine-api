package com.example.storyengine.exception;

/**
 * Mükerrer Kaynak İstisnası.
 *
 * Zaten mevcut olan bir kaynağı tekrar oluşturmaya çalışıldığında fırlatılır.
 * Örnek: Aynı kullanıcı adı veya e-posta ile kayıt olma denemesi.
 *
 * HTTP durum kodu: 409 CONFLICT
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
