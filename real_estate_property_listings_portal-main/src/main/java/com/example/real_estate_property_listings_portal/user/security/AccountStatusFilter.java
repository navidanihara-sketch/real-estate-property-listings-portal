package com.example.real_estate_property_listings_portal.user.security;
import com.example.real_estate_property_listings_portal.user.repository.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
/** Rechecks existing sessions after account deactivation, role or password changes. */
public class AccountStatusFilter extends OncePerRequestFilter {
    private final UserRepository repository;
    public AccountStatusFilter(UserRepository repository) { this.repository = repository; }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                              FilterChain chain) throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof PortalPrincipal principal) {
            var user = repository.findById(principal.getUserId());
            boolean valid = user.isPresent() && user.get().isActive()
                    && user.get().getPasswordHash().equals(principal.getPassword())
                    && principal.getAuthorities().stream().anyMatch(a ->
                        a.getAuthority().equals("ROLE_" + user.get().getRole()));
            if (!valid) {
                var session = request.getSession(false);
                if (session != null) session.invalidate();
                SecurityContextHolder.clearContext();
                response.sendRedirect(request.getContextPath() + "/users/login?expired");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
