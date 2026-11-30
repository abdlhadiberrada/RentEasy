package com.example.renteasy.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.utils.NavigationHelper;

public class ReservationDetailActivity extends AppCompatActivity {

    private TextView tvDetailObjet;
    private TextView tvDetailDates;
    private TextView tvDetailPrix;
    private TextView tvDetailStatut;
    private TextView tvDetailInterlocuteur;

    private Button btnAnnulerReservation;
    private Button btnRemiseObjet;
    private Button btnMarquerTerminee;
    private Button btnLaisserAvis;
    private Button btnContacter;
    private ProgressBar progressBarDetail;

    private int reservationId = -1;
    private int proprietaireId = 10;
    private String statutActuel = "En attente";
    private boolean actionEnCours = false;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_detail);

        if (getIntent() != null) {
            reservationId = getIntent().getIntExtra("reservationId", getIntent().getIntExtra("idReservation", 104));
        }

        if (reservationId <= 0) {
            Toast.makeText(this, "Réservation introuvable (reservationId invalide).", Toast.LENGTH_LONG).show();
            NavigationHelper.goBack(this);
            return;
        }

        initViews();
        configurerActions();
        chargerDetailReservation();
    }

    private void initViews() {
        tvDetailObjet = findViewById(R.id.tvDetailObjet);
        tvDetailDates = findViewById(R.id.tvDetailDates);
        tvDetailPrix = findViewById(R.id.tvDetailPrix);
        tvDetailStatut = findViewById(R.id.tvDetailStatut);
        tvDetailInterlocuteur = findViewById(R.id.tvDetailInterlocuteur);

        btnAnnulerReservation = findViewById(R.id.btnAnnulerReservation);
        btnRemiseObjet = findViewById(R.id.btnRemiseObjet);
        btnMarquerTerminee = findViewById(R.id.btnMarquerTerminee);
        btnLaisserAvis = findViewById(R.id.btnLaisserAvis);
        btnContacter = findViewById(R.id.btnContacter);

        progressBarDetail = findViewById(R.id.progressBarDetail);
    }

    private void chargerDetailReservation() {
        progressBarDetail.setVisibility(View.VISIBLE);
        setBoutonsActifs(false);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;

            if (reservationId == 102) {
                statutActuel = "Acceptée";
                tvDetailObjet.setText("Objet : Appareil photo Canon EOS R50");
                tvDetailDates.setText("Dates : 02/12/2026 -> 04/12/2026");
                tvDetailPrix.setText("Prix : 300 MAD");
                tvDetailInterlocuteur.setText("Interlocuteur : Khaoula");
            } else if (reservationId == 103) {
                statutActuel = "En cours";
                tvDetailObjet.setText("Objet : Perceuse Bosch");
                tvDetailDates.setText("Dates : 29/11/2026 -> 01/12/2026");
                tvDetailPrix.setText("Prix : 240 MAD");
                tvDetailInterlocuteur.setText("Interlocuteur : Wissal");
            } else if (reservationId == 104) {
                statutActuel = "Terminée";
                tvDetailObjet.setText("Objet : Casque Sony WH-1000XM5");
                tvDetailDates.setText("Dates : 10/11/2026 -> 12/11/2026");
                tvDetailPrix.setText("Prix : 210 MAD");
                tvDetailInterlocuteur.setText("Interlocuteur : Sumayya");
            } else {
                statutActuel = "En attente";
                tvDetailObjet.setText("Objet : Console PlayStation 5 (#" + reservationId + ")");
                tvDetailDates.setText("Dates : 15/12/2026 -> 18/12/2026");
                tvDetailPrix.setText("Prix : 480 MAD");
                tvDetailInterlocuteur.setText("Interlocuteur : Abde El Hadi");
            }

            tvDetailStatut.setText("Statut : " + statutActuel);
            mettreAJourBoutonsSelonStatut();
            setBoutonsActifs(true);
            progressBarDetail.setVisibility(View.GONE);
        }, 150);
    }

    private void mettreAJourBoutonsSelonStatut() {
        boolean peutAnnuler = "En attente".equals(statutActuel)
                || "Acceptée".equals(statutActuel)
                || "En cours".equals(statutActuel);
        btnAnnulerReservation.setVisibility(peutAnnuler ? View.VISIBLE : View.GONE);
        btnRemiseObjet.setVisibility("Acceptée".equals(statutActuel) ? View.VISIBLE : View.GONE);
        btnMarquerTerminee.setVisibility("En cours".equals(statutActuel) ? View.VISIBLE : View.GONE);
        btnLaisserAvis.setVisibility("Terminée".equals(statutActuel) ? View.VISIBLE : View.GONE);
        btnContacter.setVisibility(View.VISIBLE);
    }

    private void setBoutonsActifs(boolean actif) {
        btnAnnulerReservation.setEnabled(actif);
        btnRemiseObjet.setEnabled(actif);
        btnMarquerTerminee.setEnabled(actif);
        btnLaisserAvis.setEnabled(actif);
        btnContacter.setEnabled(actif);
    }

    private void configurerActions() {
        btnAnnulerReservation.setOnClickListener(v -> {
            if (actionEnCours) return;
            new AlertDialog.Builder(this)
                    .setTitle("Confirmation d'annulation")
                    .setMessage("Confirmer l'annulation de cette réservation ?")
                    .setPositiveButton("Confirmer", (dialog, which) -> executerChangementStatut("Annulée"))
                    .setNegativeButton("Non", null)
                    .show();
        });

        btnRemiseObjet.setOnClickListener(v -> {
            if (actionEnCours) return;
            new AlertDialog.Builder(this)
                    .setTitle("Remise de l'objet")
                    .setMessage("Confirmer la remise de l'objet au locataire (statut En cours) ?")
                    .setPositiveButton("Confirmer", (dialog, which) -> executerChangementStatut("En cours"))
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        btnMarquerTerminee.setOnClickListener(v -> {
            if (actionEnCours) return;
            new AlertDialog.Builder(this)
                    .setTitle("Restitution de l'objet")
                    .setMessage("Confirmer la restitution de l'objet et passer au statut Terminée ?")
                    .setPositiveButton("Confirmer", (dialog, which) -> executerChangementStatut("Terminée"))
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        btnLaisserAvis.setOnClickListener(v -> {
            if (actionEnCours) return;
            NavigationHelper.fromReservationDetailToAddAvis(this, reservationId, proprietaireId);
        });

        btnContacter.setOnClickListener(v -> {
            if (actionEnCours) return;
            Toast.makeText(this, "Contacter l'interlocuteur...", Toast.LENGTH_SHORT).show();
        });
    }

    private void executerChangementStatut(String nouveauStatut) {
        actionEnCours = true;
        progressBarDetail.setVisibility(View.VISIBLE);
        setBoutonsActifs(false);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            statutActuel = nouveauStatut;
            tvDetailStatut.setText("Statut : " + statutActuel);
            mettreAJourBoutonsSelonStatut();
            setBoutonsActifs(true);
            progressBarDetail.setVisibility(View.GONE);
            actionEnCours = false;
            Toast.makeText(ReservationDetailActivity.this, "Statut : " + nouveauStatut, Toast.LENGTH_SHORT).show();
        }, 250);
    }
}