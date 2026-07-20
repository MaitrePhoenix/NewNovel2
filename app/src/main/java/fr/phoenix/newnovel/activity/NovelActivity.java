package fr.phoenix.newnovel.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.adapter.ChapitreAdapter;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.storage.ChapitreLuManager;
import fr.phoenix.newnovel.storage.DownloadManager;
import fr.phoenix.newnovel.storage.FavorisManager;
import fr.phoenix.newnovel.storage.ReprendreChapitreManager;

public class NovelActivity extends AppCompatActivity implements View.OnClickListener {
    public static Novel novelOuvert;
    public static boolean modeLectureHorsLigne = false;
    private ChapitreAdapter chapitreAdapter;
    private final List<Chapitre> chapitres = new ArrayList<>();
    private boolean synopsisAgrandi = false;
    private boolean chargementFini = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //si aucun novel n'a été fourni, on ferme l'activité
        if (novelOuvert == null) {
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_novel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_novel), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.ListChapitre);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        chapitreAdapter = new ChapitreAdapter(chapitres);
        recyclerView.setAdapter(chapitreAdapter);

        TextView synopsis = findViewById(R.id.synopsis);
        synopsis.setOnClickListener(this);
        TextView lireSuite = findViewById(R.id.lireSuite);
        lireSuite.setOnClickListener(this);
        ImageButton boutonFavori = findViewById(R.id.boutonFavori);
        boutonFavori.setOnClickListener(this);
        ImageButton boutonOuvrirNovel = findViewById(R.id.boutonOuvrir);
        boutonOuvrirNovel.setOnClickListener(this);

        TextView titre = findViewById(R.id.Titre);
        titre.setText(novelOuvert.getNom());

        TextView team = findViewById(R.id.team);
        team.setText(getString(R.string.team, novelOuvert.getSiteTrad().getNom()));

        //affiche le message de chargement
        TextView chargement = findViewById(R.id.messageChapitre);
        chargement.setText(novelOuvert.getSiteTrad().getTexteChargement());

        ImageView image = findViewById(R.id.image);
        Glide.with(this)
                .load(novelOuvert.getImageLien())
                .into(image);

        mettreAJourBoutonFavori();
        affichageInfoBaseNovel();

        ImageButton boutonMarquerLu = findViewById(R.id.boutonMarquerLu);
        ImageButton boutonDownload = findViewById(R.id.boutonDownload);

        if (modeLectureHorsLigne){
            boutonMarquerLu.setVisibility(View.GONE);
            boutonDownload.setVisibility(View.GONE);

            novelOuvert.setChapitres(DownloadManager.getDownloadedChaptersForNovel(this, novelOuvert));
            chapitreAjoutes(novelOuvert.getChapitres(), true);
        }
        else{
            boutonMarquerLu.setOnClickListener(this);
            boutonDownload.setOnClickListener(this);

            novelOuvert.getSiteTrad().recupererNovel(this, novelOuvert);
        }
    }

    /**
     * Affiche les informations de base du novel (synopsis, statut de parution, classification)
     */
    private void affichageInfoBaseNovel(){
        if (novelOuvert.getSynopsis() != null && !novelOuvert.getSynopsis().isEmpty()) {
            TextView synopsis = findViewById(R.id.synopsis);
            synopsis.setText(novelOuvert.getSynopsis());
            findViewById(R.id.lireSuite).setVisibility(View.VISIBLE);
        }

        if (novelOuvert.getStatutParution() != null && !novelOuvert.getStatutParution().isEmpty()) {
            TextView rythmeSortie = findViewById(R.id.statut_parution);
            rythmeSortie.setText(getString(R.string.statut_parution, novelOuvert.getStatutParution()));
            rythmeSortie.setVisibility(TextView.VISIBLE);
        }

        if (novelOuvert.getClassification() != null && !novelOuvert.getClassification().isEmpty()) {
            TextView classification = findViewById(R.id.classification);
            classification.setText(getString(R.string.classification, novelOuvert.getClassification()));
            classification.setVisibility(TextView.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        //actualise pour bien afficher le "lu"
        if (chapitreAdapter != null && !novelOuvert.getChapitres().isEmpty()) {
            chapitreAdapter.notifyDataSetChanged();
            //positionner au dernier chapitre lu
            int dernierChapitreLu = ReprendreChapitreManager.getLastChapitreLu(this, novelOuvert);
            if (dernierChapitreLu != -1) {
                positionnerAuChapitre(dernierChapitreLu);
            }
        }
    }

    /**
     * Est appelé lorsque toutes les informations du novel ont été récupérées, notamment la liste des chapitres
     */
    public void novelRecupere() {
        runOnUiThread(() -> {
            affichageInfoBaseNovel();

            TextView messageChapitre = findViewById(R.id.messageChapitre);
            if (novelOuvert.getChapitres() != null && !novelOuvert.getChapitres().isEmpty()) {
                TextView nbrChapitre = findViewById(R.id.nbrChapitre);
                nbrChapitre.setText(getString(R.string.nombre_de_chapitres, chapitres.size()));
                nbrChapitre.setVisibility(TextView.VISIBLE);

                messageChapitre.setVisibility(TextView.GONE);
            } else {
                messageChapitre.setText(getString(R.string.aucun_chapitre_erreur));
                messageChapitre.setVisibility(TextView.VISIBLE);
            }

            chargementFini = true;
        });
    }

    public void erreurRecuperationNovel(){
        runOnUiThread(() -> {
            TextView messageChapitre = findViewById(R.id.messageChapitre);
            messageChapitre.setText(getString(R.string.erreur_recuperation_chapitre));
            messageChapitre.setVisibility(TextView.VISIBLE);
        });
    }

    private boolean aEtePositionneAuDernierChapitreLu = false;
    /**
     * Est appelé lorsque de nouveaux chapitres sont ajoutés au novel
     */
    public void chapitreAjoutes(List<Chapitre> nouveauxChapitres, boolean lastRecuperation) {
        runOnUiThread(() -> {
            int positionStart = chapitres.size();
            chapitres.addAll(nouveauxChapitres);
            chapitreAdapter.notifyItemRangeInserted(positionStart, nouveauxChapitres.size());

            //positionner au dernier chapitre lu, si il fait partie des chapitres récupérés
            int dernierChapitreLu = ReprendreChapitreManager.getLastChapitreLu(this, novelOuvert);
            if (!aEtePositionneAuDernierChapitreLu && dernierChapitreLu != -1) {
                positionnerAuChapitre(dernierChapitreLu);
            }

            TextView nbrChapitre = findViewById(R.id.nbrChapitre);
            nbrChapitre.setText(getString(R.string.nombre_de_chapitres, chapitres.size()));
            nbrChapitre.setVisibility(TextView.VISIBLE);

            if (lastRecuperation){
                novelRecupere();
            }
        });
    }

    private void positionnerAuChapitre(int numeroChapitre){
        RecyclerView recyclerView = findViewById(R.id.ListChapitre);
        for (int i = 0; i < chapitres.size(); i++) {
            if (chapitres.get(i).getNumero() == numeroChapitre) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    recyclerView.setItemAnimator(null);
                    layoutManager.scrollToPositionWithOffset(i, 0);
                    aEtePositionneAuDernierChapitreLu = true;
                }
                break;
            }
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.synopsis || v.getId() == R.id.lireSuite) {
            TextView synopsis = findViewById(R.id.synopsis);
            TextView lireSuite = findViewById(R.id.lireSuite);

            if (!synopsisAgrandi) {
                synopsis.setMaxLines(Integer.MAX_VALUE);
                synopsis.setEllipsize(null);
                lireSuite.setText(getString(R.string.toucher_pour_reduire));
                synopsisAgrandi = true;
            } else {
                synopsis.setMaxLines(9);
                synopsis.setEllipsize(TextUtils.TruncateAt.END);
                lireSuite.setText(getString(R.string.toucher_pour_agrandir));
                synopsisAgrandi = false;
            }
        } else if (v.getId() == R.id.boutonMarquerLu) {
            if (!chargementFini){
                Toast.makeText(this, R.string.attendre_fin_chargement, Toast.LENGTH_SHORT).show();
                return;
            }
            showMarquerLuPopup();
        } else if (v.getId() == R.id.boutonDownload) {
            if (!chargementFini){
                Toast.makeText(this, R.string.attendre_fin_chargement, Toast.LENGTH_SHORT).show();
                return;
            }
            showDownloadPopup();
        } else if (v.getId() == R.id.boutonFavori) {

            boolean estFavori = FavorisManager.estFavori(this, novelOuvert);
            //dans le cas de retirer un favori on le fait même si le chargement n'est pas fini pour éviter de ne pas
            //pouvoir retirer un favori si le site bug
            if (estFavori){
                FavorisManager.removeFavori(this, novelOuvert);
                mettreAJourBoutonFavori(false);
            }
            else if (!chargementFini){
                Toast.makeText(this, R.string.attendre_fin_chargement, Toast.LENGTH_SHORT).show();
                return;
            }
            else {
                FavorisManager.addFavori(this, novelOuvert);
                mettreAJourBoutonFavori(true);
            }
        } else if (v.getId() == R.id.boutonOuvrir) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(novelOuvert.getLien()));
            startActivity(browserIntent);
        }
    }

    /**
     * Affiche la popup pour marquer des chapitres comme lu
     */
    private void showMarquerLuPopup(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(R.layout.popup_marquer_lu);

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.findViewById(R.id.boutonValider).setOnClickListener(v -> {
            EditText input = dialog.findViewById(R.id.inputMarquerLu);
            int inputChapitre = Integer.parseInt(input.getText().toString());

            TextView messageErreur = dialog.findViewById(R.id.MessageErreurMarquerLu);
            if(inputChapitre<0){
                messageErreur.setVisibility(View.VISIBLE);
                messageErreur.setText(R.string.erreur_chapitre_inferieur_0);
            }
            else if(inputChapitre>chapitres.size()){
                messageErreur.setVisibility(View.VISIBLE);
                messageErreur.setText(R.string.erreur_superieur_nombre_chapitre);
            }
            else {
                if (chapitreAdapter != null) {
                    chapitreAdapter.notifyDataSetChanged();
                }

                ChapitreLuManager.ecraserChapitresLu(this, novelOuvert, 1, inputChapitre);
                Chapitre dernierChapitre = getChapitreFromNumero(inputChapitre);
                if (dernierChapitre != null) {
                    ReprendreChapitreManager.setPositionScroll(this, dernierChapitre, 0);
                }

                //positionner au dernier chapitre lu
                RecyclerView recyclerView = findViewById(R.id.ListChapitre);
                int dernierChapitreLu = ReprendreChapitreManager.getLastChapitreLu(this, novelOuvert);
                for (int i = 0; i < chapitres.size(); i++) {
                    if (chapitres.get(i).getNumero() == dernierChapitreLu) {
                        recyclerView.scrollToPosition(i);
                        break;
                    }
                }

                dialog.dismiss();
            }
        });
        dialog.findViewById(R.id.boutonAnnuler).setOnClickListener(v -> dialog.dismiss());
    }

    private Chapitre getChapitreFromNumero(int numero){
        for (Chapitre chapitre : novelOuvert.getChapitres()) {
            if (chapitre.getNumero() == numero) {
                return chapitre;
            }
        }
        return null;
    }

    /**
     * Affiche la popup pour télécharger des chapitres
     */
    private void showDownloadPopup(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(R.layout.popup_download);

        AlertDialog dialog = builder.create();
        dialog.show();
        EditText inputChapMin = dialog.findViewById(R.id.inputChapMin);
        EditText inputChapMax = dialog.findViewById(R.id.inputChapMax);
        inputChapMin.setText(String.valueOf(ReprendreChapitreManager.getLastChapitreLu(this, novelOuvert)));
        inputChapMax.setText(String.valueOf(novelOuvert.getChapitres().size()));
        TextView messageErreur = dialog.findViewById(R.id.MessageErreurDownload);


        dialog.findViewById(R.id.boutonValider).setOnClickListener(v -> {
            int chapMin = Integer.parseInt(inputChapMin.getText().toString());
            int chapMax = Integer.parseInt(inputChapMax.getText().toString());
            // Appel de la fonction souhaitée avec les entrées de l'utilisateur
            if(chapMin>chapMax){
                messageErreur.setVisibility(View.VISIBLE);
                messageErreur.setText(R.string.erreur_chapitre_min_superieur_mas);
            }
            else if(chapMin<1){
                messageErreur.setVisibility(View.VISIBLE);
                messageErreur.setText(R.string.erreur_chapitre_min_inferieur_0);
            }
            else if(chapMax>chapitreAdapter.getItemCount()){
                messageErreur.setVisibility(View.VISIBLE);
                messageErreur.setText(R.string.erreur_maximum_superieur_nombre_chapitre);
            }
            else {
                messageErreur.setVisibility(View.GONE);

                novelOuvert.getSiteTrad().downloadChapitrePourHorsLigne(this, novelOuvert, chapMin, chapMax);

                dialog.dismiss();
            }
        });
        dialog.findViewById(R.id.boutonAnnuler).setOnClickListener(v -> dialog.dismiss());
    }

    private void mettreAJourBoutonFavori() {
        mettreAJourBoutonFavori(FavorisManager.estFavori(this, novelOuvert));
    }

    private void mettreAJourBoutonFavori(boolean estFavori) {
        ImageButton boutonFavori = findViewById(R.id.boutonFavori);
        if (estFavori) {
            boutonFavori.setImageResource(R.mipmap.favori_icone);
        } else {
            boutonFavori.setImageResource(R.mipmap.favori_no_icone);
        }
    }
}