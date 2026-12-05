package fr.epsi.donjon.marchand.dto;

import java.util.List;

public record UtilisateurDto(String username, List<String> roles) {
}
