package com.example.emunicipalite.repository;

import com.example.emunicipalite.entites.Citoyen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CitoyenRepository extends JpaRepository<Citoyen, Long> {
    Optional<Citoyen> findByEmail(String email);
    boolean existsByEmail(String email);
    @Query("SELECT DISTINCT c FROM Citoyen c LEFT JOIN FETCH c.servicesAbonnes WHERE c.id = :id")
    Optional<Citoyen> findByIdWithServices(@Param("id") Long id);
}
