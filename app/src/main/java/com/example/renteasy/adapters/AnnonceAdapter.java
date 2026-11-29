package com.example.renteasy.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.renteasy.R;
import com.example.renteasy.models.Annonce;

import java.util.List;

public class AnnonceAdapter extends RecyclerView.Adapter<AnnonceAdapter.AnnonceViewHolder> {

    public interface OnAnnonceActionListener {
        void onEditClick(Annonce annonce);
        void onGererDatesClick(Annonce annonce);
        void onToggleStatutClick(Annonce annonce, int position);
        void onDeleteClick(Annonce annonce, int position);
    }

    private final Context context;
    private final List<Annonce> annonceList;
    private final OnAnnonceActionListener listener;

    public AnnonceAdapter(Context context, List<Annonce> annonceList, OnAnnonceActionListener listener) {
        this.context = context;
        this.annonceList = annonceList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AnnonceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_annonce, parent, false);
        return new AnnonceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnnonceViewHolder holder, int position) {
        Annonce annonce = annonceList.get(position);
        holder.tvTitre.setText(annonce.getTitre());
        holder.tvPrix.setText(String.format("%.0f MAD/jour", annonce.getPrixParJour()));
        holder.tvCategorie.setText(annonce.getCategorie());
        holder.tvStatut.setText(annonce.getStatut());

        // Affichage de la photo caméra ou galerie
        if (annonce.getPhotoUrl() != null && !annonce.getPhotoUrl().isEmpty()) {
            holder.ivPhoto.setImageURI(null);
            holder.ivPhoto.setImageURI(Uri.parse(annonce.getPhotoUrl()));
        } else {
            holder.ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        if ("Disponible".equalsIgnoreCase(annonce.getStatut())) {
            holder.tvStatut.setBackgroundColor(ContextCompat.getColor(context, R.color.status_green_bg));
            holder.tvStatut.setTextColor(ContextCompat.getColor(context, R.color.status_green));
        } else {
            holder.tvStatut.setBackgroundColor(ContextCompat.getColor(context, R.color.status_red_bg));
            holder.tvStatut.setTextColor(ContextCompat.getColor(context, R.color.status_red));
        }

        holder.itemView.setOnClickListener(v -> listener.onEditClick(annonce));

        View.OnClickListener menuTrigger = v -> showPopupMenu(v, annonce, holder.getAdapterPosition());
        holder.btnMore.setOnClickListener(menuTrigger);
        holder.itemView.setOnLongClickListener(v -> {
            showPopupMenu(holder.btnMore, annonce, holder.getAdapterPosition());
            return true;
        });
    }

    private void showPopupMenu(View anchor, Annonce annonce, int position) {
        PopupMenu popup = new PopupMenu(context, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_annonce_context, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_edit_annonce) {
                listener.onEditClick(annonce);
                return true;
            } else if (id == R.id.action_gerer_dates) {
                listener.onGererDatesClick(annonce);
                return true;
            } else if (id == R.id.action_toggle_statut) {
                listener.onToggleStatutClick(annonce, position);
                return true;
            } else if (id == R.id.action_delete_annonce) {
                listener.onDeleteClick(annonce, position);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return annonceList.size();
    }

    static class AnnonceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvTitre, tvPrix, tvStatut, tvCategorie;
        ImageButton btnMore;

        public AnnonceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivAnnoncePhoto);
            tvTitre = itemView.findViewById(R.id.tvAnnonceTitre);
            tvPrix = itemView.findViewById(R.id.tvAnnoncePrix);
            tvStatut = itemView.findViewById(R.id.tvAnnonceStatut);
            tvCategorie = itemView.findViewById(R.id.tvAnnonceCategorie);
            btnMore = itemView.findViewById(R.id.btnAnnonceMore);
        }
    }
}