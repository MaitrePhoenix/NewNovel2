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
            String nom = item.select(".news-list-tit h5 a").text();
            String lien = item.select(".news-list-img a").attr("abs:href"); // Récupère le lien complet
            String image = item.select(".news-list-img img").attr("abs:src"); // Récupère le lien image complet

            listNovel.add(new Novel(nom, lien, this, image));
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

                String statutParution = "";
                Element infoElement = doc.select("div.inform-inform-data h6").first();
                if (infoElement != null) {
                    String fullText = infoElement.text();
                    if (fullText.contains("Statut de Parution :")) {
                        statutParution = fullText.split("Statut de Parution :")[1].trim();
                        novel.setStatutParution(statutParution);
                    }
                }

                Element elementSynopsis = doc.select("div.inform-txt-show span").first();
                if (elementSynopsis != null) {
                    String synopsis = elementSynopsis.html();
                    synopsis = synopsis.replace("<br>", "\n").trim();
                    novel.setSynopsis(synopsis);
                }

                // 3. Récupération des Chapitres (Nom et Lien)
                // Les chapitres sont dans une div 'chapitreOuvert-table' à l'intérieur de balises <a>
                Elements chapitresElements = doc.select("div.chapitre-table a.font-color-black");
                List<Chapitre> listeChapitres = new ArrayList<>();

                int index = 1;

                for (Element chap : chapitresElements) {
                    String nomChapitre = chap.attr("title").trim(); // Le title est souvent plus propre que le text()
                    if (nomChapitre.isEmpty()) {
                        nomChapitre = chap.text().trim();
                    }

                    String lienChapitre = chap.attr("abs:href");

                    // Ajout à ta liste (en vérifiant que ce n'est pas un doublon si nécessaire)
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
