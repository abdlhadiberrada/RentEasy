package com.example.renteasy.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.ReservationAdapter;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.ReservationItem;
import com.example.renteasy.utils.NavigationHelper;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class MesLocationsActivity extends AppCompatActivity {

    private TabLayout tabLayoutStatuts;
    private Spinner spinnerFiltreStatut;
    private ProgressBar progressBarMesLocations;
    private TextView tvLocationsVides;
    private ListView lvMesLocations;

    private final List<ReservationItem> locationsAffichees = new ArrayList<>();
    private ReservationAdapter adapter;
    private String filtreActif = "Tous";
    private int highlightedReservationId = -1;

    private final String[] statuts = {"Tous", "En attente", "Acceptée", "En cours", "Terminée", "Refusée", "Annulée"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_locations);

        if (getIntent() != null) {
            highlightedReservationId = getIntent().getIntExtra("reservationId", -1);
        }

        initialiserVues();
        configurerFiltres();
    }

    @Override
    protected void onResume() {
        super.onResume();
        appliquerFiltre(filtreActif);
    }

    private void initialiserVues() {
        tabLayoutStatuts = findViewById(R.id.tabLayoutStatuts);
        spinnerFiltreStatut = findViewById(R.id.spinnerFiltreStatut);
        progressBarMesLocations = findViewById(R.id.progressBarMesLocations);
        tvLocationsVides = findViewById(R.id.tvLocationsVides);
        lvMesLocations = findViewById(R.id.lvMesLocations);

        adapter = new ReservationAdapter(
                this,
                locationsAffichees,
                false,
                highlightedReservationId,
                null
        );

        lvMesLocations.setAdapter(adapter);
        lvMesLocations.setOnItemClickListener((parent, view, position, id) -> {
            ReservationItem item = locationsAffichees.get(position);
            NavigationHelper.fromMesLocationsToDetail(this, item.getReservationId());
        });
    }

    private void configurerFiltres() {
        for (String s : statuts) {
            tabLayoutStatuts.addTab(tabLayoutStatuts.newTab().setText(s));
        }

        tabLayoutStatuts.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos >= 0 && pos < statuts.length) {
                    if (spinnerFiltreStatut.getSelectedItemPosition() != pos) {
                        spinnerFiltreStatut.setSelection(pos);
                    }
                    appliquerFiltre(statuts[pos]);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuts
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltreStatut.setAdapter(spinnerAdapter);

        spinnerFiltreStatut.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TabLayout.Tab tab = tabLayoutStatuts.getTabAt(position);
                if (tab != null && !tab.isSelected()) {
                    tab.select();
                }
                appliquerFiltre(statuts[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void appliquerFiltre(String statut) {
        filtreActif = statut;
        progressBarMesLocations.setVisibility(View.VISIBLE);

        int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);

        locationsAffichees.clear();
        if (currentUserId > 0) {
            locationsAffichees.addAll(DatabaseHelper.getInstance(this)
                    .getLocationsForLocataire(currentUserId, statut));
        }

        adapter.notifyDataSetChanged();
        progressBarMesLocations.setVisibility(View.GONE);
        tvLocationsVides.setVisibility(locationsAffichees.isEmpty() ? View.VISIBLE : View.GONE);
        lvMesLocations.setVisibility(locationsAffichees.isEmpty() ? View.GONE : View.VISIBLE);
    }
}