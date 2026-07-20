package fr.phoenix.newnovel.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.adapter.NovelAdapter;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.storage.FavorisManager;

public class ListFavoriActivity extends AppCompatActivity implements SearchView.OnQueryTextListener, View.OnClickListener {
    private final List<Novel> listFavoriAffiche = new ArrayList<>();
    private final List<Novel> listFavoriTotal = new ArrayList<>();
    private NovelAdapter novelAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_favori);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_list_favori), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listFavoriTotal.addAll(FavorisManager.getFavoris(this));
        Collections.reverse(listFavoriTotal);
        listFavoriAffiche.addAll(listFavoriTotal);

        RecyclerView recyclerView = findViewById(R.id.listFavori);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        novelAdapter = new NovelAdapter(listFavoriAffiche);
        recyclerView.setAdapter(novelAdapter);

        TextView nbrFavori = findViewById(R.id.nbrFavori);
        nbrFavori.setText(getString(R.string.nombre_de_favoris, listFavoriAffiche.size()));

        if (listFavoriTotal.size() >10){
            findViewById(R.id.recherche).setVisibility(View.VISIBLE);
        }
        else {
            findViewById(R.id.recherche).setVisibility(View.GONE);
        }

        ImageButton boutonListeNovel = findViewById(R.id.boutonListeNovel);
        boutonListeNovel.setOnClickListener(this);
        ImageButton boutonTelechargement = findViewById(R.id.boutonListTelechargement);
        boutonTelechargement.setOnClickListener(this);
        ImageButton boutonSettings = findViewById(R.id.boutonOptions);
        boutonSettings.setOnClickListener(this);
        ((SearchView) findViewById(R.id.recherche)).setOnQueryTextListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        NovelActivity.modeLectureHorsLigne = false;

        findViewById(R.id.recherche).clearFocus();

        //actualliser la liste des favoris pour si jamais un novel a été retiré
        List<Novel> newListFavori = FavorisManager.getFavoris(this);
        if (!newListFavori.equals(listFavoriTotal)){
            listFavoriTotal.clear();
            listFavoriTotal.addAll(newListFavori);
            Collections.reverse(listFavoriTotal);

            SearchView recherche = findViewById(R.id.recherche);
            String rechercheText = recherche.getQuery().toString();

            listFavoriAffiche.clear();
            listFavoriAffiche.addAll(filtreNovels(listFavoriTotal, rechercheText));
            novelAdapter.notifyDataSetChanged();

            TextView nbrFavori = findViewById(R.id.nbrFavori);
            nbrFavori.setText(getString(R.string.nombre_de_favoris, listFavoriAffiche.size()));

            if (listFavoriTotal.size() >10){
                findViewById(R.id.recherche).setVisibility(View.VISIBLE);
            }
            else {
                findViewById(R.id.recherche).setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.boutonListeNovel) {
            finish();
            overridePendingTransition(0, 0);
        }
        else if (v.getId() == R.id.boutonListTelechargement) {
            finish();
            Intent intent = new Intent(this, ListDownloadActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        }
        else if (v.getId() == R.id.boutonOptions) {
            finish();
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        }
    }

    /**
     * appelé lorsque quelqu'un reherche un novel
     *
     * @param s le contenu du champ texte de recherche
     */
    @Override
    public boolean onQueryTextChange(String s) {
        List<Novel> listNovelFiltre = filtreNovels(listFavoriTotal, s);

        listFavoriAffiche.clear();
        listFavoriAffiche.addAll(listNovelFiltre);
        novelAdapter.notifyDataSetChanged();

        TextView nbrNovel = findViewById(R.id.nbrNovel);
        nbrNovel.setText(getString(R.string.nombre_de_novels, listFavoriAffiche.size()));

        return false;
    }

    /**
     * Filtre les novels en fonction de la recherche
     *
     * @param listNovel liste des novels à filtrer
     * @param rechercheText texte de recherche
     * @return liste des novels filtrés
     */
    private List<Novel> filtreNovels(List<Novel> listNovel, String rechercheText){
        //regarde pour chaque novel, si tous les mot de la recherche est présent dans le titre ou dans le nom du site
        List<Novel> listNovelFiltre = new ArrayList<>(listNovel);
        String[] sSplits = rechercheText.split(" ");

        for (Novel novel : listNovel) {
            for (String motRecherche : sSplits){
                if (!novel.getNom().toLowerCase().contains(motRecherche.toLowerCase()) && !novel.getSiteTrad().getNom().toLowerCase().contains(motRecherche.toLowerCase())){
                    listNovelFiltre.remove(novel);
                    break;
                }
            }
        }
        return listNovelFiltre;
    }

    /**
     * Appelé lorsque l'utilisateur valide une recherche. Pas d'intéret actuellement
     * @param query texte de recherche
     *
     * @return true if the query has been handled by the listener, false to let the
     * system decide.
     */
    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }
}