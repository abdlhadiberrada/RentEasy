package com.example.renteasy.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.example.renteasy.models.ReservationItem;
import com.example.renteasy.utils.NavigationHelper;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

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

    private final List<ReservationItem> toutesLesLocations = new ArrayList<>();
    private final List<ReservationItem> locations = new ArrayList<>();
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
        initialiserDonneesDemo();
        configurerFiltres();
        chargerLocations(statuts[0]);
    }

    private void initViews() {
        tabLayoutStatuts = findViewById(R.id.tabLayoutStatuts);
        spinnerFiltreStatut = findViewById(R.id.spinnerFiltreStatut);
        lvMesLocations = findViewById(R.id.lvMesLocations);
        progressBarMesLocations = findViewById(R.id.progressBarMesLocations);
        tvLocationsVides = findViewById(R.id.tvLocationsVides);

        reservationAdapter = new ReservationAdapter(
                this,
                locations,
                false,
                reservationIdMiseEnAvant,
                null
        );
        lvMesLocations.setAdapter(reservationAdapter);
    }

    private void initialiserDonneesDemo() {
        toutesLesLocations.clear();
        if (reservationIdMiseEnAvant > 0) {
            toutesLesLocations.add(new ReservationItem(
                    reservationIdMiseEnAvant, 10, "Console PlayStation 5", "Abde El Hadi",
                    "15/12/2026 - 18/12/2026", 480.0, "En attente"
            ));
        }
        toutesLesLocations.add(new ReservationItem(
                102, 10, "Appareil photo Canon EOS R50", "Khaoula",
                "02/12/2026 - 04/12/2026", 300.0, "Acceptée"
        ));
        toutesLesLocations.add(new ReservationItem(
                103, 10, "Perceuse Bosch", "Wissal",
                "29/11/2026 - 01/12/2026", 240.0, "En cours"
        ));
        toutesLesLocations.add(new ReservationItem(
                104, 10, "Casque Sony WH-1000XM5", "Sumayya",
                "10/11/2026 - 12/11/2026", 210.0, "Terminée"
        ));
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
                if (synchronisationEnCours) return;
                int position = tab.getPosition();
                synchronisationEnCours = true;
                spinnerFiltreStatut.setSelection(position);
                synchronisationEnCours = false;
                chargerLocations(statuts[position]);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        spinnerFiltreStatut.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (synchronisationEnCours) return;
                synchronisationEnCours = true;
                TabLayout.Tab tab = tabLayoutStatuts.getTabAt(position);
                if (tab != null) tab.select();
                synchronisationEnCours = false;
                chargerLocations(statuts[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        lvMesLocations.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= locations.size()) return;
            ReservationItem item = locations.get(position);
            NavigationHelper.fromMesLocationsToDetail(MesLocationsActivity.this, item.getReservationId());
        });
    }

    private void chargerLocations(String statutFiltre) {
        progressBarMesLocations.setVisibility(View.VISIBLE);
        tvLocationsVides.setVisibility(View.GONE);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            locations.clear();
            for (ReservationItem item : toutesLesLocations) {
                if ("Tous".equalsIgnoreCase(statutFiltre) || item.getStatut().equalsIgnoreCase(statutFiltre)) {
                    locations.add(item);
                }
            }
            reservationAdapter.notifyDataSetChanged();
            progressBarMesLocations.setVisibility(View.GONE);
            tvLocationsVides.setVisibility(locations.isEmpty() ? View.VISIBLE : View.GONE);
        }, 150);
    }
}