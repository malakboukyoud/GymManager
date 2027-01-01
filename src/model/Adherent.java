package model;

import java.time.LocalDate;

public record Adherent(int id, String nom, String prenom, String telephone, String email,
                       String adresse, LocalDate naissance, String statut, String notes) {
}