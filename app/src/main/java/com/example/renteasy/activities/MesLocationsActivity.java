package com.example.renteasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MesLocationsActivity extends AppCompatActivity {

    private TabLayout tabLayoutStatuts;
    private Spinner spinnerFiltreStatut;
    private ListView lvMesLocations;
    private ProgressBar progressBarMesLocations;
    private TextView tvLocationsVides;

    private String roleUtilisateur = "locataire";
    private int reservationIdMiseEnAvant = -1;
    private boolean synchronisationEnCours = false;

    private final String[] statuts = {
            "Tous",
            "En attente",
            "Acceptée",
            "En cours",
            "Terminée",
            "Refusée",
            "Annulée"
    };

    private final List<LocationItem> locations = new ArrayList<>();
    private ReservationAdapter reservationAdapter;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_locations);

        if (getIntent() != null) {
            String roleRecu = getIntent().getStringExtra("role");
            if (roleRecu != null && !roleRecu.trim().isEmpty()) {
                roleUtilisateur = roleRecu.trim();
            }
            reservationIdMiseEnAvant = getIntent().getIntExtra("reservationId", -1);
        }

        initViews();
        configurerFiltres();
        chargerLocations(statuts[0]);
    }

    private void initViews() {
        tabLayoutStatuts = findViewById(R.id.tabLayoutStatuts);
        spinnerFiltreStatut = findViewById(R.id.spinnerFiltreStatut);
        lvMesLocations = findViewById(R.id.lvMesLocations);
        progressBarMesLocations = findViewById(R.id.progressBarMesLocations);
        tvLocationsVides = findViewById(R.id.tvLocationsVides);

        reservationAdapter = new ReservationAdapter(locations);
        lvMesLocations.setAdapter(reservationAdapter);
    }

    private void configurerFiltres() {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuts
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltreStatut.setAdapter(spinnerAdapter);

        for (String statut : statuts) {
            tabLayoutStatuts.addTab(tabLayoutStatuts.newTab().setText(statut));
        }

        tabLayoutStatuts.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (synchronisationEnCours) {
                    return;
                }
                int position = tab.getPosition();
                synchronisationEnCours = true;
                spinnerFiltreStatut.setSelection(position);
                synchronisationEnCours = false;
                chargerLocations(statuts[position]);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        spinnerFiltreStatut.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (synchronisationEnCours) {
                    return;
                }
                synchronisationEnCours = true;
                TabLayout.Tab tab = tabLayoutStatuts.getTabAt(position);
                if (tab != null) {
                    tab.select();
                }
                synchronisationEnCours = false;
                chargerLocations(statuts[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        lvMesLocations.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= locations.size()) {
                return;
            }
            LocationItem item = locations.get(position);
            Intent intent = new Intent(MesLocationsActivity.this, ReservationDetailActivity.class);
            intent.putExtra("reservationId", item.reservationId);
            startActivity(intent);
        });
    }

    private void chargerLocations(String statutFiltre) {
        progressBarMesLocations.setVisibility(View.VISIBLE);
        tvLocationsVides.setVisibility(View.GONE);

        // TODO : remplacer par l'appel API REST (via le package network/) pour récupérer
        // les locations de l'utilisateur selon roleUtilisateur ("locataire" ou "propriétaire"),
        // statutFiltre et l'historique.
        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            locations.clear();

            reservationAdapter.notifyDataSetChanged();
            progressBarMesLocations.setVisibility(View.GONE);
            tvLocationsVides.setVisibility(locations.isEmpty() ? View.VISIBLE : View.GONE);
        }, 150);
    }

    private static class LocationItem {
        final int reservationId;
        final String objet;
        final String dates;
        final double prix;
        final String statut;

        LocationItem(int reservationId, String objet, String dates, double prix, String statut) {
            this.reservationId = reservationId;
            this.objet = objet;
            this.dates = dates;
            this.prix = prix;
            this.statut = statut;
        }
    }

    private class ReservationAdapter extends BaseAdapter {
        private final List<LocationItem> items;

        ReservationAdapter(List<LocationItem> items) {
            this.items = items;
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
            return items.get(position).reservationId;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View row = convertView;
            if (row == null) {
                row = LayoutInflater.from(MesLocationsActivity.this)
                        .inflate(R.layout.item_reservation, parent, false);
            }

            TextView tvObjet = row.findViewById(R.id.tvItemReservationObjet);
            TextView tvDates = row.findViewById(R.id.tvItemReservationDates);
            TextView tvPrix = row.findViewById(R.id.tvItemReservationPrix);
            TextView tvStatut = row.findViewById(R.id.tvItemReservationStatut);

            LocationItem current = items.get(position);
            tvObjet.setText(current.objet);
            tvDates.setText(current.dates);
            tvPrix.setText(String.format(Locale.getDefault(), "%.2f MAD", current.prix));
            tvStatut.setText(current.statut);

            if (current.reservationId == reservationIdMiseEnAvant) {
                row.setBackgroundResource(android.R.drawable.list_selector_background);
            }

            return row;
        }
    }
}