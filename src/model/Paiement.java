package model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un record = une classe courte : constructeur et getters automatiques
public record Paiement(int id, int souscriptionId, String adherent,
                       LocalDate date, BigDecimal montant, String mode, String statut) {
}