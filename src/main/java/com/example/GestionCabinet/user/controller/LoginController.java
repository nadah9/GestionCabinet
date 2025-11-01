package com.example.GestionCabinet.user.controller;

import com.example.GestionCabinet.user.dto.UserDto;
import com.example.GestionCabinet.user.model.AppUser;
import com.example.GestionCabinet.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    @RequestMapping("/login")
    public String loginForm(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password.");
        }
        return "login";  // Assure-toi que tu as une vue 'login.html'
    }

    @GetMapping("/signup")
    public String registrationForm(@RequestParam(value = "success", required = false) String success, Model model) {
        UserDto user = new UserDto();
        model.addAttribute("user", user);
        if (success != null) {
            model.addAttribute("success", true);
        }
        return "registration";  // Assurez-vous que la vue 'registration.html' existe bien
    }

    @PostMapping("/signup")
    public String registration(@Valid @ModelAttribute("user") UserDto userDto, BindingResult result, Model model) {
        try {
            System.out.println("Processing registration for user: " + userDto.getEmail());

            AppUser existingUser = userService.findUserByEmail(userDto.getEmail());
            if (existingUser != null) {
                result.rejectValue("email", null, "User already registered !!!");
                System.out.println("Email already exists: " + userDto.getEmail());
            }

            if (result.hasErrors()) {
                model.addAttribute("user", userDto);
                System.out.println("Form has errors. Returning to registration page.");
                return "registration";  // Retourne au formulaire d'inscription si erreurs
            }

            userService.saveUser(userDto);
            System.out.println("User registered successfully with email: " + userDto.getEmail());
            return "redirect:/signup?success";  // Redirige vers une page de succès après l'inscription
        } catch (Exception e) {
            System.err.println("Error during registration process: " + e.getMessage());
            e.printStackTrace();
            return "registration";  // Retourne au formulaire d'inscription en cas d'erreur
        }
    }
}
