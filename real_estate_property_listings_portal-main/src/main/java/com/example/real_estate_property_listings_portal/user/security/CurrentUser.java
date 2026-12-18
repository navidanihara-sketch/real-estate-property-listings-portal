package com.example.real_estate_property_listings_portal.user.security;
import com.example.real_estate_property_listings_portal.user.model.User;
import com.example.real_estate_property_listings_portal.user.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
@Component
public class CurrentUser {
    private final UserRepository repository;
    public CurrentUser(UserRepository repository) { this.repository = repository; }
    public User requireUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof PortalPrincipal))
            throw new AccessDeniedException("Please sign in.");
        PortalPrincipal principal = (PortalPrincipal) auth.getPrincipal();
        User user = repository.findById(principal.getUserId())
                .orElseThrow(() -> new AccessDeniedException("Account unavailable."));
        if (!user.isActive() || !user.getPasswordHash().equals(principal.getPassword())
                || !principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + user.getRole())))
            throw new AccessDeniedException("Please sign in again.");
        return user;
    }
    public Long id() { return requireUser().getUserId(); }
    public User requireAdmin() {
        User user = requireUser();
        if (!"ADMIN".equals(user.getRole())) throw new AccessDeniedException("Administrator access required.");
        return user;
    }
}
