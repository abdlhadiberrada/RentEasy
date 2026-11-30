package com.example.renteasy.activities;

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
import com.example.renteasy.utils.LocalDataStore;
import com.example.renteasy.utils.NavigationHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class DemandesRecuesActivity extends AppCompatActivity {

    private ListView lvDemandesRecues;
    private ProgressBar progressBarDemandes;
    private TextView tvDemandesVides;

    private boolean actionEnCours = false;
    private boolean donneesInitialisees = false;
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
            if (actionEnCours || position < 0 || position >= demandes.size()) return;
            ReservationItem item = demandes.get(position);
            NavigationHelper.toReservationDetail(DemandesRecuesActivity.this, item.getReservationId());
        });
    }

    private void chargerDemandesRecues() {
        progressBarDemandes.setVisibility(View.VISIBLE);
        tvDemandesVides.setVisibility(View.GONE);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (!donneesInitialisees) {
                demandes.add(new ReservationItem(
                        201, 10, "Console PlayStation 5", "Yassine",
                        "20/12/2026 - 23/12/2026", 480.0, "En attente"
                ));
                demandes.add(new ReservationItem(
                        202, 10, "Appareil photo Canon EOS R50", "Salma",
                        "24/12/2026 - 26/12/2026", 300.0, "En attente"
                ));
                donneesInitialisees = true;
            }
            adapter.notifyDataSetChanged();
            progressBarDemandes.setVisibility(View.GONE);
            tvDemandesVides.setVisibility(demandes.isEmpty() ? View.VISIBLE : View.GONE);
        }, 150);
    }

    private void confirmerDecision(ReservationItem item, boolean accepter) {
        if (actionEnCours) return;
        String titre = accepter ? "Confirmer l'acceptation" : "Confirmer le refus";
        String message = accepter
                ? "Accepter cette demande ? Les dates seront bloquées et les demandes concurrentes sur les mêmes dates seront refusées."
                : "Refuser cette demande ?";

        new AlertDialog.Builder(this)
                .setTitle(titre)
                .setMessage(message)
                .setPositiveButton("Confirmer", (dialog, which) -> mettreAJourStatutDemande(item, accepter))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void mettreAJourStatutDemande(ReservationItem target, boolean accepter) {
        if (actionEnCours || target == null) return;
        actionEnCours = true;
        progressBarDemandes.setVisibility(View.VISIBLE);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;

            if (accepter) {
                String dateDebut = "20/12/2026";
                String dateFin = "23/12/2026";
                if (target.getDatesTexte() != null && target.getDatesTexte().contains("-")) {
                    String[] parts = target.getDatesTexte().split("-");
                    if (parts.length == 2) {
                        dateDebut = parts[0].trim();
                        dateFin = parts[1].trim();
                    }
                }
                LocalDataStore.getInstance().addPeriode(
                        1,
                        dateDebut,
                        dateFin,
                        "Réservé (" + target.getObjetTitre() + ")"
                );
            }

            Iterator<ReservationItem> it = demandes.iterator();
            while (it.hasNext()) {
                if (it.next().getReservationId() == target.getReservationId()) {
                    it.remove();
                    break;
                }
            }

            adapter.notifyDataSetChanged();
            progressBarDemandes.setVisibility(View.GONE);
            tvDemandesVides.setVisibility(demandes.isEmpty() ? View.VISIBLE : View.GONE);
            actionEnCours = false;

            Toast.makeText(
                    DemandesRecuesActivity.this,
                    accepter ? "Demande acceptée et dates bloquées." : "Demande refusée.",
                    Toast.LENGTH_SHORT
            ).show();
        }, 250);
    }
}