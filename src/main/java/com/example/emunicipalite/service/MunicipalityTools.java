package com.example.emunicipalite.service;

import com.example.emunicipalite.entites.Citoyen;
import com.example.emunicipalite.entites.Demande;
import com.example.emunicipalite.entites.ServiceMuni;
import com.example.emunicipalite.repository.CitoyenRepository;
import com.example.emunicipalite.repository.DemandeRepository;
import com.example.emunicipalite.repository.ServiceMuniRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import dev.langchain4j.agent.tool.Tool;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@AllArgsConstructor
public class MunicipalityTools {

    private final ServiceMuniRepository serviceRepository;
    private final DemandeRepository demandeRepository;
    private final CitoyenRepository citoyenRepository;

    @Tool("Chercher en profondeur les détails d'un service municipal par son nom")
    public String chercherDetailsService(String nomService) {
        List<ServiceMuni> services = serviceRepository.findByNomContainingIgnoreCase(nomService);
        if (services != null && !services.isEmpty()) {
            ServiceMuni s = services.get(0);
            return String.format("Service: %s | Frais: %.2f DT | Documents requis: %s | Description: %s",
                    s.getNom(),
                    s.getFrais() != null ? s.getFrais() : 0.0,
                    s.getDocumentsRequis() != null ? s.getDocumentsRequis() : "Aucun",
                    s.getDescription() != null ? s.getDescription() : "Pas de description");
        }
        return "Aucun service municipal trouvé portant ce nom.";
    }

    @Tool("Créer une demande officielle pour un citoyen et générer le PDF correspondant. " +
            "Utiliser quand toutes les infos sont réunies: identifiant du citoyen connecté, " +
            "adresse, description de la demande, et nom du service concerné.")
    public String creerDemandeEtGenererPdf(String citoyenIdentifiant, String adresse,
                                           String description, String nomService) {
        try {

            List<ServiceMuni> services = serviceRepository.findByNomContainingIgnoreCase(nomService);
            if (services.isEmpty()) {
                return "Erreur: service '" + nomService + "' introuvable.";
            }
            ServiceMuni service = services.get(0);


            Optional<Citoyen> citoyenOpt = citoyenRepository.findByEmail(citoyenIdentifiant);
            if (citoyenOpt.isEmpty()) {
                return "Erreur: citoyen introuvable.";
            }
            Citoyen citoyen = citoyenOpt.get();


            Demande demande = Demande.builder()
                    .adresse(adresse)
                    .description(description)
                    .dateCreation(LocalDateTime.now())
                    .statut("En attente")
                    .citoyen(citoyen)
                    .service(service)
                    .build();

            demande = demandeRepository.save(demande); // save bech na5dou l'ID


            String dossier = "generated-docs/";
            new File(dossier).mkdirs();
            String nomFichier = "demande_" + demande.getId() + "_" + UUID.randomUUID().toString().substring(0, 6) + ".pdf";
            String cheminComplet = dossier + nomFichier;

            PdfDocument pdfDoc = new PdfDocument(new PdfWriter(cheminComplet));
            Document document = new Document(pdfDoc);

            document.add(new Paragraph("RÉPUBLIQUE TUNISIENNE").setBold().setFontSize(14));
            document.add(new Paragraph("Municipalité - Demande N° " + demande.getId()).setFontSize(12));
            document.add(new Paragraph("Date: " + demande.getDateCreation()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
            document.add(new Paragraph("\n"));

            Table table = new Table(UnitValue.createPercentArray(new float[]{1, 2}));
            table.setWidth(UnitValue.createPercentValue(100));
            table.addCell("Nom du citoyen");
            table.addCell(citoyen.getNom() );
            table.addCell("Adresse");
            table.addCell(adresse);
            table.addCell("Service demandé");
            table.addCell(service.getNom());
            table.addCell("Frais");
            table.addCell((service.getFrais() != null ? service.getFrais() : 0.0) + " DT");
            table.addCell("Documents requis");
            table.addCell(service.getDocumentsRequis() != null ? service.getDocumentsRequis() : "-");
            table.addCell("Description");
            table.addCell(description);
            table.addCell("Statut");
            table.addCell(demande.getStatut());
            document.add(table);

            document.add(new Paragraph("\n\nSignature du citoyen: ____________________"));
            document.close();

            demande.setDocumentPdf(nomFichier);
            demandeRepository.save(demande);

            return "Demande N°" + demande.getId() + " créée avec succès. " +
                    "Téléchargez votre document ici: /bot/download/" + nomFichier;

        } catch (Exception e) {
            return "Erreur lors de la création de la demande: " + e.getMessage();
        }
    }
}