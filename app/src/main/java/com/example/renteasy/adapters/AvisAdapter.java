package com.example.renteasy.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RatingBar;
import android.widget.TextView;

import com.example.renteasy.R;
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
        ((TextView) v.findViewById(R.id.txtAvisInitial)).setText(author.substring(0, 1).toUpperCase());
        ((TextView) v.findViewById(R.id.txtAvisAuthor)).setText(author);
        ((TextView) v.findViewById(R.id.txtAvisDate)).setText(fmt.format(new Date(a.date)));
        ((RatingBar) v.findViewById(R.id.ratingAvis)).setRating(a.rating);
        ((TextView) v.findViewById(R.id.txtAvisComment)).setText(a.comment);
        return v;
    }
}
