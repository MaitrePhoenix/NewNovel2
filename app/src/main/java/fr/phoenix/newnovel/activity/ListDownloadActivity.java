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
import fr.phoenix.newnovel.adapter.NovelHorsLigneAdapter;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.storage.DownloadManager;

public class ListDownloadActivity extends AppCompatActivity implements SearchView.OnQueryTextListener, View.OnClickListener {
    private final List<Novel> listDownloadAffiche = new ArrayList<>();
    private final List<Novel> listDownloadTotal = new ArrayList<>();
    private NovelHorsLigneAdapter novelHorsLigneAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_download);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_list_download), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listDownloadTotal.addAll(DownloadManager.getDownloadedNovels(this));
        Collections.reverse(listDownloadTotal);
        listDownloadAffiche.addAll(listDownloadTotal);

        RecyclerView recyclerView = findViewById(R.id.listDownload);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        novelHorsLigneAdapter = new NovelHorsLigneAdapter(listDownloadAffiche);
        recyclerView.setAdapter(novelHorsLigneAdapter);

        TextView nbrDownload = findViewById(R.id.nbrDownload);
        nbrDownload.setText(getString(R.string.nombre_de_download, listDownloadAffiche.size()));

        if (listDownloadTotal.size() >10){
            findViewById(R.id.recherche).setVisibility(View.VISIBLE);
        }
        else {
            findViewById(R.id.recherche).setVisibility(View.GONE);
        }

        ImageButton boutonListeNovel = findViewById(R.id.boutonListeNovel);
        boutonListeNovel.setOnClickListener(this);
        ImageButton boutonFavori = findViewById(R.id.boutonListFavoris);
        boutonFavori.setOnClickListener(this);
        ImageButton boutonSettings = findViewById(R.id.boutonOptions);
        boutonSettings.setOnClickListener(this);
        ((SearchView) findViewById(R.id.recherche)).setOnQueryTextListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        NovelActivity.modeLectureHorsLigne = true;
        findViewById(R.id.recherche).clearFocus();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.boutonListeNovel) {
            finish();
            overridePendingTransition(0, 0);
        }
        else if (v.getId() == R.id.boutonListFavoris) {
            finish();
            Intent intent = new Intent(this, ListFavoriActivity.class);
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
        List<Novel> listNovelFiltre = filtreNovels(listDownloadTotal, s);

        listDownloadAffiche.clear();
        listDownloadAffiche.addAll(listNovelFiltre);
        novelHorsLigneAdapter.notifyDataSetChanged();

        TextView nbrNovel = findViewById(R.id.nbrNovel);
        if (nbrNovel != null)
            nbrNovel.setText(getString(R.string.nombre_de_novels, listDownloadAffiche.size()));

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