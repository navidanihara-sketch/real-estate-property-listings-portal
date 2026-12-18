package com.example.real_estate_property_listings_portal.user.security;

import com.example.real_estate_property_listings_portal.user.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserRepository repository) throws Exception {

        http.authorizeHttpRequests(auth -> auth
                // Login and registration are publicly accessible.
                .requestMatchers(
                        "/users/register",
                        "/users/login",
                        "/error"
                ).permitAll()

                // Public browsing and static page assets.
                // Only the exact /reviews listing route is public.
                .requestMatchers(
                        HttpMethod.GET,
                        "/",
                        "/properties",
                        "/reviews",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/favicon.ico"
                ).permitAll()

                // User administration requires the ADMIN role.
                .requestMatchers("/users/admin/**").hasRole("ADMIN")

                // Review creation/editing/deletion, inquiries,
                // favorites and other account functions require login.
                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .loginPage("/users/login")
                .loginProcessingUrl("/users/login")
                .usernameParameter("email")
                .defaultSuccessUrl("/properties", false)
                .failureUrl("/users/login?error")
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutUrl("/users/logout")
                .logoutSuccessUrl("/properties")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
        );

        http.addFilterAfter(
                new AccountStatusFilter(repository),
                AnonymousAuthenticationFilter.class
        );

        // Keep CSRF protection enabled.
        return http.build();
    }
}