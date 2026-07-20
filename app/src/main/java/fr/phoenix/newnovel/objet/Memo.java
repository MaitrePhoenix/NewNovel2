package fr.phoenix.newnovel.objet;

import java.util.UUID;

public class Memo {
    private final String id;
    private String nom;
    private String description;
    private int position;

    public Memo(String nom, String description, int position) {
        this.id = UUID.randomUUID().toString();
        this.nom = nom;
        this.description = description;
        this.position = position;
    }

    public Memo(String id, String nom, String description, int position) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.position = position;
    }

    /**
     * Vérifie si le mémo est complètement vide (aucun texte saisi).
     */
    public boolean isEmpty() {
        boolean nomVide = (nom == null || nom.trim().isEmpty());
        boolean descVide = (description == null || description.trim().isEmpty());
        return nomVide && descVide;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }
}