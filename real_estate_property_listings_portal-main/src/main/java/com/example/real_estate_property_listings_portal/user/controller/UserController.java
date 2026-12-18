package com.example.real_estate_property_listings_portal.user.controller;
import com.example.real_estate_property_listings_portal.user.service.UserService;
import jakarta.servlet.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }
    @GetMapping("/register") public String register() { return "user/register"; }
    @GetMapping("/login") public String login() { return "user/login"; }
    @PostMapping("/register") public String register(
            @RequestParam("name") String name, @RequestParam("email") String email,
            @RequestParam(value="phone", required=false) String phone,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmation, Model model, RedirectAttributes flash) {
        try {
            service.registerUser(name, email, phone, password, confirmation);
            flash.addFlashAttribute("successMessage", "Account created. Please sign in.");
            return "redirect:/users/login";
        } catch (IllegalArgumentException | DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", message(ex));
            model.addAttribute("name", name); model.addAttribute("email", email); model.addAttribute("phone", phone);
            return "user/register";
        }
    }
    @GetMapping("/profile") public String profile(Model model) {
        model.addAttribute("user", service.getMyProfile()); return "user/profile";
    }
    @GetMapping("/profile/edit") public String edit(Model model) {
        var user = service.getMyProfile();
        model.addAttribute("name", user.getName()); model.addAttribute("email", user.getEmail());
        model.addAttribute("phone", user.getPhone()); return "user/edit-profile";
    }
    @PostMapping("/profile/edit") public String edit(
            @RequestParam("name") String name, @RequestParam("email") String email,
            @RequestParam(value="phone", required=false) String phone, Model model, RedirectAttributes flash) {
        try {
            service.updateMyProfile(name, email, phone);
            flash.addFlashAttribute("successMessage", "Profile updated. Use your updated email next time you sign in.");
            return "redirect:/users/profile";
        } catch (IllegalArgumentException | DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", message(ex));
            model.addAttribute("name", name); model.addAttribute("email", email); model.addAttribute("phone", phone);
            return "user/edit-profile";
        }
    }
    @GetMapping("/change-password") public String password() { return "user/change-password"; }
    @PostMapping("/change-password") public String password(
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmation,
            HttpServletRequest request, HttpServletResponse response, Authentication authentication, Model model) {
        try {
            service.changeMyPassword(currentPassword, newPassword, confirmation);
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            return "redirect:/users/login?passwordChanged";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage()); return "user/change-password";
        }
    }
    @GetMapping("/admin") public String users(Model model) {
        model.addAttribute("users", service.getAllUsers());
        model.addAttribute("currentUserId", service.getMyProfile().getUserId());
        return "user/user-list";
    }
    @PostMapping("/admin/{id}/status") public String status(@PathVariable("id") Long id,
            @RequestParam("active") boolean active, RedirectAttributes flash) {
        try {
            service.setUserActive(id, active);
            flash.addFlashAttribute("successMessage", active ? "Account reactivated." : "Account deactivated.");
        } catch (IllegalArgumentException ex) { flash.addFlashAttribute("errorMessage", ex.getMessage()); }
        return "redirect:/users/admin";
    }
    private String message(Exception ex) {
        // Database uniqueness remains authoritative if simultaneous requests race.
        return ex instanceof DataIntegrityViolationException
            ? "Unable to save these details. The email may already be registered. Please check and try again."
            : ex.getMessage();
    }
}
