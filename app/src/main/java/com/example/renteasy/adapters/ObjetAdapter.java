package com.example.renteasy.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.renteasy.R;
import com.example.renteasy.models.ObjetItem;

import java.util.List;

public class ObjetAdapter extends ArrayAdapter<ObjetItem> {

    public ObjetAdapter(@NonNull Context context, @NonNull List<ObjetItem> objets) {
        super(context, 0, objets);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_objet, parent, false);
        }

        ObjetItem objet = getItem(position);
        if (objet != null) {
            ImageView imgObjet = itemView.findViewById(R.id.imgItemObjet);
            TextView tvTitre = itemView.findViewById(R.id.tvItemTitre);
            TextView tvCategorieVille = itemView.findViewById(R.id.tvItemCategorieVille);
            TextView tvPrix = itemView.findViewById(R.id.tvItemPrix);
            RatingBar ratingNote = itemView.findViewById(R.id.ratingItemNote);

            tvTitre.setText(objet.getTitre());
            tvCategorieVille.setText(objet.getCategorie() + " • " + objet.getVille());
            tvPrix.setText((int) objet.getPrixParJour() + " MAD / jour");
            ratingNote.setRating((float) objet.getNoteMoyenne());

            String photoUrl = objet.getPhotoUrl();
            if (photoUrl != null && !photoUrl.isEmpty()) {
                try {
                    imgObjet.setImageURI(Uri.parse(photoUrl));
                } catch (Exception e) {
                    imgObjet.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else if (objet.getImageResId() != 0) {
                imgObjet.setImageResource(objet.getImageResId());
            } else {
                imgObjet.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        return itemView;
    }
}