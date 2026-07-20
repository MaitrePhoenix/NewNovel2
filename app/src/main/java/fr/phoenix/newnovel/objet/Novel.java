package fr.phoenix.newnovel.objet;

import androidx.annotation.NonNull;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class Novel {
    private final String nom;
    private final String lien;
    //pour si jamais le lien de la page du novel est différent de son lien pour récupérer les chapitres (comme c'est le cas pour NovelFrance)
    private String lienFonctionnel;
    private final SiteTrad siteTrad;
    private final String imageLien;
    public byte[] imageData;
    private String synopsis;
    private String classification;
    private String statutParution;

    /**
     * liste des chapitres de ce novel ordonnée par numéro
     */
    @JsonIgnore
    private List<Chapitre> chapitres = new ArrayList<>();

    @JsonCreator
    public Novel(@JsonProperty("nom") String nom,
                 @JsonProperty("lien") String lien,
                 @JsonProperty("siteTrad") SiteTrad siteTrad,
                 @JsonProperty("imageLien") String imageLien) {
        this.nom = nom;
        this.lien = lien;
        this.siteTrad = siteTrad;
        this.imageLien = imageLien;
    }

    public String getNom() {
        return nom;
    }

    public String getLien() {
        return lien;
    }


    public SiteTrad getSiteTrad() {
        return siteTrad;
    }

    public String getImageLien() {
        return imageLien;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getStatutParution() {
        return statutParution;
    }

    public void setStatutParution(String statutParution) {
        this.statutParution = statutParution;
    }

    public List<Chapitre> getChapitres() {
        return chapitres;
    }

    public Chapitre getChapitre(int numero) {
        for (Chapitre chapitre : chapitres) {
            if (chapitre.getNumero() == numero) {
                return chapitre;
            }
        }
        return null;
    }

    //retourne le premier chapitre de la liste
    public Chapitre getFirstChapitre() {
        return chapitres.get(0);
    }


    //retourne le dernier chapitre de la liste
    public Chapitre getLastChapitre() {
        return chapitres.get(chapitres.size() - 1);
    }

    public void setChapitres(List<Chapitre> chapitres) {
        this.chapitres = chapitres;
    }

    public void ajouterChapitres(List<Chapitre> nouveauxChapitres) {
        this.chapitres.addAll(nouveauxChapitres);
    }

    public void clearChapitres() {
        this.chapitres.clear();
    }

    public String getLienFonctionnel() {
        return lienFonctionnel;
    }

    public void setLienFonctionnel(String lienFonctionnel) {
        this.lienFonctionnel = lienFonctionnel;
    }

    @NonNull
    @Override
    public String toString() {
        return nom + " (" + siteTrad.getNom() + ")";
    }
}
