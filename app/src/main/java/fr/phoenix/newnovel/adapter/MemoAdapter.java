package fr.phoenix.newnovel.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.objet.Memo;

public class MemoAdapter extends RecyclerView.Adapter<MemoAdapter.ViewHolder> {

    private final List<Memo> mData;
    private final OnMemoChangedListener listener;
    private final List<Memo> invalidMemos = new ArrayList<>();

    public interface OnMemoChangedListener {
        void onMemoCreateUpdate(Memo memo);
        void onMemoDelete(Memo memo);
        void onLastRowStartedTyping();
    }

    public MemoAdapter(List<Memo> mData, OnMemoChangedListener listener) {
        this.mData = mData;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.element_list_memo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Memo row = mData.get(position);

        // On retire les anciens TextWatchers pour éviter les fuites de mémoire et les comportements inattendus
        holder.memoNom.removeTextChangedListener(holder.nomWatcher);
        holder.memoDescription.removeTextChangedListener(holder.descriptionWatcher);

        holder.memoNom.setText(row.getNom());
        holder.memoDescription.setText(row.getDescription());

        validateRowVisuals(holder, row);

        holder.nomWatcher = new CustomTextWatcher(row, holder, true);
        holder.descriptionWatcher = new CustomTextWatcher(row, holder, false);

        holder.memoNom.addTextChangedListener(holder.nomWatcher);
        holder.memoDescription.addTextChangedListener(holder.descriptionWatcher);

        View.OnFocusChangeListener focusListener = (v, hasFocus) -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;


            if (!hasFocus) {
                Memo currentMemo = mData.get(currentPos);

                validateRowVisuals(holder, currentMemo);

                boolean isLastRow = (currentPos == mData.size() - 1);
                if (currentMemo.isEmpty() && !isLastRow) {
                    listener.onMemoDelete(currentMemo);
                }
            } else {
                holder.memoNom.setError(null);

                if (v.getParent() != null && v.getParent().getParent() instanceof RecyclerView) {
                    RecyclerView recyclerView = (RecyclerView) v.getParent().getParent();

                    v.postDelayed(() -> {
                        int latestPos = holder.getBindingAdapterPosition();
                        if (latestPos != RecyclerView.NO_POSITION) {
                            recyclerView.smoothScrollToPosition(latestPos);
                        }
                    }, 200);
                }
            }
        };

        holder.memoNom.setOnFocusChangeListener(focusListener);
        holder.memoDescription.setOnFocusChangeListener(focusListener);
    }

    private void validateRowVisuals(ViewHolder holder, Memo current) {
        // Si c'est la ligne vide de fin, pas d'erreur.
        if (current.isEmpty() && current.getNom() != null && current.getNom().isEmpty()) {
            holder.memoNom.setError(null);
            return;
        }

        if (current.getNom() == null || current.getNom().trim().isEmpty()) {
            holder.memoNom.setError("Le nom ne peut pas être vide");
        } else if (isDuplicate(current.getNom(), current)) {
            holder.memoNom.setError("Ce nom existe déjà");
        } else {
            holder.memoNom.setError(null);
        }
    }

    private boolean isDuplicate(String nom, Memo currentMemo) {
        if (nom == null || nom.trim().isEmpty()) return false;
        for (Memo memo : mData) {
            if (!memo.getId().equals(currentMemo.getId()) && nom.equalsIgnoreCase(memo.getNom())) {
                return true;
            }
        }
        return false;
    }

    public void updateInvalidMemosRegistry() {
        invalidMemos.clear();
        for (Memo memo : mData) {
            if (memo.isEmpty()) continue;
            if (memo.getNom() == null || memo.getNom().trim().isEmpty() || isDuplicate(memo.getNom(), memo)) {
                invalidMemos.add(memo);
            }
        }
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        EditText memoNom, memoDescription;
        TextWatcher nomWatcher, descriptionWatcher;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            memoNom = itemView.findViewById(R.id.memoNom);
            memoDescription = itemView.findViewById(R.id.memoDescription);
        }
    }

    private class CustomTextWatcher implements TextWatcher {
        private final Memo memo;
        private final ViewHolder viewHolder;
        private final boolean isNom;

        public CustomTextWatcher(Memo memo, ViewHolder viewHolder, boolean isNom) {
            this.memo = memo;
            this.viewHolder = viewHolder;
            this.isNom = isNom;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (isNom) {
                memo.setNom(s.toString());
            } else {
                memo.setDescription(s.toString());
            }

            updateInvalidMemosRegistry();

            if (!invalidMemos.contains(memo) && !memo.isEmpty()) {
                listener.onMemoCreateUpdate(memo);
            }

            // Déclonage de la création de ligne : on vérifie la position de l'adapter en temps réel
            int currentPos = viewHolder.getBindingAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION && currentPos == mData.size() - 1 && !s.toString().trim().isEmpty()) {
                listener.onLastRowStartedTyping();
            }
        }
    }
}