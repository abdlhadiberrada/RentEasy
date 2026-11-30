package com.example.renteasy.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.renteasy.R;
import com.example.renteasy.models.ObjetItem;

import java.util.List;

public class FavoriAdapter extends ArrayAdapter<ObjetItem> {

    public interface OnRetirerFavoriListener {
        void onRetirerClick(int position, ObjetItem favori);
    }

    private final OnRetirerFavoriListener retirerListener;

    public FavoriAdapter(@NonNull Context context, @NonNull List<ObjetItem> favoris,
                         @Nullable OnRetirerFavoriListener retirerListener) {
        super(context, 0, favoris);
        this.retirerListener = retirerListener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_favori, parent, false);
        }

        ObjetItem favori = getItem(position);
        if (favori != null) {
            ImageView imgFavori = itemView.findViewById(R.id.imgFavoriObjet);
            TextView tvTitre = itemView.findViewById(R.id.tvFavoriTitre);
            TextView tvVille = itemView.findViewById(R.id.tvFavoriVille);
            TextView tvPrix = itemView.findViewById(R.id.tvFavoriPrix);
            RatingBar ratingNote = itemView.findViewById(R.id.ratingFavoriNote);
            ImageButton btnRetirer = itemView.findViewById(R.id.btnRetirerFavori);

            tvTitre.setText(favori.getTitre());
            tvVille.setText(favori.getVille());
            tvPrix.setText((int) favori.getPrixParJour() + " MAD / jour");
            ratingNote.setRating((float) favori.getNoteMoyenne());

            if (favori.getImageResId() != 0) {
                imgFavori.setImageResource(favori.getImageResId());
            } else {
                imgFavori.setImageDrawable(null);
            }

            btnRetirer.setFocusable(false);
            btnRetirer.setFocusableInTouchMode(false);
            btnRetirer.setOnClickListener(v -> {
                if (retirerListener != null) {
                    retirerListener.onRetirerClick(position, favori);
                }
            });
        }

        return itemView;
    }
}