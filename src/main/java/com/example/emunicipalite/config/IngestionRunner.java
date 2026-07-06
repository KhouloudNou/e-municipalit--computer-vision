package com.example.emunicipalite.config;

import com.example.emunicipalite.entites.ServiceMuni;
import com.example.emunicipalite.repository.ServiceMuniRepository;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class IngestionRunner {

    private final ServiceMuniRepository repo;
    private final EmbeddingStore<TextSegment> store;
    private final EmbeddingModel embeddingModel;

    @PostConstruct
    public void ingest() {
        try {
            List<ServiceMuni> services = repo.findAll();
            for (ServiceMuni s : services) {
                String content = "Service: " + s.getNom()
                        + " | Description: " + s.getDescription()
                        + " | Frais: " + (s.getFrais() != null ? s.getFrais() : 0.0) + " DT"
                        + " | Documents requis: " + (s.getDocumentsRequis() != null ? s.getDocumentsRequis() : "Aucun");

                TextSegment segment = TextSegment.from(content, Metadata.from("serviceId", String.valueOf(s.getId())));
                var embedding = embeddingModel.embed(segment).content();
                store.add(embedding, segment);
            }
            log.info("LangChain4j: Ingestion LOCAL effectuée avec succès !");
        } catch (Exception e) {
            log.error("LangChain4j: Erreur lors de l'ingestion : {}", e.getMessage());
        }
    }
}