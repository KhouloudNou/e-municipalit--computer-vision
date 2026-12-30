
package com.example.emunicipalite.controller;

import com.example.emunicipalite.entites.Citoyen;
import com.example.emunicipalite.service.IServiceCitoyen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final IServiceCitoyen citoyenService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("citoyen", new Citoyen());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerCitoyen(
            @ModelAttribute("citoyen") Citoyen citoyen,
            RedirectAttributes redirectAttributes) {

        if (citoyenService.existsByEmail(citoyen.getEmail())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Cet email est déjà utilisé."
            );
            return "redirect:/register";
        }

        citoyenService.save(citoyen);

        redirectAttributes.addFlashAttribute(
                "success", "Inscription réussie ! Connectez-vous."
        );

        return "redirect:/login";
    }
}
