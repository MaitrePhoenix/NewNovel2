package fr.phoenix.newnovel.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.activity.ChapitreActivity;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.storage.ChapitreLuManager;

public class ChapitreAdapter extends RecyclerView.Adapter<ChapitreAdapter.ChapitreViewHolder> {
    private final List<Chapitre> chapitres;

    public ChapitreAdapter(List<Chapitre> chapitres) {
        this.chapitres = chapitres;
    }

    /**
     * Appelée par RecyclerView pour créer les nouveaux éléments de la liste.
     *
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return new ViewHolder
     */
    @NonNull
    @Override
    public ChapitreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.element_list_chapitre, parent, false);
        return new ChapitreViewHolder(view);
    }

    /**
     * Appelée par RecyclerView pour afficher les données à la position spécifiée. Met à jour
     * les différents composant de l'élément de la liste en fonction du chapitre concerné
     * @param holder holder
     * @param position position de l'élément dans la liste
     */
    @Override
    public void onBindViewHolder(@NonNull ChapitreViewHolder holder, int position) {
        Chapitre currentChapitre = chapitres.get(position);
        Context c = holder.itemView.getContext();

        holder.nomChapitre.setText(currentChapitre.getTitre());

        holder.numero.setText(c.getString(R.string.numero_chapitre, currentChapitre.getNumero()));

        if (ChapitreLuManager.estLu(c, currentChapitre)){
            holder.lu.setVisibility(View.VISIBLE);
        }
        else {
            holder.lu.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            ChapitreActivity.chapitreOuvert = currentChapitre;
            Context context = v.getContext();
            context.startActivity(new Intent(context, ChapitreActivity.class));
        });
    }

    /**
     * Retourne la taille de la liste
     *
     * @return taille de la liste
     */
    @Override
    public int getItemCount() {
        return chapitres.size();
    }

    public static class ChapitreViewHolder extends RecyclerView.ViewHolder {
        public TextView lu;
        public TextView nomChapitre;
        public TextView numero;

        public ChapitreViewHolder(@NonNull View itemView) {
            super(itemView);

            lu = itemView.findViewById(R.id.lu);
            nomChapitre = itemView.findViewById(R.id.nomChapitre);
            numero = itemView.findViewById(R.id.numero);
        }
    }
}
