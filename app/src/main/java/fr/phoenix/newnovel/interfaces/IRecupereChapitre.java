package fr.phoenix.newnovel.interfaces;

import fr.phoenix.newnovel.objet.Chapitre;

/**
 * pour les class qui veulent se faire appelé une fois que des chapitres ont été récupérés
 */
public interface IRecupereChapitre {
    void chapitreRecupere(Chapitre chapitre);
}
