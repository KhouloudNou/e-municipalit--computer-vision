package com.example.emunicipalite.controller;

import com.example.emunicipalite.dto.CitoyenDashboardDTo;
import com.example.emunicipalite.entites.Citoyen;
import com.example.emunicipalite.entites.ServiceMuni;
import com.example.emunicipalite.service.IServiceCitoyen;
import com.example.emunicipalite.service.IServiceServiceMuni;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@AllArgsConstructor
public class CitoyenController {

    private final IServiceCitoyen iServiceCitoyen;
    private final IServiceServiceMuni iServiceServiceMuni;

    private Citoyen getCitoyen(Principal principal) {
        return iServiceCitoyen.findByEmail(principal.getName());
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        Citoyen currentCitoyen = getCitoyen(principal);
        CitoyenDashboardDTo dto = iServiceCitoyen.getDashboardStats(currentCitoyen.getEmail());

        model.addAttribute("citoyen", dto);
        model.addAttribute("nbDemandes", dto.getNbDemandes());
        model.addAttribute("nbAbonnements", dto.getNbAbonnements());
        model.addAttribute("nbDocsPrets", dto.getNbDocsPrets());

        return "citoyen/dashboard";
    }

    @GetMapping("/services")
    public String showAvailableServices(
            Principal principal,
            Model model,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "6") int size) {

        if (principal == null) return "redirect:/login";

        Citoyen currentCitoyen = getCitoyen(principal);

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
                                Principal principal) {
        if (principal == null) return "redirect:/login";

        Citoyen currentCitoyen = getCitoyen(principal);

        if (serviceIds != null && !serviceIds.isEmpty()) {
            iServiceCitoyen.ajouterAbonnements(currentCitoyen.getId(), serviceIds);
        }

        return "redirect:/dashboard";
    }
}