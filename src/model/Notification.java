
package model;

import java.time.LocalDateTime;

public class Notification {

    private int id;
    private String eventKey;
    private String type;
    private String titre;
    private String message;
    private String referenceType;
    private int referenceId;
    private LocalDateTime dateCreation;
    private boolean lu;
    private boolean archive;

    public Notification(
            int id,
            String eventKey,
            String type,
            String titre,
            String message,
            String referenceType,
            int referenceId,
            LocalDateTime dateCreation,
            boolean lu,
            boolean archive) {

        this.id = id;
        this.eventKey = eventKey;
        this.type = type;
        this.titre = titre;
        this.message = message;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.dateCreation = dateCreation;
        this.lu = lu;
        this.archive = archive;
    }

    public int getId() {
        return id;
    }

    public String getEventKey() {
        return eventKey;
    }

    public String getType() {
        return type;
    }

    public String getTitre() {
        return titre;
    }

    public String getMessage() {
        return message;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public int getReferenceId() {
        return referenceId;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public boolean isLu() {
        return lu;
    }

    public boolean isArchive() {
        return archive;
    }

    public void setLu(boolean lu) {
        this.lu = lu;
    }

    public void setArchive(boolean archive) {
        this.archive = archive;
    }
}
