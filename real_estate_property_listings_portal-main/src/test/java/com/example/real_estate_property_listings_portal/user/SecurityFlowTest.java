package com.example.real_estate_property_listings_portal.user;
import com.example.real_estate_property_listings_portal.user.model.User;
import com.example.real_estate_property_listings_portal.user.repository.UserRepository;
import com.example.real_estate_property_listings_portal.user.security.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
@SpringJUnitConfig(SecurityFlowTest.Config.class)
@WebAppConfiguration
class SecurityFlowTest {
    @Configuration @EnableWebMvc @EnableWebSecurity
    @Import(SecurityConfig.class)
    static class Config {
        @Bean UserRepository repository() { return mock(UserRepository.class); }
        @Bean PortalUserDetailsService details(UserRepository r) { return new PortalUserDetailsService(r); }
        @Bean Probe probe() { return new Probe(); }
    }
    @RestController static class Probe {
        @GetMapping("/probe") String profile() { return "ok"; }
        @GetMapping("/users/admin/probe") String admin() { return "admin"; }
        @PostMapping("/probe") String change() { return "changed"; }
    }
    @Autowired WebApplicationContext context;
    @Autowired UserRepository repository;
    @Autowired PasswordEncoder encoder;
    MockMvc mvc; User user;
    @BeforeEach void setup() {
        reset(repository);mvc=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        user=new User();ReflectionTestUtils.setField(user,"userId",100L);
        user.setEmail("member@example.test");user.setName("Member");user.setPasswordHash(encoder.encode("Password-123"));
        when(repository.findByEmail("member@example.test")).thenReturn(Optional.of(user));
        when(repository.findById(100L)).thenReturn(Optional.of(user));
    }
    MockHttpSession login() throws Exception {
        return (MockHttpSession)mvc.perform(post("/users/login").with(csrf())
            .param("email"," MEMBER@EXAMPLE.TEST ").param("password","Password-123"))
            .andExpect(redirectedUrl("/users/profile")).andReturn().getRequest().getSession(false);
    }
    @Test void anonymousCannotAccessProtectedPage() throws Exception {
        mvc.perform(get("/probe")).andExpect(status().is3xxRedirection());
    }
    @Test void validLoginAndRoleRestrictionAndCsrf() throws Exception {
        var session=login();
        mvc.perform(get("/probe").session(session)).andExpect(status().isOk());
        mvc.perform(get("/users/admin/probe").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/probe").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/probe").session(session).with(csrf())).andExpect(status().isOk());
    }
    @Test void wrongPasswordAndInactiveAccountCannotLogin() throws Exception {
        mvc.perform(post("/users/login").with(csrf()).param("email","member@example.test").param("password","wrong"))
            .andExpect(redirectedUrl("/users/login?error"));
        user.setActive(false);
        mvc.perform(post("/users/login").with(csrf()).param("email","member@example.test").param("password","Password-123"))
            .andExpect(redirectedUrl("/users/login?error"));
    }
    @Test void deactivationRevokesExistingSession() throws Exception {
        var session=login();user.setActive(false);
        mvc.perform(get("/probe").session(session)).andExpect(redirectedUrl("/users/login?expired"));
    }
    @Test void passwordChangeRevokesExistingSession() throws Exception {
        var session=login();user.setPasswordHash(encoder.encode("New-password-123"));
        mvc.perform(get("/probe").session(session)).andExpect(redirectedUrl("/users/login?expired"));
    }
    @Test void logoutEndsSession() throws Exception {
        var session=login();
        mvc.perform(post("/users/logout").session(session).with(csrf())).andExpect(redirectedUrl("/users/login?logout"));
        mvc.perform(get("/probe")).andExpect(status().is3xxRedirection());
    }
}
