package com.example.real_estate_property_listings_portal.user;
import com.example.real_estate_property_listings_portal.user.model.User;
import com.example.real_estate_property_listings_portal.user.repository.UserRepository;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;
import com.example.real_estate_property_listings_portal.user.service.UserService;
import org.junit.jupiter.api.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class UserServiceTest {
    UserRepository repository;
    CurrentUser current;
    BCryptPasswordEncoder encoder;
    UserService service;
    User user(long id, String role) {
        User u = new User(); ReflectionTestUtils.setField(u,"userId",id);
        u.setName("Test Member");u.setEmail("member@example.test");u.setRole(role);u.setActive(true);
        u.setPasswordHash(encoder.encode("Old-password-123"));return u;
    }
    @BeforeEach void setup() {
        repository=mock(UserRepository.class);current=mock(CurrentUser.class);encoder=new BCryptPasswordEncoder(4);
        service=new UserService(repository,encoder,current);
        when(repository.saveAndFlush(any(User.class))).thenAnswer(i->i.getArgument(0));
    }
    @Test void registrationHashesPasswordAndNormalizesEmail() {
        User saved=service.registerUser(" Alice "," ALICE@EXAMPLE.TEST "," 123 ","Strong-password-123","Strong-password-123");
        assertEquals("Alice",saved.getName());assertEquals("alice@example.test",saved.getEmail());
        assertEquals("123",saved.getPhone());assertEquals("MEMBER",saved.getRole());assertTrue(saved.isActive());
        assertNotEquals("Strong-password-123",saved.getPasswordHash());assertTrue(encoder.matches("Strong-password-123",saved.getPasswordHash()));
    }
    @Test void invalidRegistrationNeverSaves() {
        assertThrows(IllegalArgumentException.class,()->service.registerUser(" ","a@b.test",null,"Password123","Password123"));
        assertThrows(IllegalArgumentException.class,()->service.registerUser("A","invalid",null,"Password123","Password123"));
        assertThrows(IllegalArgumentException.class,()->service.registerUser("A","a@b.test",null,"short","short"));
        assertThrows(IllegalArgumentException.class,()->service.registerUser("A","a@b.test",null,"Password123","different"));
        assertThrows(IllegalArgumentException.class,()->service.registerUser("A","a@b.test",null,"é".repeat(40),"é".repeat(40)));
        assertThrows(IllegalArgumentException.class,()->service.registerUser("A".repeat(121),"a@b.test",null,"Password123","Password123"));
        assertThrows(IllegalArgumentException.class,()->service.registerUser("A","a@b.test","1".repeat(31),"Password123","Password123"));
        verify(repository,never()).saveAndFlush(any());
    }
    @Test void duplicateEmailRejected() {
        when(repository.existsByEmail("a@b.test")).thenReturn(true);
        assertThrows(IllegalArgumentException.class,()->service.registerUser("A","a@b.test",null,"Password123","Password123"));
        verify(repository,never()).saveAndFlush(any());
    }
    @Test void editUsesAuthenticatedUserAndPreservesRoleAndHash() {
        User u=user(100,"MEMBER");String hash=u.getPasswordHash();when(current.requireUser()).thenReturn(u);
        User saved=service.updateMyProfile("New Name","new@example.test",null);
        assertEquals(100L,saved.getUserId());assertEquals("MEMBER",saved.getRole());assertEquals(hash,saved.getPasswordHash());
    }
    @Test void cannotTakeAnotherUsersEmail() {
        User u=user(100,"MEMBER");when(current.requireUser()).thenReturn(u);
        when(repository.findByEmail("other@example.test")).thenReturn(Optional.of(user(101,"MEMBER")));
        assertThrows(IllegalArgumentException.class,()->service.updateMyProfile("New","other@example.test",null));
        assertEquals("member@example.test",u.getEmail());
    }
    @Test void passwordChangeRequiresOldPasswordAndConfirmation() {
        User u=user(100,"MEMBER");when(current.requireUser()).thenReturn(u);String before=u.getPasswordHash();
        assertThrows(IllegalArgumentException.class,()->service.changeMyPassword("wrong","New-password-123","New-password-123"));
        assertThrows(IllegalArgumentException.class,()->service.changeMyPassword("Old-password-123","New-password-123","mismatch"));
        assertEquals(before,u.getPasswordHash());
        service.changeMyPassword("Old-password-123","New-password-123","New-password-123");
        assertTrue(encoder.matches("New-password-123",u.getPasswordHash()));
        assertFalse(encoder.matches("Old-password-123",u.getPasswordHash()));
    }
    @Test void membersCannotListOrDeactivateUsers() {
        when(current.requireAdmin()).thenThrow(new AccessDeniedException("Admin required"));
        assertThrows(AccessDeniedException.class,()->service.getAllUsers());
        assertThrows(AccessDeniedException.class,()->service.setUserActive(101L,false));
        verify(repository,never()).saveAndFlush(any());
    }
    @Test void adminCanDeactivateMembersButNotSelfOrOtherAdmins() {
        when(current.requireAdmin()).thenReturn(user(100,"ADMIN"));User target=user(101,"MEMBER");
        when(repository.findById(101L)).thenReturn(Optional.of(target));
        service.setUserActive(101L,false);assertFalse(target.isActive());
        service.setUserActive(101L,true);assertTrue(target.isActive());
        assertThrows(IllegalArgumentException.class,()->service.setUserActive(100L,false));
        when(repository.findById(102L)).thenReturn(Optional.of(user(102,"ADMIN")));
        assertThrows(IllegalArgumentException.class,()->service.setUserActive(102L,false));
    }
}
