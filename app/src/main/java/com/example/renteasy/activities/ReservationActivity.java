package com.example.renteasy.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.models.PeriodeIndisponible;
import com.example.renteasy.utils.NavigationHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReservationActivity extends AppCompatActivity {

    private CalendarView calendarViewReservation;
    private TextView tvDateDebut;
    private TextView tvDateFin;
    private ListView lvPeriodesIndisponibles;
    private TextView tvPrixTotal;
    private Button btnEnvoyerDemande;
    private ProgressBar progressBarReservation;

    private final List<PeriodeIndisponible> periodesIndisponibles = new ArrayList<>();
    private final List<String> periodesStrings = new ArrayList<>();
    private ArrayAdapter<String> periodesAdapter;

    private int objetId = -1;
    private int proprietaireId = -1;
    private double prixParJour = 0.0;

    private Calendar calDebut = null;
    private Calendar calFin = null;
    private double prixTotalCalcule = 0.0;

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        sdf.setLenient(false);
        initialiserVues();

        if (getIntent() != null) {
            objetId = getIntent().getIntExtra("objetId", -1);
        }

        chargerInfosObjetDepuisSQLite();
        configurerEvenements();
    }

    private void initialiserVues() {
        calendarViewReservation = findViewById(R.id.calendarViewReservation);
        tvDateDebut = findViewById(R.id.tvDateDebut);
        tvDateFin = findViewById(R.id.tvDateFin);
        lvPeriodesIndisponibles = findViewById(R.id.lvPeriodesIndisponibles);
        tvPrixTotal = findViewById(R.id.tvPrixTotal);
        btnEnvoyerDemande = findViewById(R.id.btnEnvoyerDemande);
        progressBarReservation = findViewById(R.id.progressBarReservation);

        periodesAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                periodesStrings
        );
        lvPeriodesIndisponibles.setAdapter(periodesAdapter);
    }

    private void chargerInfosObjetDepuisSQLite() {
        progressBarReservation.setVisibility(View.VISIBLE);
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        Annonce annonce = db.getAnnonceById(objetId);
        if (annonce != null) {
            prixParJour = annonce.getPrixParJour();
            proprietaireId = annonce.getProprietaireId();
            setTitle("Réserver : " + annonce.getTitre());
        }

        periodesIndisponibles.clear();
        periodesStrings.clear();
        periodesIndisponibles.addAll(db.getPeriodesForObjet(objetId));

        if (periodesIndisponibles.isEmpty()) {
            periodesStrings.add("Aucune période bloquée pour le moment.");
        } else {
            for (PeriodeIndisponible p : periodesIndisponibles) {
                periodesStrings.add("Du " + p.getDateDebut() + " au " + p.getDateFin() + " (" + p.getMotif() + ")");
            }
        }
        periodesAdapter.notifyDataSetChanged();
        progressBarReservation.setVisibility(View.GONE);
    }

    private void configurerEvenements() {
        calendarViewReservation.setMinDate(System.currentTimeMillis() - 1000);
        calendarViewReservation.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 0, 0, 0);
            chosen.set(Calendar.MILLISECOND, 0);

            if (calDebut == null || (calDebut != null && calFin != null)) {
                calDebut = chosen;
                calFin = null;
                tvDateDebut.setText("Date début : " + sdf.format(calDebut.getTime()));
                tvDateFin.setText("Date fin : --/--/----");
                tvPrixTotal.setText("Prix total : 0 MAD");
            } else {
                if (chosen.before(calDebut)) {
                    calDebut = chosen;
                    tvDateDebut.setText("Date début : " + sdf.format(calDebut.getTime()));
                } else {
                    calFin = chosen;
                    tvDateFin.setText("Date fin : " + sdf.format(calFin.getTime()));
                    recalculerEtVerifierDates(true);
                }
            }
        });

        tvDateDebut.setOnClickListener(v -> ouvrirDatePicker(true));
        tvDateFin.setOnClickListener(v -> ouvrirDatePicker(false));
        btnEnvoyerDemande.setOnClickListener(v -> validerEtEnvoyerReservation());
    }

    private void ouvrirDatePicker(boolean estDateDebut) {
        Calendar base = Calendar.getInstance();
        if (estDateDebut && calDebut != null) {
            base = (Calendar) calDebut.clone();
        } else if (!estDateDebut && calFin != null) {
            base = (Calendar) calFin.clone();
        } else if (!estDateDebut && calDebut != null) {
            base = (Calendar) calDebut.clone();
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selection = Calendar.getInstance();
                    selection.set(year, month, dayOfMonth, 0, 0, 0);
                    selection.set(Calendar.MILLISECOND, 0);

                    if (estDateDebut) {
                        calDebut = selection;
                        tvDateDebut.setText("Date début : " + sdf.format(calDebut.getTime()));
                        if (calFin != null && calFin.before(calDebut)) {
                            calFin = null;
                            tvDateFin.setText("Date fin : --/--/----");
                        }
                    } else {
                        calFin = selection;
                        tvDateFin.setText("Date fin : " + sdf.format(calFin.getTime()));
                    }
                    recalculerEtVerifierDates(true);
                },
                base.get(Calendar.YEAR),
                base.get(Calendar.MONTH),
                base.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private boolean recalculerEtVerifierDates(boolean showToastOnError) {
        prixTotalCalcule = 0.0;

        if (calDebut == null || calFin == null) {
            tvPrixTotal.setText("Prix total : 0 MAD");
            if (showToastOnError) {
                Toast.makeText(this, "Veuillez sélectionner une date de début et une date de fin.", Toast.LENGTH_SHORT).show();
            }
            return false;
        }

        if (calFin.before(calDebut)) {
            tvPrixTotal.setText("Prix total : 0 MAD");
            if (showToastOnError) {
                Toast.makeText(this, "La date de fin doit être >= à la date de début.", Toast.LENGTH_SHORT).show();
            }
            return false;
        }

        PeriodeIndisponible conflit = verifierChevauchement(calDebut.getTime(), calFin.getTime());
        if (conflit != null) {
            tvPrixTotal.setText("Dates indisponibles !");
            if (showToastOnError) {
                Toast.makeText(this, "Conflit avec période indisponible ("
                        + conflit.getDateDebut() + " au " + conflit.getDateFin() + ")", Toast.LENGTH_LONG).show();
            }
            return false;
        }

        long diffMillis = calFin.getTimeInMillis() - calDebut.getTimeInMillis();
        int jours = (int) (diffMillis / (1000L * 60 * 60 * 24)) + 1;
        prixTotalCalcule = jours * prixParJour;

        tvPrixTotal.setText(String.format(Locale.FRANCE, "Prix total (%d j) : %.0f MAD", jours, prixTotalCalcule));
        return true;
    }

    private PeriodeIndisponible verifierChevauchement(Date debutDemande, Date finDemande) {
        for (PeriodeIndisponible periode : periodesIndisponibles) {
            try {
                Date dIndispo = sdf.parse(periode.getDateDebut());
                Date fIndispo = sdf.parse(periode.getDateFin());
                if (dIndispo != null && fIndispo != null) {
                    if (!finDemande.before(dIndispo) && !debutDemande.after(fIndispo)) {
                        return periode;
                    }
                }
            } catch (ParseException ignored) {
            }
        }
        return null;
    }

    private void validerEtEnvoyerReservation() {
        int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);
        if (currentUserId <= 0) {
            Toast.makeText(this, "Veuillez vous connecter d'abord", Toast.LENGTH_SHORT).show();
            NavigationHelper.fromMainToLogin(this);
            return;
        }

        if (currentUserId == proprietaireId) {
            Toast.makeText(this, "Vous ne pouvez pas réserver votre propre objet.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!recalculerEtVerifierDates(true)) {
            return;
        }

        long resId = DatabaseHelper.getInstance(this).createReservation(
                objetId,
                currentUserId,
                proprietaireId,
                sdf.format(calDebut.getTime()),
                sdf.format(calFin.getTime()),
                prixTotalCalcule
        );

        if (resId > 0) {
            Toast.makeText(this, "Demande de réservation envoyée !", Toast.LENGTH_LONG).show();
            NavigationHelper.fromReservationToMesLocations(this, (int) resId);
        } else {
            Toast.makeText(this, "Erreur lors de la réservation.", Toast.LENGTH_SHORT).show();
        }
    }
}