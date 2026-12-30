package com.example.emunicipalite.controller;

import com.example.emunicipalite.entites.Citoyen;
import com.example.emunicipalite.entites.Demande;
import com.example.emunicipalite.entites.ServiceMuni;
import com.example.emunicipalite.service.IDemandeService;
import com.example.emunicipalite.service.IServiceCitoyen;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@AllArgsConstructor
public class DemandeController {

    private final IDemandeService demandeService;
    private final IServiceCitoyen citoyenService;

    private Citoyen getCitoyen(Principal principal) {
        return citoyenService.findByEmail(principal.getName());
    }

    @GetMapping("/nouvelleDemande")
    public String showForm(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        Citoyen citoyen = getCitoyen(principal);
        Demande demande = new Demande();
        demande.setService(new ServiceMuni());
        model.addAttribute("demande", demande);
        model.addAttribute("mesServices", citoyenService.findById(citoyen.getId()).getServicesAbonnes());
        return "citoyen/form-demande";
    }

    @PostMapping("/saveDemande")
    public String save(@Valid @ModelAttribute("demande") Demande demande,
                       BindingResult bindingResult,
                       @RequestParam("imageFile") MultipartFile imageFile,
                       @RequestParam("pdfFile") MultipartFile pdfFile,
                       Principal principal, Model model) {

        if (principal == null) return "redirect:/login";
        Citoyen citoyen = getCitoyen(principal);

        if (bindingResult.hasErrors()) {
            model.addAttribute("mesServices",
                    citoyenService.findById(citoyen.getId()).getServicesAbonnes());
            return "citoyen/form-demande";
        }

        demande.setCitoyen(citoyen);
        if (demande.getId() == null) {
            demande.setDateCreation(LocalDateTime.now());
            demande.setStatut("En attente");
        }
        demandeService.save(demande, imageFile, pdfFile);
        return "redirect:/listeDemandes";
    }

    @GetMapping("/listeDemandes")
    public String listeDemandes(Principal principal, Model model,
                                @RequestParam(defaultValue = "") String keyword,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "5") int size) {

        if (principal == null) return "redirect:/login";
        Citoyen citoyen = getCitoyen(principal);
        Page<Demande> pageDemandes = demandeService.getDemandesByCitoyen(
                citoyen.getId(), keyword, PageRequest.of(page, size));

        model.addAttribute("demandes", pageDemandes.getContent());
        model.addAttribute("totalPages", pageDemandes.getTotalPages());
        model.addAttribute("currentPage", page);
        model.addAttribute("keyword", keyword);
        return "citoyen/Liste-demandes";
    }

    @GetMapping("/deleteDemande/{id}")
    public String delete(@PathVariable Long id, Principal principal) {
        if (principal == null) return "redirect:/login";
        Citoyen citoyen = getCitoyen(principal);
        Demande demande = demandeService.findById(id);
        // sécurité: ken sa7b el demande y9dar yfassakhha
        if (demande.getCitoyen().getId().equals(citoyen.getId())) {
            demandeService.delete(id);
        }
        return "redirect:/listeDemandes";
    }

    @GetMapping("/editDemande/{id}")
    public String editDemande(@PathVariable Long id, Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        Citoyen citoyen = getCitoyen(principal);
        Demande demande = demandeService.findById(id);
        if (!demande.getCitoyen().getId().equals(citoyen.getId())) {
            return "redirect:/listeDemandes";
        }
        model.addAttribute("demande", demande);
        model.addAttribute("mesServices",
                citoyenService.findById(citoyen.getId()).getServicesAbonnes());
        return "citoyen/form-demande";
    }

    @GetMapping("/mesResultats")
    public String mesResultats(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        Citoyen citoyen = getCitoyen(principal);
        model.addAttribute("resultats",
                demandeService.getResultatsParCitoyen(citoyen.getId()));
        return "citoyen/liste-resultats";
    }
}