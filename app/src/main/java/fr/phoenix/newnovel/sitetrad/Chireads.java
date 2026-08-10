package fr.phoenix.newnovel.sitetrad;

import android.text.Html;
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

public class Chireads extends SiteTrad {
    private static final String TAG = "Chireads";

    public Chireads() {
        super("Chiread", "https://www.chireads.com/");
    }

    private static final List<String> LIST_URL_RECUP_NOVEL = List.of(
            "https://chireads.com/category/translatedtales/page/%d/",
            "https://chireads.com/category/original/page/%d/");

    @Override
    public void recupererListNovels(ListNovelActivity activity) {
        new Thread(() -> {
            for (String baseUrl : LIST_URL_RECUP_NOVEL) {
                int numPage = 1;
                List<Novel> listNovel = new ArrayList<>();

                do {
                    try {
                        String urlPage = String.format(baseUrl, numPage);
                        listNovel = recupNovelPourPage(urlPage);
                        numPage++;

                        // 3. Retourner sur le thread principal pour mettre à jour l'UI
                        List<Novel> finalListNovel = listNovel;

                        if (!finalListNovel.isEmpty()) {
                            activity.addNovelToList(finalListNovel);
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Erreur lors de la récupération des novels", e);
                    }

                } while (!listNovel.isEmpty());
            }
            activity.finChargement();
        }).start();
    }

    private List<Novel> recupNovelPourPage(String url) throws IOException {
        List<Novel> listNovel = new ArrayList<>();

        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .get();

        Elements items = doc.select(".news-list ul li");

        for (Element item : items) {
            String nom = item.select(".news-list-tit h2 a").text();
            String lien = item.select(".news-list-img a").attr("abs:href");
            String image = item.select(".news-list-img img").attr("abs:src");

            if (!nom.isEmpty() && !lien.isEmpty()) {
                listNovel.add(new Novel(nom, lien, this, image));
            }
        }

        return listNovel;
    }

    @Override
    public void recupererNovel(NovelActivity activity, Novel novel) {
        new Thread(() -> {
            try {
                Document doc = Jsoup.connect(novel.getLien())
                        .userAgent("Mozilla/5.0")
                        .get();

                // 1. Récupération du statut de parution
                // Le statut est maintenant dans une liste de définitions <dl class="refresh-detail-meta">
                Elements metaElements = doc.select("dl.refresh-detail-meta div");
                for (Element div : metaElements) {
                    Element dt = div.selectFirst("dt");
                    Element dd = div.selectFirst("dd");
                    if (dt != null && dd != null && dt.text().trim().equalsIgnoreCase("Statut de Parution")) {
                        novel.setStatutParution(dd.text().trim());
                        break;
                    }
                }

                // 2. Récupération du synopsis
                // Le synopsis est dans une div avec la classe 'refresh-detail-summary-content'
                Element elementSynopsis = doc.selectFirst("div.refresh-detail-summary-content");
                if (elementSynopsis != null) {
                    String synopsis = elementSynopsis.html();
                    // Remplacement des <br> et suppression des <p> pour conserver les sauts de ligne
                    synopsis = synopsis.replace("<br>", "\n")
                            .replace("<br />", "\n")
                            .replaceAll("(?i)<p[^>]*>", "")
                            .replaceAll("(?i)</p>", "\n")
                            .trim();
                    novel.setSynopsis(synopsis);
                }

                // 3. Récupération des Chapitres (Nom et Lien)
                // Les chapitres sont dans des balises <ul> avec la classe 'refresh-detail-chapter-list'
                Elements chapitresElements = doc.select("ul.refresh-detail-chapter-list li a");
                List<Chapitre> listeChapitres = new ArrayList<>();

                int index = 1;

                for (Element chap : chapitresElements) {
                    String nomChapitre = chap.attr("title").trim(); // Le title est souvent plus propre que le text()
                    if (nomChapitre.isEmpty()) {
                        nomChapitre = chap.text().trim();
                    }

                    String lienChapitre = chap.attr("abs:href");

                    // Ajout à la liste
                    listeChapitres.add(new Chapitre(nomChapitre, lienChapitre, index, novel));
                    index++;
                }

                novel.setChapitres(listeChapitres);
                activity.chapitreAjoutes(listeChapitres, true);
            } catch (Exception e) {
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

            Element contentArea = doc.select("div.article-font").first();

            String htmlBrut = "";
            if (contentArea != null) {
                contentArea.select("img").remove();
                htmlBrut = contentArea.html();
            }

            chapitre.setTexteChapitre(Html.fromHtml(htmlBrut, Html.FROM_HTML_MODE_LEGACY));

            retour.chapitreRecupere(chapitre);
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la récupération du chapitre", e);
        }
    }
}
