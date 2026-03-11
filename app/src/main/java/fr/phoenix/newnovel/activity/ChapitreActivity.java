package fr.phoenix.newnovel.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.interfaces.IRecupereChapitre;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.storage.ChapitreLuManager;
import fr.phoenix.newnovel.storage.ReprendreChapitreManager;

public class ChapitreActivity extends AppCompatActivity implements IRecupereChapitre, View.OnClickListener {
    public static Chapitre chapitreOuvert;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //si aucun chapitreOuvert n'a été fourni, on ferme l'activité
        if(chapitreOuvert == null){
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chapitre);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_chapitre), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        chargerChapitre();

        Button boutonPrecedent = findViewById(R.id.boutonPrecedent);
        boutonPrecedent.setOnClickListener(this);
        Button boutonSuivant = findViewById(R.id.boutonSuivant);
        boutonSuivant.setOnClickListener(this);

        ScrollView scroll = findViewById(R.id.scroll);
        //Set le scroll au bon endroit si c'est le dernier chapitre lu
        scroll.getViewTreeObserver().addOnGlobalLayoutListener(() -> scroll.setScrollY(ReprendreChapitreManager.getPositionScroll(this, chapitreOuvert)));
    }

    private void chargerChapitre(){
        if (chapitreOuvert == null)
            return;

        TextView titre = findViewById(R.id.titreChapitre);
        titre.setText(chapitreOuvert.getTitre());

        TextView texte = findViewById(R.id.texteChapitre);
        texte.setText(R.string.chargement);

        //cacher les bouton en fonction du chapitre
        if (chapitreOuvert.getNumero() == 1){
            findViewById(R.id.boutonPrecedent).setVisibility(View.GONE);
        }
        else {
            findViewById(R.id.boutonPrecedent).setVisibility(View.VISIBLE);
        }
        if (chapitreOuvert.getNumero() == chapitreOuvert.getNovel().getChapitres().size()){
            findViewById(R.id.boutonSuivant).setVisibility(View.GONE);
        }
        else {
            findViewById(R.id.boutonSuivant).setVisibility(View.VISIBLE);
        }

        if (!NovelActivity.modeLectureHorsLigne && (chapitreOuvert.getTexteChapitre() == null || chapitreOuvert.getTexteChapitre().length() == 0)) {
            chapitreOuvert.getNovel().getSiteTrad().recupererChapitre(this, chapitreOuvert);
        }
        else {
            chapitreRecupere(chapitreOuvert);
        }

        ChapitreLuManager.marquerCommeLu(this, chapitreOuvert);
    }

    @Override
    public void chapitreRecupere(Chapitre chapitre){
        runOnUiThread(() -> {
            chapitreOuvert = chapitre;

            TextView texte = findViewById(R.id.texteChapitre);
            if (chapitreOuvert.getTexteChapitre() != null && !(chapitreOuvert.getTexteChapitre().length() == 0)) {
                texte.setText(chapitreOuvert.getTexteChapitre());
            }
            else {
                texte.setText(R.string.messageAucunTexte);
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.boutonPrecedent) {
            if (chapitreOuvert.getNumero() > 1){
                Chapitre chapitrePrecedent = chapitreOuvert.getNovel().getChapitre(chapitreOuvert.getNumero() - 1);
                if (chapitrePrecedent != null){
                    chapitreOuvert = chapitrePrecedent;
                    chargerChapitre();
                }
                else
                    finish();
            }
        }
        else if (v.getId() == R.id.boutonSuivant) {
            if (chapitreOuvert.getNumero() < chapitreOuvert.getNovel().getChapitres().size()){
                Chapitre chapitreSuivant = chapitreOuvert.getNovel().getChapitre(chapitreOuvert.getNumero() + 1);
                if (chapitreSuivant != null){
                    chapitreOuvert = chapitreSuivant;
                    chargerChapitre();
                }
                else
                    finish();
            }
        }
    }

    @Override
    protected void onPause() {
        ReprendreChapitreManager.setPositionScroll(this, chapitreOuvert, findViewById(R.id.scroll).getScrollY());
        super.onPause();
    }
}