package com.example.renteasy.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.ReservationAdapter;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.ReservationItem;
import com.example.renteasy.utils.NavigationHelper;

import java.util.ArrayList;
import java.util.List;

public class DemandesRecuesActivity extends AppCompatActivity {

    private ProgressBar progressBarDemandes;
    private TextView tvDemandesVides;
    private ListView lvDemandesRecues;

    private final List<ReservationItem> demandes = new ArrayList<>();
    private ReservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demandes_recues);

        progressBarDemandes = findViewById(R.id.progressBarDemandes);
        tvDemandesVides = findViewById(R.id.tvDemandesVides);
        lvDemandesRecues = findViewById(R.id.lvDemandesRecues);

        adapter = new ReservationAdapter(
                this,
                demandes,
                true,
                -1,
                new ReservationAdapter.OnDemandeActionListener() {
                    @Override
                    public void onAccepter(ReservationItem item) {
                        DatabaseHelper.getInstance(DemandesRecuesActivity.this)
                                .updateReservationStatut(item.getReservationId(), "Acceptée");
                        Toast.makeText(DemandesRecuesActivity.this,
                                "Demande acceptée ! Dates bloquées automatiquement.", Toast.LENGTH_SHORT).show();
                        chargerDemandesRecues();
                    }

                    @Override
                    public void onRefuser(ReservationItem item) {
                        DatabaseHelper.getInstance(DemandesRecuesActivity.this)
                                .updateReservationStatut(item.getReservationId(), "Refusée");
                        Toast.makeText(DemandesRecuesActivity.this,
                                "Demande refusée.", Toast.LENGTH_SHORT).show();
                        chargerDemandesRecues();
                    }
                }
        );

        lvDemandesRecues.setAdapter(adapter);
        lvDemandesRecues.setOnItemClickListener((parent, view, position, id) -> {
            ReservationItem item = demandes.get(position);
            NavigationHelper.toReservationDetail(this, item.getReservationId());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerDemandesRecues();
    }

    private void chargerDemandesRecues() {
        progressBarDemandes.setVisibility(View.VISIBLE);
        int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);

        demandes.clear();
        if (currentUserId > 0) {
            demandes.addAll(DatabaseHelper.getInstance(this)
                    .getDemandesRecuesForProprietaire(currentUserId));
        }
        adapter.notifyDataSetChanged();

        progressBarDemandes.setVisibility(View.GONE);
        tvDemandesVides.setVisibility(demandes.isEmpty() ? View.VISIBLE : View.GONE);
        lvDemandesRecues.setVisibility(demandes.isEmpty() ? View.GONE : View.VISIBLE);
    }
}