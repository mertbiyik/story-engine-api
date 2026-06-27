package com.example.storyengine.service;

import com.example.storyengine.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security'nin UserDetailsService arayüzünün implementasyonu.
 *
 * Security altyapısı bir kullanıcıyı doğrulamak istediğinde bu sınıfı çağırır.
 * loadUserByUsername metodu veritabanından User entity'sini çeker.
 * User sınıfımız zaten UserDetails'ı implemente ettiği için doğrudan dönülebilir.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Kullanıcı adına göre kullanıcıyı veritabanından yükler.
     * Spring Security tarafından hem login hem JWT doğrulamasında çağrılır.
     *
     * @param username Aranan kullanıcı adı
     * @return UserDetails (bizim User entity'miz)
     * @throws UsernameNotFoundException Kullanıcı bulunamazsa
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Kullanıcı bulunamadı: " + username
                ));
    }
}
