package com.agence.location.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Inscription d'un client : crée l'utilisateur (rôle CLIENT) et son profil client. */
public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 60) String username,
        @NotBlank @Size(min = 8, max = 100,
                message = "Le mot de passe doit contenir au moins 8 caractères") String password,
        @NotBlank @Email String email,
        @NotBlank String nom,
        @NotBlank String prenom,
        @Pattern(regexp = "^\\+?[0-9 ]{8,15}$", message = "Numéro de téléphone invalide") String telephone,
        @NotNull @Past LocalDate dateNaissance,
        @NotBlank @Size(max = 40) String numeroPermis,
        @NotNull @PastOrPresent LocalDate datePermis) {
}
