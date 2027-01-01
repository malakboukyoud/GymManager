package model;

import java.math.BigDecimal;

public record SouscriptionReste(int id, String libelle, BigDecimal reste) {
    @Override
    public String toString() {
        return libelle + " (reste " + reste + " DH)";
    }
}
