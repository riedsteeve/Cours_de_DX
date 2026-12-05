package fr.epsi.donjon.marchand.controller;

import fr.epsi.donjon.marchand.dto.UtilisateurDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateur")
public class UtilisateurController {

    // Renvoie le nom et les rôles de l'utilisateur connecté (ex : ["MARCHAND"])
    @GetMapping
    public UtilisateurDto getUtilisateur(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                // On ne garde que les rôles (Spring ajoute aussi des autorités techniques)
                .filter(autorite -> autorite.startsWith("ROLE_"))
                .map(role -> role.replace("ROLE_", ""))
                .toList();

        return new UtilisateurDto(authentication.getName(), roles);
    }
}
