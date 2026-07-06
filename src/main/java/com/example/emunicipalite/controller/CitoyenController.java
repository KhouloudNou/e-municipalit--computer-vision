package com.example.emunicipalite.controller;

import com.example.emunicipalite.dto.CitoyenDashboardDTo;
import com.example.emunicipalite.entites.Citoyen;
import com.example.emunicipalite.entites.ServiceMuni;
import com.example.emunicipalite.service.IServiceCitoyen;
import com.example.emunicipalite.service.IServiceServiceMuni;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@AllArgsConstructor
public class CitoyenController {

    private final IServiceCitoyen iServiceCitoyen;
    private final IServiceServiceMuni iServiceServiceMuni;

    private Citoyen getOrCreateCitoyen(OAuth2User oAuth2User) {
        String email = oAuth2User.getAttribute("email");

        if (!iServiceCitoyen.existsByEmail(email)) {
            Citoyen newCitoyen = new Citoyen();
            newCitoyen.setEmail(email);
            newCitoyen.setNom(oAuth2User.getAttribute("given_name") != null
                    ? oAuth2User.getAttribute("given_name")
                    : oAuth2User.getAttribute("name"));

            iServiceCitoyen.save(newCitoyen);
        }

        return iServiceCitoyen.findByEmail(email);
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal OAuth2User oAuth2User, Model model) {
        if (oAuth2User == null) return "redirect:/";

        Citoyen currentCitoyen = getOrCreateCitoyen(oAuth2User);
        CitoyenDashboardDTo dto = iServiceCitoyen.getDashboardStats(currentCitoyen.getEmail());

        model.addAttribute("citoyen", dto);
        model.addAttribute("nbDemandes", dto.getNbDemandes());
        model.addAttribute("nbAbonnements", dto.getNbAbonnements());
        model.addAttribute("nbDocsPrets", dto.getNbDocsPrets());

        return "citoyen/dashboard";
    }

    @GetMapping("/services")
    public String showAvailableServices(
            @AuthenticationPrincipal OAuth2User oAuth2User,
            Model model,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "6") int size) {

        if (oAuth2User == null) return "redirect:/";

        Citoyen currentCitoyen = getOrCreateCitoyen(oAuth2User);

        Page<ServiceMuni> pageServices = iServiceServiceMuni.getAvailableServicesForCitoyen(
                currentCitoyen.getId(), keyword, page, size
        );

        model.addAttribute("availableServices", pageServices.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalPages", pageServices.getTotalPages());
        model.addAttribute("pages", new int[pageServices.getTotalPages()]);

        return "citoyen/services-list";
    }

    @PostMapping("/services/subscribe-more")
    public String subscribeMore(@RequestParam(required = false) List<Long> serviceIds,
                                @AuthenticationPrincipal OAuth2User oAuth2User) {
        if (oAuth2User == null) return "redirect:/";

        Citoyen currentCitoyen = getOrCreateCitoyen(oAuth2User);

        if (serviceIds != null && !serviceIds.isEmpty()) {
            iServiceCitoyen.ajouterAbonnements(currentCitoyen.getId(), serviceIds);
        }

        return "redirect:/dashboard";
    }
}