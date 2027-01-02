package model;

public class Souscription {
    private final int id;
    private final String adherent, type, dateDebut, dateFin, prix, statut;

    public Souscription(int id, String adherent, String type,
            String dateDebut, String dateFin, String prix, String statut) {
        this.id = id;
        this.adherent = adherent;
        this.type = type;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.prix = prix;
        this.statut = statut;
    }

    public int getId() { return id; }
    public String getReference() { return "ABN-" + id; }
    public String getAdherent() { return adherent; }
    public String getType() { return type; }
    public String getDateDebut() { return dateDebut; }
    public String getDateFin() { return dateFin; }
    public String getPrix() { return prix; }
    public String getStatut() { return statut; }
}