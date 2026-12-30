
package com.example.emunicipalite.security;

import com.example.emunicipalite.entites.Admin;
import com.example.emunicipalite.entites.Citoyen;
import com.example.emunicipalite.repository.AdminRepository;
import com.example.emunicipalite.repository.CitoyenRepository;

import lombok.AllArgsConstructor;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final CitoyenRepository citoyenRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // 1. Chercher d'abord un Admin
        Admin admin = adminRepository.findByEmail(email).orElse(null);

        if (admin != null) {
            String role = admin.getRole();

            if (role == null || role.isBlank()) {
                throw new UsernameNotFoundException("Role admin manquant");
            }

            // hasRole("ADMIN") attend ROLE_ADMIN
            if (!role.startsWith("ROLE_")) {
                role = "ROLE_" + role;
            }

            return new User(
                    admin.getEmail(),
                    admin.getPassword(),
                    List.of(new SimpleGrantedAuthority(role))
            );
        }

        // 2. Sinon, chercher un Citoyen
        Citoyen citoyen = citoyenRepository.findByEmail(email).orElse(null);

        if (citoyen != null) {
            return new User(
                    citoyen.getEmail(),
                    citoyen.getPassword(),
                    List.of(new SimpleGrantedAuthority("ROLE_CITOYEN"))
            );
        }

        throw new UsernameNotFoundException(
                "Utilisateur introuvable avec email : " + email
        );
    }
}
