package com.example.renteasy.adapters;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.Avis;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AvisAdapter extends ArrayAdapter<Avis> {

    private final LayoutInflater inflater;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);

    public AvisAdapter(Context context, List<Avis> data) {
        super(context, 0, data);
        inflater = LayoutInflater.from(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView : inflater.inflate(R.layout.item_avis, parent, false);
        Avis a = getItem(position);
        if (a == null) return v;

        String author = (a.author == null || a.author.isEmpty()) ? "Utilisateur" : a.author;
        TextView txtInitial = v.findViewById(R.id.txtAvisInitial);
        ImageView imgAvatar = v.findViewById(R.id.imgAvisAvatar);

        txtInitial.setText(author.substring(0, 1).toUpperCase());
        ((TextView) v.findViewById(R.id.txtAvisAuthor)).setText(author);
        ((TextView) v.findViewById(R.id.txtAvisDate)).setText(fmt.format(new Date(a.date)));
        ((RatingBar) v.findViewById(R.id.ratingAvis)).setRating(a.rating);
        ((TextView) v.findViewById(R.id.txtAvisComment)).setText(a.comment);

        String photoUrl = trouverPhotoAuteur(author);
        if (imgAvatar != null && photoUrl != null && !photoUrl.isEmpty()) {
            try {
                imgAvatar.setImageURI(Uri.parse(photoUrl));
                imgAvatar.setVisibility(View.VISIBLE);
                txtInitial.setVisibility(View.GONE);
            } catch (Exception e) {
                imgAvatar.setVisibility(View.GONE);
                txtInitial.setVisibility(View.VISIBLE);
            }
        } else {
            if (imgAvatar != null) imgAvatar.setVisibility(View.GONE);
            txtInitial.setVisibility(View.VISIBLE);
        }

        return v;
    }

    private String trouverPhotoAuteur(String authorName) {
        Cursor c = null;
        try {
            SQLiteDatabase db = DatabaseHelper.getInstance(getContext()).getReadableDatabase();
            c = db.rawQuery("SELECT * FROM users", null);
            int idxName = -1;
            int idxPhoto = -1;
            for (int i = 0; i < c.getColumnCount(); i++) {
                String col = c.getColumnName(i).toLowerCase(Locale.ROOT);
                if (col.contains("nom") || col.contains("name")) idxName = i;
                if (col.contains("photo") || col.contains("avatar") || col.contains("image")) idxPhoto = i;
            }
            if (idxName != -1 && idxPhoto != -1) {
                while (c.moveToNext()) {
                    String name = c.getString(idxName);
                    if (name != null && name.trim().equalsIgnoreCase(authorName.trim())) {
                        return c.getString(idxPhoto);
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
        return null;
    }
}