package fr.phoenix.newnovel.objet;

import androidx.annotation.NonNull;

public class Chapitre {
    private final String titre;
    private final String lien;
    private final int numero;
    private final Novel novel;
    private CharSequence texteChapitre;

    public Chapitre(String titre, String lien, int numero, Novel novel) {
        this.titre = titre;
        this.lien = lien;
        this.numero = numero;
        this.novel = novel;
    }

    public String getTitre() {
        return titre;
    }

    public String getLien() {
        return lien;
    }

    public int getNumero() {
        return numero;
    }

    public Novel getNovel() {
        return novel;
    }

    public CharSequence getTexteChapitre() {
        return texteChapitre;
    }

    public void setTexteChapitre(CharSequence texteChapitre) {
        this.texteChapitre = texteChapitre;
    }

    @NonNull
    @Override
    public String toString() {
        return titre + " (" + novel.getNom() + ")";
    }
}
