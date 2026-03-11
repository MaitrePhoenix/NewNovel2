package fr.phoenix.newnovel.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.activity.NovelActivity;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.storage.DownloadManager;

public class NovelHorsLigneAdapter extends RecyclerView.Adapter<NovelHorsLigneAdapter.NovelViewHolder> {
    private final List<Novel> novelList;

    public NovelHorsLigneAdapter(List<Novel> novelList) {
        this.novelList = novelList;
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
    public NovelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.element_list_novel, parent, false);
        return new NovelViewHolder(view);
    }

    /**
     * Appelée par RecyclerView pour afficher les données à la position spécifiée. Met à jour
     * les différents composant de l'élément de la liste en fonction du novel concerné
     * @param holder holder
     * @param position position de l'élément dans la liste
     */
    @Override
    public void onBindViewHolder(@NonNull NovelViewHolder holder, int position) {
        Novel currentNovel = novelList.get(position);

        holder.nomNovel.setText(currentNovel.getNom());

        holder.siteTrad.setText(currentNovel.getSiteTrad().getNom());

        Glide.with(holder.itemView.getContext())
                .asBitmap()
                .load(currentNovel.getImageData())
                .into(holder.imageNovel);

        holder.itemView.setOnClickListener(v -> {
            NovelActivity.novelOuvert = currentNovel;
            Context context = v.getContext();
            context.startActivity(new Intent(context, NovelActivity.class));
        });

        holder.itemView.setOnLongClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
            builder.setMessage(v.getContext().getString(R.string.text_supprimer_telechargement, currentNovel.getNom()))
                    .setTitle(R.string.supprimer)
                    .setPositiveButton(R.string.valider, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            DownloadManager.deleteNovelDownloads(v.getContext(), currentNovel);
                            novelList.remove(currentNovel);
                            notifyDataSetChanged();
                        }
                    })
                    .setNegativeButton(R.string.annuler, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {

                        }
                    });
            AlertDialog dialog = builder.create();
            dialog.show();
            return false;
        });
    }

    /**
     * Retourne la taille de la liste
     *
     * @return taille de la liste
     */
    @Override
    public int getItemCount() {
        return novelList.size();
    }

    public static class NovelViewHolder extends RecyclerView.ViewHolder {

        public ImageView imageNovel;
        public TextView nomNovel;
        public TextView siteTrad;

        public NovelViewHolder(@NonNull View itemView) {
            super(itemView);

            imageNovel = itemView.findViewById(R.id.imageNovel);
            nomNovel = itemView.findViewById(R.id.nomNovel);
            siteTrad = itemView.findViewById(R.id.siteTrad);
        }
    }
}
