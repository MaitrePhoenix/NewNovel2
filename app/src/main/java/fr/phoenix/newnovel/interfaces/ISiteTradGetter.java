package fr.phoenix.newnovel.interfaces;

import android.content.Context;

import fr.phoenix.newnovel.activity.ListNovelActivity;
import fr.phoenix.newnovel.activity.NovelActivity;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.storage.DownloadManager;

public interface ISiteTradGetter {

    /**
     * Récupère la liste des novels du site et les ajoute à la liste d'affichage
     * L'implémentation doit appeler la fonction addNovelToList de l'activité pour ajouter les novels trouvés
     * et appeler finChargement pour indiquer qu'il a récupéré tous les novels du site
     * @param activity activity qui appelle la fonction
     */
    void recupererListNovels(ListNovelActivity activity);

    /**
     * Récupère le novel et la liste de ses chapitres et l'affiche
     * A chaque fois que des chapitres sont récupérés, l'implémentation doit appeler la fonction chapitreRecupere de l'activité
     * pour ajouter les éléments récupérés à la vue
     * Une fois tous les chapitres récupérés, l'implémentation doit soit appeler la fonction novelRecupere, soit faire que son
     * dernier appel de la fonction chapitreRecupere ait true en parametre pour lastRecuperation
     *
     * @param activity activity qui appelle la fonction
     * @param novel novel à récupérer
     */
    void recupererNovel(NovelActivity activity, Novel novel);

    /**
     * Récupère le chapitre et l'affiche
     * L'implémentation doit appeler la fonction chapitreRecupere de l'activité pour ajouter les éléments récupérés à la vue
     *
     * @param retour class a appelé une fois que le chapitre a été récupéré
     * @param chapitre chapitre à récupérer
     */
    default void recupererChapitre(IRecupereChapitre retour, Chapitre chapitre){
        new Thread(() -> {
            recupererChapitreInThread(retour, chapitre);
        }).start();
    }

    /**
     * contient le code appelé par recupererChapitre et par downloadChapitrePourHorsLigne une fois qu'ils ont créé un thread
     * l'utilité est de permettre que pour le téléchargement pour la lecture hors ligne, les download soient pas chacun dans
     * un thread différent, pour un meilleur controle
     */
    void recupererChapitreInThread(IRecupereChapitre retour, Chapitre chapitre);

    default void downloadChapitrePourHorsLigne(Context context, Novel novel, int chapMin, int chapMax){
        new Thread(() -> {
            for (int i = chapMin; i <= chapMax; i++) {
                Chapitre chapitreADownload = novel.getChapitre(i);

                if (DownloadManager.isChapterDownloaded(context, chapitreADownload.getLien())) {
                    continue;
                }

                chapitreADownload.getNovel().getSiteTrad().recupererChapitreInThread(chapitre -> DownloadManager.saveDownloadedChapter(context, chapitre), chapitreADownload);
            }
        }).start();
    }
}
