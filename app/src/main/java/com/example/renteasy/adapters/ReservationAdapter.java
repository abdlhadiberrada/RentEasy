package com.example.renteasy.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.renteasy.R;
import com.example.renteasy.models.ReservationItem;

import java.util.List;
import java.util.Locale;

public class ReservationAdapter extends BaseAdapter {

    public interface OnDemandeActionListener {
        void onAccepter(ReservationItem item);
        void onRefuser(ReservationItem item);
    }

    private final Context context;
    private final List<ReservationItem> items;
    private final boolean afficherActionsDemande;
    private final int reservationIdMiseEnAvant;
    private final OnDemandeActionListener actionListener;

    public ReservationAdapter(
            Context context,
            List<ReservationItem> items,
            boolean afficherActionsDemande,
            int reservationIdMiseEnAvant,
            OnDemandeActionListener actionListener
    ) {
        this.context = context;
        this.items = items;
        this.afficherActionsDemande = afficherActionsDemande;
        this.reservationIdMiseEnAvant = reservationIdMiseEnAvant;
        this.actionListener = actionListener;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).getReservationId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.item_reservation, parent, false);
        }

        TextView tvObjet = row.findViewById(R.id.tvItemReservationObjet);
        TextView tvDates = row.findViewById(R.id.tvItemReservationDates);
        TextView tvInterlocuteur = row.findViewById(R.id.tvItemReservationInterlocuteur);
        TextView tvPrix = row.findViewById(R.id.tvItemReservationPrix);
        TextView tvStatut = row.findViewById(R.id.tvItemReservationStatut);
        View layoutActions = row.findViewById(R.id.layoutItemReservationActions);
        Button btnAccepter = row.findViewById(R.id.btnItemAccepter);
        Button btnRefuser = row.findViewById(R.id.btnItemRefuser);

        ReservationItem current = items.get(position);
        tvObjet.setText(current.getObjetTitre());
        tvDates.setText(current.getDatesTexte());
        tvInterlocuteur.setText(current.getInterlocuteurNom());
        tvPrix.setText(String.format(Locale.getDefault(), "%.0f MAD", current.getPrixTotal()));
        tvStatut.setText(current.getStatut());

        if (afficherActionsDemande && "En attente".equalsIgnoreCase(current.getStatut())) {
            layoutActions.setVisibility(View.VISIBLE);
            btnAccepter.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onAccepter(current);
                }
            });
            btnRefuser.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onRefuser(current);
                }
            });
        } else {
            layoutActions.setVisibility(View.GONE);
        }

        if (current.getReservationId() == reservationIdMiseEnAvant) {
            row.setBackgroundResource(android.R.drawable.list_selector_background);
        }

        return row;
    }
}