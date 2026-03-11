package fr.phoenix.newnovel.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import java.util.List;

import fr.phoenix.newnovel.ListSiteTrad;
import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.adapter.NovelAdapter;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.objet.SiteTrad;
import fr.phoenix.newnovel.storage.SettingsManager;

public class ListNovelActivity extends AppCompatActivity implements SearchView.OnQueryTextListener, View.OnClickListener {
    public static boolean rechargerListeNovels = false;
    private final List<Novel> listNovelAffiche = new ArrayList<>();
    private final List<Novel> listNovelTotal = new ArrayList<>();
    private NovelAdapter novelAdapter;
    private int chargementEnCours = 0;
    private int chargementTotal = 0;


    /**
     * Called when the activity is first created.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NovelActivity.modeLectureHorsLigne = false;

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_novel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_list_novel), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //met le nombre de novel de base à 0
        TextView nbrNovel = findViewById(R.id.nbrNovel);
        nbrNovel.setText(getString(R.string.nombre_de_novels, 0));

        RecyclerView recyclerView = findViewById(R.id.listNovel);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        novelAdapter = new NovelAdapter(listNovelAffiche);
        recyclerView.setAdapter(novelAdapter);

        ((SearchView) findViewById(R.id.recherche)).setOnQueryTextListener(this);
        findViewById(R.id.boutonListFavoris).setOnClickListener(this);
        findViewById(R.id.boutonListTelechargement).setOnClickListener(this);
        findViewById(R.id.boutonOptions).setOnClickListener(this);

        for(SiteTrad siteTrad : ListSiteTrad.listSiteTrad) {
            if (SettingsManager.isSiteTradExclu(this, siteTrad))
                continue;

            siteTrad.recupererListNovels(this);
            chargementTotal++;
        }
        TextView chargement = findViewById(R.id.chargementSites);
        chargement.setText(getString(R.string.chargement_sites, 0, chargementTotal));
    }

    @Override
    protected void onResume() {
        super.onResume();
        findViewById(R.id.recherche).clearFocus();

        if (rechargerListeNovels){
            rechargerListeNovels = false;
            recreate();
        }
    }

    /**
     * Ajoute les novels à la liste d'affichage
     *
     * @param listNovelAAjouter liste des novels à ajouter
     */
    public void addNovelToList(List<Novel> listNovelAAjouter){
        runOnUiThread(() -> {
            int positionStart = this.listNovelAffiche.size();

            this.listNovelTotal.addAll(listNovelAAjouter);
            SearchView recherche = findViewById(R.id.recherche);
            String rechercheText = recherche.getQuery().toString();

            List<Novel> listNovelFiltre = filtreNovels(listNovelAAjouter, rechercheText);
            this.listNovelAffiche.addAll(listNovelFiltre);

            TextView nbrNovel = findViewById(R.id.nbrNovel);
            nbrNovel.setText(getString(R.string.nombre_de_novels, this.listNovelAffiche.size()));

            novelAdapter.notifyItemRangeInserted(positionStart, listNovelFiltre.size());
        });
    }

    /**
     * Met à jour le texte de chargement
     */
    public void finChargement(){
        runOnUiThread(() -> {
            chargementEnCours++;
            TextView chargement = findViewById(R.id.chargementSites);
            if(chargementEnCours == chargementTotal){
                chargement.setVisibility(View.GONE);
            } else{
                chargement.setText(getString(R.string.chargement_sites, chargementEnCours, chargementTotal));
            }
        });
    }

    /**
     * Called when a view has been clicked.
     * @param v The view that was clicked.
     */
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.boutonListFavoris) {
            Intent intent = new Intent(this, ListFavoriActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        }
        else if (v.getId() == R.id.boutonListTelechargement) {
            Intent intent = new Intent(this, ListDownloadActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        }
        else if (v.getId() == R.id.boutonOptions) {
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
    @SuppressLint("NotifyDataSetChanged")
    @Override
    public boolean onQueryTextChange(String s) {
        List<Novel> listNovelFiltre = filtreNovels(listNovelTotal, s);

        listNovelAffiche.clear();
        listNovelAffiche.addAll(listNovelFiltre);
        novelAdapter.notifyDataSetChanged();

        TextView nbrNovel = findViewById(R.id.nbrNovel);
        nbrNovel.setText(getString(R.string.nombre_de_novels, listNovelAffiche.size()));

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