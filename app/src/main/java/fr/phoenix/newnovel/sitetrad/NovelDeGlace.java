package fr.phoenix.newnovel.sitetrad;

import android.text.Html;
import android.text.Spanned;
import android.util.Log;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import fr.phoenix.newnovel.activity.ListNovelActivity;
import fr.phoenix.newnovel.activity.NovelActivity;
import fr.phoenix.newnovel.interfaces.IRecupereChapitre;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.objet.SiteTrad;

public class NovelDeGlace extends SiteTrad {
    private static final String TAG = "NovelDeGlace";

    public NovelDeGlace() {
        super("Novel de Glace", "https://noveldeglace.com", "Chargement\nLe chargement des novels venant de ce site est possiblement très long (jusqu'à 40s)");
    }

    @Override
    public void recupererListNovels(ListNovelActivity activity){
        new Thread(() -> {
            try{
                List<Novel> listNovel = new ArrayList<>();

                Document doc = Jsoup.connect("https://noveldeglace.com/roman/")
                        .userAgent("Mozilla/5.0")
                        .get();

                Elements items = doc.select("article");

                for (Element item : items) {
                    // 1. Le titre et le lien sont dans .entry-title a
                    Element linkElement = item.select(".entry-title a").first();
                    if (linkElement == null) continue;

                    String nom = linkElement.text();
                    String lien = linkElement.attr("abs:href");

                    // 2. L'image est dans la balise <img> de l'article
                    // On vérifie 'data-lazy-src' car le site utilise souvent un plugin de cache/lazyload
                    Element imgTag = item.select("img").first();
                    String image = "";
                    if (imgTag != null) {
                        if (imgTag.hasAttr("data-lazy-src")) {
                            image = imgTag.attr("abs:data-lazy-src");
                        } else {
                            image = imgTag.attr("abs:src");
                        }
                    }

                    // 3. Ajout à la liste (en gardant ta structure d'objet Novel)
                    // Note : Remplace 'ListSiteTrad.NOVEL_DE_GLACE' par ton enum correspondant
                    listNovel.add(new Novel(nom, lien, this, image));
                }

                activity.addNovelToList(listNovel);
            } catch (IOException e) {
                Log.e(TAG, "Erreur lors de la récupération des novels", e);
            }
            activity.finChargement();
        }).start();
    }

    @Override
    public void recupererNovel(NovelActivity activity, Novel novel) {
        new Thread(() -> {
            try {
                Document doc = Jsoup.connect(novel.getLien())
                        .userAgent("Mozilla/5.0")
                        .timeout(100000)
                        .get();

                String classification = doc.select("span[class^=classification]").text();
                novel.setClassification(classification);

                String statutParution = null;
                Element rythmeElement = doc.select("strong:contains(Rythme de sortie :)").first();
                if (rythmeElement != null && rythmeElement.parent() != null) {
                    statutParution = rythmeElement.parent().ownText().trim();
                }

                //s'il y a un rythme de sortir, l'afficher, sinon récupérer le statut du novel
                if (statutParution != null){
                    novel.setStatutParution(statutParution);
                }
                else {
                    statutParution = doc.select("[class^=type etat] span").text();
                    novel.setStatutParution(statutParution);
                }

                String synopsis = doc.select("div.su-tabs-pane[data-title=Synopsis] .content").text();
                novel.setSynopsis(synopsis);

                Elements chapitresElements = doc.select("li.chpt");
                List<Chapitre> listeChapitres = new ArrayList<>();
                int i = 1;

                for (Element chap : chapitresElements) {
                    //pour ne récupérer que le chapitreOuvert entier et pas les parties
                    Element elementIntermediaire = chap.select("a").first();
                    if (elementIntermediaire == null) continue;

                    String nomChapitre = elementIntermediaire.text();
                    String lienChapitre = elementIntermediaire.attr("abs:href");

                    if (!nomChapitre.isEmpty() && !lienChapitre.isEmpty()){
                        listeChapitres.add(new Chapitre(nomChapitre, lienChapitre, i, novel));
                    }
                    i++;
                }
                novel.setChapitres(listeChapitres);

                activity.chapitreAjoutes(listeChapitres, true);
            } catch (IOException e) {
                Log.e(TAG, "Erreur lors de la récupération du novel", e);
                activity.erreurRecuperationNovel();
            }
        }).start();
    }

    @Override
    public void recupererChapitreInThread(IRecupereChapitre retour, Chapitre chapitre) {
        try {
            Document doc = Jsoup.connect(chapitre.getLien())
                    .userAgent("Mozilla/5.0")
                    .get();

            Element contentArea = doc.select("div.entry-content-chapitre").first();

            if (contentArea != null) {
                // NETTOYAGE : Supprimer les éléments inutiles (boutons de partage, pubs, scripts)
                contentArea.select(".sharedaddy").remove(); // Enlève les boutons de partage
                contentArea.select("script").remove();      // Enlève les scripts
                contentArea.select(".mistape_caption").remove(); // Enlève les signalements d'erreurs
                contentArea.select("h2").remove();
                contentArea.select("img").remove();
                contentArea.select(".index").remove();

                // On récupère le HTML propre
                String htmlBrut = contentArea.html();

                // 3. Application avec Html.fromHtml (sans conversion String brute)
                Spanned spannedText = Html.fromHtml(htmlBrut, Html.FROM_HTML_MODE_LEGACY);

                // Mise à jour de l'objet chapitre
                chapitre.setTexteChapitre(spannedText); // On passe l'objet Spanned directement
            }

            retour.chapitreRecupere(chapitre);
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la récupération du chapitre", e);
        }
    }
}
