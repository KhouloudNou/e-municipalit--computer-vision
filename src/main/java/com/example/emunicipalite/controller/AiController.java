package com.example.emunicipalite.controller;

import com.example.emunicipalite.service.MunicipalityAssistant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/bot")
@CrossOrigin("*")
@AllArgsConstructor
public class AiController {

    private final MunicipalityAssistant municipalityAssistant;
    private static final String DOCS_DIR = "generated-docs/";


    @GetMapping("/page")
    public String afficherChatPage() {
        return "citoyen/chatbot";
    }


    @PostMapping("/chat")
    @ResponseBody
    public ResponseEntity<Map<String, String>> chatAvecBaladiya(@RequestBody Map<String, String> payload,
                                                                @AuthenticationPrincipal OidcUser oidcUser) {
        String question = payload.get("question");
        if (question == null || question.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "La question ne peut pas être vide"));
        }

        String citoyenId = "anonymous_user";
        if (oidcUser != null) {
            citoyenId = oidcUser.getEmail() != null ? oidcUser.getEmail() : oidcUser.getClaimAsString("email");
        }

        try {

            String contextualQuestion = String.format("[Citoyen connecté: %s] %s", citoyenId, question);


            String reponseIA = municipalityAssistant.chat(citoyenId, contextualQuestion);


            reponseIA = convertirLiensMarkdown(reponseIA);

            return ResponseEntity.ok(Map.of("response", reponseIA));

        } catch (Exception e) {
            log.error("Erreur lors du chat AI pour l'utilisateur {}: {}", citoyenId, e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Désolé, une erreur est survenue."));
        }
    }


    @GetMapping("/download/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> telechargerDocument(@PathVariable String filename) {
        try {
            // Sécurité contre les attaques de type Path Traversal (eviter les ../ dans l'URL)
            if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                return ResponseEntity.badRequest().build();
            }

            Path path = Paths.get(DOCS_DIR).resolve(filename).normalize();
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                log.warn("Tentative de téléchargement d'un fichier inexistant ou illisible: {}", filename);
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            log.error("Erreur lors du téléchargement du fichier {}: {}", filename, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }


    private String convertirLiensMarkdown(String texte) {
        if (texte == null) return "";
        return texte.replaceAll(
                "\\[([^\\]]+)\\]\\(\\s*(/bot/download/[^)]+)\\s*\\)",
                "<br><a href=\"$2\" target=\"_blank\" class=\"btn btn-sm btn-primary mt-2\">" +
                        "<i class=\"bi bi-download me-1\"></i>$1</a>"
        );
    }
}