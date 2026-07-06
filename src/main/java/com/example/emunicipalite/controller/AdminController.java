package com.example.emunicipalite.controller;

import com.example.emunicipalite.dto.AdminDashboardDTO;
import com.example.emunicipalite.service.IDemandeService;
import lombok.AllArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@AllArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final IDemandeService demandeService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        AdminDashboardDTO stats = demandeService.getAdminDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("lastDemandes", demandeService.getLastFiveDemandes());
        return "admin/dashboard";
    }
}