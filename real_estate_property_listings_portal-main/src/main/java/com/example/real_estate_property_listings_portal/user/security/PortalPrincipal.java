package com.example.real_estate_property_listings_portal.user.security;
import com.example.real_estate_property_listings_portal.user.model.User;
import org.springframework.security.core.authority.AuthorityUtils;

/** The database ID remains stable even when the user edits their email. */
public class PortalPrincipal extends org.springframework.security.core.userdetails.User {
    private final Long userId;
    public PortalPrincipal(User user) {
        super(user.getEmail(), user.getPasswordHash(), user.isActive(), true, true, true,
                AuthorityUtils.createAuthorityList("ROLE_" + user.getRole()));
        this.userId = user.getUserId();
    }
    public Long getUserId() { return userId; }
    // Retain the encoded value for session revocation checks; never expose it in a view.
    @Override public void eraseCredentials() { }
}
