package fr.phoenix.newnovel.objet;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

import fr.phoenix.newnovel.interfaces.ISiteTradGetter;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.CLASS,          // Utilise le nom complet de la classe (ex: fr.phoenix...Chireads)
        include = JsonTypeInfo.As.PROPERTY,
        property = "@class"                   // Nom du champ qui sera ajouté dans le JSON
)
public abstract class SiteTrad implements ISiteTradGetter {
    private final String nom;
    private final String lien;

    /**
     * utilisé pour afficher un texte personnalisé lors du chargement des novels de ce site, utile pour indiquer des temps de chargement
     * anormalement long, nottament pour Novel de Glace
     */
    private String texteChargement = "Chargement";

    public SiteTrad(String nom, String lien) {
        this.nom = nom;
        this.lien = lien;
    }

    public SiteTrad(String nom, String lien, String texteChargement){
        this.nom = nom;
        this.lien = lien;
        this.texteChargement = texteChargement;
    }

    public String getNom() {
        return nom;
    }

    public String getLien() {
        return lien;
    }

    public String getTexteChargement() {
        return texteChargement;
    }
}
