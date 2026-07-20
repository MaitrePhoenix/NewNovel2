package fr.phoenix.newnovel.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.interfaces.IRecupereChapitre;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Memo;
import fr.phoenix.newnovel.storage.ChapitreLuManager;
import fr.phoenix.newnovel.storage.MemoManager;
import fr.phoenix.newnovel.storage.ReprendreChapitreManager;
import fr.phoenix.newnovel.storage.SettingsManager;

public class ChapitreActivity extends AppCompatActivity implements IRecupereChapitre, View.OnClickListener {
    public static Chapitre chapitreOuvert;
    private boolean clickOnMemo = false;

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

        Button boutonPrecedent = findViewById(R.id.boutonPrecedent);
        boutonPrecedent.setOnClickListener(this);
        ImageButton boutonPrecedentToolBar = findViewById(R.id.boutonPrecedentToolBar);
        boutonPrecedentToolBar.setOnClickListener(this);

        Button boutonSuivant = findViewById(R.id.boutonSuivant);
        boutonSuivant.setOnClickListener(this);
        ImageButton boutonSuivantToolBar = findViewById(R.id.boutonSuivantToolBar);
        boutonSuivantToolBar.setOnClickListener(this);

        TextView textChapitre = findViewById(R.id.texteChapitre);
        textChapitre.setOnClickListener(this);

        ImageButton boutonMemo = findViewById(R.id.boutonMemoToolBar);
        boutonMemo.setOnClickListener(this);

        ScrollView scroll = findViewById(R.id.scroll);
        //Set le scroll au bon endroit si c'est le dernier chapitre lu
        scroll.getViewTreeObserver().addOnGlobalLayoutListener(() -> scroll.setScrollY(ReprendreChapitreManager.getPositionScroll(this, chapitreOuvert)));

        textChapitre.setTextSize(SettingsManager.getTextLectureSize(this));
        TextView titreChapitre = findViewById(R.id.titreChapitre);
        titreChapitre.setTextSize(SettingsManager.getTextLectureSize(this) + 8);

        chargerChapitre();
    }

    private void chargerChapitre(){
        if (chapitreOuvert == null)
            return;

        TextView titre = findViewById(R.id.titreChapitre);
        titre.setText(chapitreOuvert.getTitre());
        TextView titreToolbar = findViewById(R.id.titreChapitreToolbar);
        titreToolbar.setText(chapitreOuvert.getTitre());

        TextView numeroChapitreToolbar = findViewById(R.id.numeroChapitreToolbar);
        numeroChapitreToolbar.setText(getString(R.string.numero_chapitre, chapitreOuvert.getNumero()));


        TextView texte = findViewById(R.id.texteChapitre);
        texte.setText(R.string.chargement);

        //cacher les bouton en fonction du chapitre
        if (chapitreOuvert.getNumero() == chapitreOuvert.getNovel().getFirstChapitre().getNumero()){
            findViewById(R.id.boutonPrecedent).setVisibility(View.GONE);
            findViewById(R.id.boutonPrecedentToolBar).setVisibility(View.GONE);
        }
        else {
            findViewById(R.id.boutonPrecedent).setVisibility(View.VISIBLE);
            findViewById(R.id.boutonPrecedentToolBar).setVisibility(View.VISIBLE);
        }
        if (chapitreOuvert.getNumero() == chapitreOuvert.getNovel().getLastChapitre().getNumero()){
            findViewById(R.id.boutonSuivant).setVisibility(View.GONE);
            findViewById(R.id.boutonSuivantToolBar).setVisibility(View.GONE);
        }
        else {
            findViewById(R.id.boutonSuivant).setVisibility(View.VISIBLE);
            findViewById(R.id.boutonSuivantToolBar).setVisibility(View.VISIBLE);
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

            TextView texteView = findViewById(R.id.texteChapitre);
            CharSequence texteCharSequence = chapitreOuvert.getTexteChapitre();

            if (texteCharSequence != null && texteCharSequence.length() > 0) {
                // 1. On applique d'abord le texte brut
                texteView.setText(texteCharSequence);
                // 2. On lance la configuration des mémos cachés
                setupTexteEtMemo();
            } else {
                texteView.setText(R.string.messageAucunTexte);
            }
        });
    }

    private void setupTexteEtMemo() {
        TextView texteView = findViewById(R.id.texteChapitre);
        CharSequence texteCharSequence = chapitreOuvert.getTexteChapitre();

        if (texteCharSequence == null || texteCharSequence.length() == 0) return;

        // Récupérer la liste fraîche des mémos depuis la base de données Room
        List<Memo> listeMemos = MemoManager.getMemosByNovel(this, chapitreOuvert.getNovel().getLien());
        SpannableString spannableText = new SpannableString(texteCharSequence);
        String texteBrutPourIndex = texteCharSequence.toString();

        // Ton algorithme de RegEx (inchangé)
        for (Memo memo : listeMemos) {
            String nomMemo = memo.getNom();
            if (nomMemo == null || nomMemo.trim().isEmpty()) continue;

            String regex = "\\b" + Pattern.quote(nomMemo) + "\\b";
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(texteBrutPourIndex);

            while (matcher.find()) {
                int index = matcher.start();
                int finIndex = matcher.end();

                ClickableSpan clickableSpan = new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        if (widget instanceof TextView) {
                            clickOnMemo = true;

                            TextView tv = (TextView) widget;
                            int[] location = new int[2];
                            tv.getLocationOnScreen(location);

                            int clicX = location[0] + CustomMoveMethod.dernierX;
                            int clicY = location[1] + CustomMoveMethod.dernierY;

                            afficherPopupMemo(widget, memo.getDescription(), clicX, clicY);
                        }
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                    }
                };

                spannableText.setSpan(clickableSpan, index, finIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }

        // Réassigner le texte enrichi de ses nouveaux spans mis à jour
        texteView.setText(spannableText);
        texteView.setMovementMethod(CustomMoveMethod.getInstance());
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.boutonPrecedent || v.getId() == R.id.boutonPrecedentToolBar) {
            if (chapitreOuvert.getNumero() > chapitreOuvert.getNovel().getFirstChapitre().getNumero()){
                Chapitre chapitrePrecedent = chapitreOuvert.getNovel().getChapitre(chapitreOuvert.getNumero() - 1);
                if (chapitrePrecedent != null){
                    chapitreOuvert = chapitrePrecedent;
                    chargerChapitre();
                }
                else
                    finish();
            }
        }
        else if (v.getId() == R.id.boutonSuivant || v.getId() == R.id.boutonSuivantToolBar) {
            if (chapitreOuvert.getNumero() < chapitreOuvert.getNovel().getLastChapitre().getNumero()){
                Chapitre chapitreSuivant = chapitreOuvert.getNovel().getChapitre(chapitreOuvert.getNumero() + 1);
                if (chapitreSuivant != null){
                    chapitreOuvert = chapitreSuivant;
                    chargerChapitre();
                }
                else
                    finish();
            }
        }
        else if (v.getId() == R.id.texteChapitre) {
            if (clickOnMemo) {
                clickOnMemo = false;
                return;
            }
            View chapitreToolbar = findViewById(R.id.chapitre_toolbar);
            View topChapitreToolbar = findViewById(R.id.top_chapitre_toolbar);
            ReprendreChapitreManager.setPositionScroll(this, chapitreOuvert, findViewById(R.id.scroll).getScrollY());
            if (chapitreToolbar.getVisibility() == View.GONE) {
                chapitreToolbar.setVisibility(View.VISIBLE);
                topChapitreToolbar.setVisibility(View.VISIBLE);
            }
            else {
                chapitreToolbar.setVisibility(View.GONE);
                topChapitreToolbar.setVisibility(View.GONE);
            }
        }
        else if (v.getId() == R.id.boutonMemoToolBar) {
            MemoActivity.novel = chapitreOuvert.getNovel();
            Intent intent = new Intent(this, MemoActivity.class);
            startActivity(intent);
        }
    }

    @Override
    protected void onPause() {
        ReprendreChapitreManager.setPositionScroll(this, chapitreOuvert, findViewById(R.id.scroll).getScrollY());
        super.onPause();
    }

    private void afficherPopupMemo(View parentView, String description, int x, int y) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.popup_memo, (ViewGroup) parentView.getRootView(), false);

        TextView tvDesc = popupView.findViewById(R.id.popupDescription);
        tvDesc.setText(description != null && !description.trim().isEmpty() ? description : "Aucune description.");
        tvDesc.setTextSize(SettingsManager.getTextLectureSize(this));

        PopupWindow popupWindow = new PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        popupWindow.setElevation(10f);

        popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int popupHauteur = popupView.getMeasuredHeight();
        int popupLargeur = popupView.getMeasuredWidth();

        int posX = x - (popupLargeur / 2);

        int hauteurLigneTexte = tvDesc.getLineHeight();
        int margeSecurite = 20;

        int posY = y - popupHauteur - hauteurLigneTexte - margeSecurite;

        popupWindow.showAtLocation(parentView, Gravity.NO_GRAVITY, posX, posY);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Si un chapitre est déjà chargé à l'écran, on rafraîchit ses liens
        // avec les modifications potentiellement faites dans MemoActivity
        if (chapitreOuvert != null && chapitreOuvert.getTexteChapitre() != null) {
            setupTexteEtMemo();
        }
    }


    //sers à récupérer la position du dernier clic sur le texte pour afficher le popup au bon endroit
    private static class CustomMoveMethod extends android.text.method.LinkMovementMethod {
        public static int dernierX;
        public static int dernierY;
        private static CustomMoveMethod instance;

        public static CustomMoveMethod getInstance() {
            if (instance == null) {
                instance = new CustomMoveMethod();
            }
            return instance;
        }

        @Override
        public boolean onTouchEvent(TextView widget, android.text.Spannable buffer, android.view.MotionEvent event) {
            // Dès que le doigt touche l'écran, on enregistre sa position locale dans le widget
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                dernierX = (int) event.getX();
                dernierY = (int) event.getY();
            }
            return super.onTouchEvent(widget, buffer, event);
        }
    }
}