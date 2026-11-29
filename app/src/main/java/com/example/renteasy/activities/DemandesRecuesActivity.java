package com.example.renteasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.ReservationAdapter;
import com.example.renteasy.models.ReservationItem;

import java.util.ArrayList;
import java.util.List;

public class DemandesRecuesActivity extends AppCompatActivity {

    private ListView lvDemandesRecues;
    private ProgressBar progressBarDemandes;
    private TextView tvDemandesVides;

    private boolean actionEnCours = false;
    private final List<ReservationItem> demandes = new ArrayList<>();
    private ReservationAdapter adapter;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demandes_recues);

        initViews();
        configurerListeners();
        chargerDemandesRecues();
    }

    private void initViews() {
        lvDemandesRecues = findViewById(R.id.lvDemandesRecues);
        progressBarDemandes = findViewById(R.id.progressBarDemandes);
        tvDemandesVides = findViewById(R.id.tvDemandesVides);

        adapter = new ReservationAdapter(
                this,
                demandes,
                true,
                -1,
                new ReservationAdapter.OnDemandeActionListener() {
                    @Override
                    public void onAccepter(ReservationItem item) {
                        confirmerDecision(item, true);
                    }

                    @Override
                    public void onRefuser(ReservationItem item) {
                        confirmerDecision(item, false);
                    }
                }
        );
        lvDemandesRecues.setAdapter(adapter);
    }

    private void configurerListeners() {
        lvDemandesRecues.setOnItemClickListener((parent, view, position, id) -> {
            if (actionEnCours || position < 0 || position >= demandes.size()) {
                return;
            }
            ReservationItem item = demandes.get(position);
            Intent intent = new Intent(DemandesRecuesActivity.this, ReservationDetailActivity.class);
            intent.putExtra("reservationId", item.getReservationId());
            startActivity(intent);
        });
    }

    private void chargerDemandesRecues() {
        progressBarDemandes.setVisibility(View.VISIBLE);
        tvDemandesVides.setVisibility(View.GONE);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            demandes.clear();
            adapter.notifyDataSetChanged();
            progressBarDemandes.setVisibility(View.GONE);
            tvDemandesVides.setVisibility(demandes.isEmpty() ? View.VISIBLE : View.GONE);
        }, 150);
    }

    private void confirmerDecision(ReservationItem item, boolean accepter) {
        if (actionEnCours) {
            return;
        }
        String titre = accepter ? "Confirmer l'acceptation" : "Confirmer le refus";
        String message = accepter
                ? "Accepter cette demande ? Les dates seront bloquées et les demandes concurrentes sur les mêmes dates seront refusées."
                : "Refuser cette demande ?";

        new AlertDialog.Builder(this)
                .setTitle(titre)
                .setMessage(message)
                .setPositiveButton("Confirmer", (dialog, which) -> mettreAJourStatutDemande(item.getReservationId(), accepter))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void mettreAJourStatutDemande(int reservationId, boolean accepter) {
        if (actionEnCours || reservationId <= 0) {
            return;
        }
        actionEnCours = true;
        progressBarDemandes.setVisibility(View.VISIBLE);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            progressBarDemandes.setVisibility(View.GONE);
            actionEnCours = false;
            Toast.makeText(
                    DemandesRecuesActivity.this,
                    accepter ? "Demande acceptée." : "Demande refusée.",
                    Toast.LENGTH_SHORT
            ).show();
            chargerDemandesRecues();
        }, 250);
    }
}