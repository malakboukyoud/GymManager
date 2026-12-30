package model;

public class Souscription {

    private int id;
    private String reference;
    private String adherent;
    private String type;
    private String dateDebut;
    private String dateFin;
    private String prix;
    private String statut;

    public Souscription(int id, String adherent, String type,
                        String dateDebut, String dateFin,
                        String prix, String statut) {

        this.id = id;
        this.reference = "SUB-" + id;
        this.adherent = adherent;
        this.type = type;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.prix = prix;
        this.statut = statut;
    }

    public int getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getAdherent() {
        return adherent;
    }

    public String getType() {
        return type;
    }

    public String getDateDebut() {
        return dateDebut;
    }

    public String getDateFin() {
        return dateFin;
    }

    public String getPrix() {
        return prix;
    }

    public String getStatut() {
        return statut;
    }
}
