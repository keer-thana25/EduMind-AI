package com.edumindai.controller;

import com.edumindai.dto.UserRegistrationDto;
import com.edumindai.exception.UsernameAlreadyExistsException;
import com.edumindai.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Landing page for all users.
     */
    @GetMapping("/")
    public String landingPage() {
        return "index"; // returns index.html
    }

    /**
     * Login page.
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // returns login.html
    }

    /**
     * Registration page.
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        // Add empty user DTO to model for form binding
        model.addAttribute("user", new UserRegistrationDto());
        return "register"; // returns register.html
    }

    /**
     * Handle user registration form submission.
     */
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto registrationDto,
                               BindingResult bindingResult,
                               Model model) {
        // Check for validation errors
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // Check if password and confirmPassword match
        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            model.addAttribute("error", "Passwords do not match");
            return "register";
        }

        // Attempt to register user
        try {
            userService.registerUser(registrationDto);
            return "redirect:/login?registered"; // successful registration, redirect to login
        } catch (UsernameAlreadyExistsException e) {
            model.addAttribute("error", e.getMessage());
            return "register"; // show error on registration page
        }
    }
}