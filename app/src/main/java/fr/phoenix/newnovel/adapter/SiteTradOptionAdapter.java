package fr.phoenix.newnovel.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.activity.ListNovelActivity;
import fr.phoenix.newnovel.activity.NovelActivity;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.objet.SiteTrad;
import fr.phoenix.newnovel.storage.SettingsManager;

public class SiteTradOptionAdapter extends RecyclerView.Adapter<SiteTradOptionAdapter.SiteTradViewHolder> {
    private final List<SiteTrad> listSiteTrad;

    public SiteTradOptionAdapter(List<SiteTrad> novelList) {
        this.listSiteTrad = novelList;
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
    public SiteTradViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.element_list_sitetrad_option, parent, false);
        return new SiteTradViewHolder(view);
    }

    /**
     * Appelée par RecyclerView pour afficher les données à la position spécifiée. Met à jour
     * les différents composant de l'élément de la liste en fonction du sitetrad concerné
     * @param holder holder
     * @param position position de l'élément dans la liste
     */
    @Override
    public void onBindViewHolder(@NonNull SiteTradViewHolder holder, int position) {
        SiteTrad currentSiteTrad = listSiteTrad.get(position);

        holder.checkBox.setText(currentSiteTrad.getNom());

        if (!SettingsManager.isSiteTradExclu(holder.checkBox.getContext(), currentSiteTrad)){
            holder.checkBox.setChecked(true);
        }

        holder.checkBox.setOnClickListener(v -> {
            if (holder.checkBox.isChecked()){
                SettingsManager.removeSiteTradExclu(holder.checkBox.getContext(), currentSiteTrad);
                notifyDataSetChanged();
                ListNovelActivity.rechargerListeNovels = true;
            }
            else {
                SettingsManager.addSiteTradExclu(holder.checkBox.getContext(), currentSiteTrad);
                notifyDataSetChanged();
                ListNovelActivity.rechargerListeNovels = true;
            }
        });
    }

    /**
     * Retourne la taille de la liste
     *
     * @return taille de la liste
     */
    @Override
    public int getItemCount() {
        return listSiteTrad.size();
    }

    public static class SiteTradViewHolder extends RecyclerView.ViewHolder {
        public CheckBox checkBox;

        public SiteTradViewHolder(@NonNull View itemView) {
            super(itemView);

            checkBox = itemView.findViewById(R.id.checkbox_sitetrad_option);
        }
    }
}
