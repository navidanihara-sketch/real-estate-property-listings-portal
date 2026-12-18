package com.example.real_estate_property_listings_portal.user.security;
import java.util.Locale;
import com.example.real_estate_property_listings_portal.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.*;
@Service
public class PortalUserDetailsService implements UserDetailsService {
    private final UserRepository repository;
    public PortalUserDetailsService(UserRepository repository) { this.repository = repository; }
    @Override public UserDetails loadUserByUsername(String email) {
        if (email == null) throw new UsernameNotFoundException("Invalid credentials");
        return repository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(PortalPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }
}
