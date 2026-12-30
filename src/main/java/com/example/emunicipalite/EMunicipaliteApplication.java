package com.example.emunicipalite;

import com.example.emunicipalite.entites.Admin;
import com.example.emunicipalite.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class EMunicipaliteApplication {

    public static void main(String[] args) {
        SpringApplication.run(EMunicipaliteApplication.class, args);
    }

    @Bean
    CommandLineRunner initAdmin(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            String email = "admin@emunicipalite.com";

            if (!adminRepository.existsByEmail(email)) {
                Admin admin = new Admin();

                admin.setEmail(email);
                admin.setPassword(passwordEncoder.encode("Admin123456"));
                admin.setRole("ADMIN");

                adminRepository.save(admin);

                System.out.println("Admin créé avec succès !");
            } else {
                System.out.println("Admin existe déjà !");
            }
        };
    }
}