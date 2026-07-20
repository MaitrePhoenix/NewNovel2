package fr.phoenix.newnovel.activity;

import android.os.Bundle;
import android.widget.SearchView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.adapter.MemoAdapter;
import fr.phoenix.newnovel.objet.Memo;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.storage.MemoManager;

public class MemoActivity extends AppCompatActivity
        implements MemoAdapter.OnMemoChangedListener, SearchView.OnQueryTextListener {

    public static Novel novel;

    private MemoAdapter memoAdapter;

    private List<Memo> memoList;
    private List<Memo> memoListAffichee;
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (novel == null) {
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_memo);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_memo), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets clavier = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, Math.max(clavier.bottom, systemBars.bottom));
            return insets;
        });

        // 1. Initialisation des listes de données
        memoList = MemoManager.getMemosByNovel(this, novel.getLien());
        memoList.add(new Memo("", "", memoList.size() + 1));
        memoListAffichee = new ArrayList<>(memoList);

        // 2. Liaison et configuration du RecyclerView
        RecyclerView recyclerViewMemo = findViewById(R.id.recyclerViewMemo);
        recyclerViewMemo.setLayoutManager(new LinearLayoutManager(this));

        memoAdapter = new MemoAdapter(memoListAffichee, this);
        recyclerViewMemo.setAdapter(memoAdapter);

        // 3. Configuration de la SearchView avec 'this'
        SearchView searchView = findViewById(R.id.recherche);
        searchView.setOnQueryTextListener(this);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        currentQuery = newText;
        filtrerMemos(newText);
        return true;
    }

    private void filtrerMemos(String texte) {
        memoListAffichee.clear();

        if (texte == null || texte.trim().isEmpty()) {
            memoListAffichee.addAll(memoList);
        } else {
            String query = texte.toLowerCase().trim();
            for (Memo memo : memoList) {
                boolean matchNom = memo.getNom() != null && memo.getNom().toLowerCase().contains(query);
                boolean matchDescription = memo.getDescription() != null && memo.getDescription().toLowerCase().contains(query);

                if (matchNom || matchDescription) {
                    memoListAffichee.add(memo);
                }
                else if (memo.isEmpty() && memo.getPosition() == memoList.size()) {
                    // Toujours afficher la ligne vide de fin même si elle ne correspond pas au filtre
                    memoListAffichee.add(memo);
                }
            }
        }
        memoAdapter.notifyDataSetChanged();
    }

    @Override
    public void onMemoCreateUpdate(Memo memo) {
        if (!memoList.contains(memo)) {
            memoList.add(memo);
        }
        if (!memoListAffichee.contains(memo)) {
            memoListAffichee.add(memo);
        }

        if (memo.getNom() != null && !memo.getNom().trim().isEmpty()) {
            MemoManager.saveMemo(this, novel.getLien(), memo);
        }
    }

    @Override
    public void onMemoDelete(Memo memo) {
        memoList.remove(memo);
        memoListAffichee.remove(memo);

        MemoManager.deleteMemo(this, novel.getLien(), memo);

        // 3. Réindexation propre des positions logiques
        int positionLogique = 1;
        for (int i = 0; i < memoList.size(); i++) {
            Memo m = memoList.get(i);

            // Si c'est la ligne d'attente vide de fin (nom ET description vides)
            // On met à jour sa position locale pour l'UI, mais on n'y touche pas dans Room
            if (m.isEmpty()) {
                m.setPosition(positionLogique);
                continue; // On passe directement au mémo suivant sans exécuter le code en dessous
            }

            // Pour les vrais mémos valides restants : on met à jour la position en BDD
            m.setPosition(positionLogique);
            MemoManager.saveMemo(this, novel.getLien(), m);

            positionLogique++; // On incrémente uniquement pour les vrais mémos
        }

        // 4. Rafraîchissement de l'affichage avec le filtre
        filtrerMemos(currentQuery);
    }

    // 🛠️ CONFIGURATION FILTRE : Ajout de la méthode requise par l'interface du MemoAdapter
    @Override
    public void onLastRowStartedTyping() {
        int nextPosition = memoList.size() + 1;
        Memo newMemo = new Memo("", "", nextPosition);

        memoList.add(newMemo);         // Ajout dans la liste de référence globale
        memoListAffichee.add(newMemo); // Ajout dans l'affichage actuel

        // On prévient l'adapter qu'un élément s'est glissé à la fin
        memoAdapter.notifyItemInserted(memoListAffichee.size() - 1);
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (isFinishing()) {
            nettoyerMemosVidesAvantFermeture();
        }
    }

    private void nettoyerMemosVidesAvantFermeture() {
        // Copie pour éviter une ConcurrentModificationException pendant l'itération
        List<Memo> copieListe = new ArrayList<>(memoList);

        for (Memo m : copieListe) {
            // Si le mémo a été vidé par l'utilisateur et qu'il existait déjà en BDD
            if (m.isEmpty() && m.getPosition() < memoList.size()) {
                MemoManager.deleteMemo(this, novel.getLien(), m);
                memoList.remove(m);
                memoListAffichee.remove(m);
            }
        }

        // Réindexation finale sans "trous" pour la prochaine ouverture de la page
        int positionLogique = 1;
        for (Memo m : memoList) {
            if (m.isEmpty()) continue;

            m.setPosition(positionLogique);
            MemoManager.saveMemo(this, novel.getLien(), m);
            positionLogique++;
        }
    }
}