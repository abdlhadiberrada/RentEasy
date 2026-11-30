package com.example.renteasy.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.PeriodeIndisponibleAdapter;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.models.PeriodeIndisponible;
import com.example.renteasy.utils.LocalDataStore;
import com.example.renteasy.utils.NavigationHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class ReservationActivity extends AppCompatActivity {

    private CalendarView calendarViewReservation;
    private TextView tvDateDebut;
    private TextView tvDateFin;
    private TextView tvPrixTotal;
    private ListView lvPeriodesIndisponibles;
    private Button btnEnvoyerDemande;
    private ProgressBar progressBarReservation;

    private int objetId = -1;
    private double prixParJour = 0.0;
    private boolean donneesChargees = false;
    private boolean enCoursEnvoi = false;

    private Date dateDebutSelectionnee;
    private Date dateFinSelectionnee;

    private final List<PeriodeIndisponible> periodesIndisponibles = new ArrayList<>();
    private PeriodeIndisponibleAdapter periodeAdapter;

    private final SimpleDateFormat sdfAffichage = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat sdfApi = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        if (getIntent() != null) {
            objetId = getIntent().getIntExtra("objetId", getIntent().getIntExtra("idObjet", 1));
        }

        if (objetId <= 0) {
            Toast.makeText(this, "Objet introuvable (objetId invalide).", Toast.LENGTH_LONG).show();
            NavigationHelper.goBack(this);
            return;
        }

        initViews();
        configurerListeners();
        chargerInfosObjetEtIndisponibilites();
    }

    private void initViews() {
        calendarViewReservation = findViewById(R.id.calendarViewReservation);
        tvDateDebut = findViewById(R.id.tvDateDebut);
        tvDateFin = findViewById(R.id.tvDateFin);
        tvPrixTotal = findViewById(R.id.tvPrixTotal);
        lvPeriodesIndisponibles = findViewById(R.id.lvPeriodesIndisponibles);
        btnEnvoyerDemande = findViewById(R.id.btnEnvoyerDemande);
        progressBarReservation = findViewById(R.id.progressBarReservation);

        btnEnvoyerDemande.setEnabled(false);
        calendarViewReservation.setMinDate(debutJourneeMillis(System.currentTimeMillis()));

        periodeAdapter = new PeriodeIndisponibleAdapter(this, periodesIndisponibles);
        lvPeriodesIndisponibles.setAdapter(periodeAdapter);
    }

    private void configurerListeners() {
        tvDateDebut.setOnClickListener(v -> {
            if (!enCoursEnvoi) {
                ouvrirDatePicker(true);
            }
        });

        tvDateFin.setOnClickListener(v -> {
            if (!enCoursEnvoi) {
                ouvrirDatePicker(false);
            }
        });

        calendarViewReservation.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            if (enCoursEnvoi) {
                return;
            }
            Date dateChoisie = normaliserDate(year, month, dayOfMonth);
            Date aujourdHui = new Date(debutJourneeMillis(System.currentTimeMillis()));

            if (dateChoisie.before(aujourdHui)) {
                Toast.makeText(this, "Les dates passées ne sont pas réservables.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dateDebutSelectionnee == null || dateFinSelectionnee != null) {
                dateDebutSelectionnee = dateChoisie;
                dateFinSelectionnee = null;
                tvDateDebut.setText("Date début : " + sdfAffichage.format(dateDebutSelectionnee));
                tvDateFin.setText("Date fin : --/--/----");
                calculerPrixTotal();
            } else {
                if (dateChoisie.before(dateDebutSelectionnee)) {
                    Toast.makeText(this, "La date de fin ne peut pas précéder la date de début.", Toast.LENGTH_SHORT).show();
                    return;
                }
                dateFinSelectionnee = dateChoisie;
                tvDateFin.setText("Date fin : " + sdfAffichage.format(dateFinSelectionnee));
                calculerPrixTotal();
            }
        });

        btnEnvoyerDemande.setOnClickListener(v -> validerEtEnvoyerDemande());
    }

    private void chargerInfosObjetEtIndisponibilites() {
        progressBarReservation.setVisibility(View.VISIBLE);
        btnEnvoyerDemande.setEnabled(false);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }

            // Lire le tarif réel depuis LocalDataStore si l'objet y est enregistré
            Annonce annonce = LocalDataStore.getInstance().getAnnonceById(objetId);
            double prixApi = (annonce != null && annonce.getPrixParJour() > 0)
                    ? annonce.getPrixParJour()
                    : obtenirPrixDepuisApiMock(objetId);

            // Récupérer les périodes bloquées par le propriétaire dans BloquerDatesActivity + périodes démo
            List<PeriodeIndisponible> listeApi = new ArrayList<>(
                    LocalDataStore.getInstance().getPeriodesForObjet(objetId)
            );
            if (listeApi.isEmpty()) {
                listeApi.addAll(obtenirPeriodesDepuisApiMock(objetId));
            }

            if (prixApi <= 0) {
                progressBarReservation.setVisibility(View.GONE);
                donneesChargees = false;
                Toast.makeText(this, "Impossible de récupérer le tarif de l'objet.", Toast.LENGTH_LONG).show();
                return;
            }

            prixParJour = prixApi;
            donneesChargees = true;

            periodesIndisponibles.clear();
            periodesIndisponibles.addAll(listeApi);
            periodeAdapter.notifyDataSetChanged();

            calculerPrixTotal();
            progressBarReservation.setVisibility(View.GONE);
            btnEnvoyerDemande.setEnabled(true);
        }, 200);
    }

    private void ouvrirDatePicker(boolean estDateDebut) {
        Calendar calendrier = Calendar.getInstance();
        if (estDateDebut && dateDebutSelectionnee != null) {
            calendrier.setTime(dateDebutSelectionnee);
        } else if (!estDateDebut && dateFinSelectionnee != null) {
            calendrier.setTime(dateFinSelectionnee);
        } else if (!estDateDebut && dateDebutSelectionnee != null) {
            calendrier.setTime(dateDebutSelectionnee);
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Date choisie = normaliserDate(year, month, dayOfMonth);
                    Date aujourdHui = new Date(debutJourneeMillis(System.currentTimeMillis()));

                    if (choisie.before(aujourdHui)) {
                        Toast.makeText(this, "Les dates passées ne sont pas réservables.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (estDateDebut) {
                        dateDebutSelectionnee = choisie;
                        tvDateDebut.setText("Date début : " + sdfAffichage.format(dateDebutSelectionnee));
                        if (dateFinSelectionnee != null && dateFinSelectionnee.before(dateDebutSelectionnee)) {
                            dateFinSelectionnee = null;
                            tvDateFin.setText("Date fin : --/--/----");
                        }
                    } else {
                        if (dateDebutSelectionnee != null && choisie.before(dateDebutSelectionnee)) {
                            Toast.makeText(this, "La date de fin ne peut pas précéder la date de début.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        dateFinSelectionnee = choisie;
                        tvDateFin.setText("Date fin : " + sdfAffichage.format(dateFinSelectionnee));
                    }

                    calendarViewReservation.setDate(choisie.getTime(), true, true);
                    calculerPrixTotal();
                },
                calendrier.get(Calendar.YEAR),
                calendrier.get(Calendar.MONTH),
                calendrier.get(Calendar.DAY_OF_MONTH)
        );

        long minMillis = debutJourneeMillis(System.currentTimeMillis());
        if (!estDateDebut && dateDebutSelectionnee != null) {
            minMillis = Math.max(minMillis, dateDebutSelectionnee.getTime());
        }
        dialog.getDatePicker().setMinDate(minMillis);
        dialog.show();
    }

    private void calculerPrixTotal() {
        if (!donneesChargees || prixParJour <= 0) {
            tvPrixTotal.setText("Prix total : -- MAD");
            return;
        }
        if (dateDebutSelectionnee == null || dateFinSelectionnee == null || dateFinSelectionnee.before(dateDebutSelectionnee)) {
            tvPrixTotal.setText("Prix total : 0 MAD");
            return;
        }

        long diffMillis = dateFinSelectionnee.getTime() - dateDebutSelectionnee.getTime();
        long jours = Math.max(1L, TimeUnit.MILLISECONDS.toDays(diffMillis) + 1);
        double total = jours * prixParJour;

        tvPrixTotal.setText(String.format(Locale.getDefault(), "Prix total : %.0f MAD (%d j)", total, jours));
    }

    private boolean aChevauchement(Date debut, Date fin) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        for (PeriodeIndisponible periode : periodesIndisponibles) {
            try {
                Date pDebut = sdf.parse(periode.getDateDebut());
                Date pFin = sdf.parse(periode.getDateFin());
                if (pDebut != null && pFin != null) {
                    if (!debut.after(pFin) && !fin.before(pDebut)) {
                        return true;
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    private void validerEtEnvoyerDemande() {
        if (enCoursEnvoi) {
            return;
        }
        if (objetId <= 0 || !donneesChargees || prixParJour <= 0) {
            Toast.makeText(this, "Les informations de l'objet ne sont pas disponibles.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (dateDebutSelectionnee == null || dateFinSelectionnee == null) {
            Toast.makeText(this, "Veuillez sélectionner une date de début et une date de fin.", Toast.LENGTH_SHORT).show();
            return;
        }

        Date aujourdHui = new Date(debutJourneeMillis(System.currentTimeMillis()));
        if (dateDebutSelectionnee.before(aujourdHui)) {
            Toast.makeText(this, "Les dates passées ne sont pas réservables.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (dateFinSelectionnee.before(dateDebutSelectionnee)) {
            Toast.makeText(this, "La date de fin ne peut pas précéder la date de début.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (aChevauchement(dateDebutSelectionnee, dateFinSelectionnee)) {
            new AlertDialog.Builder(this)
                    .setTitle("Conflit de dates")
                    .setMessage("La période choisie chevauche une période déjà indisponible.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        long diffMillis = dateFinSelectionnee.getTime() - dateDebutSelectionnee.getTime();
        long jours = Math.max(1L, TimeUnit.MILLISECONDS.toDays(diffMillis) + 1);
        double prixTotal = jours * prixParJour;

        enCoursEnvoi = true;
        btnEnvoyerDemande.setEnabled(false);
        progressBarReservation.setVisibility(View.VISIBLE);

        String dateDebutStr = sdfApi.format(dateDebutSelectionnee);
        String dateFinStr = sdfApi.format(dateFinSelectionnee);

        envoyerDemandeVersApi(objetId, dateDebutStr, dateFinStr, prixTotal, new CallbackCreationReservation() {
            @Override
            public void onSuccess(int reservationIdCreee) {
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    progressBarReservation.setVisibility(View.GONE);
                    enCoursEnvoi = false;

                    Toast.makeText(ReservationActivity.this, "Demande de réservation envoyée !", Toast.LENGTH_SHORT).show();
                    // Table 5.2 : ReservationActivity -> Demande envoyée -> MesLocationsActivity (reservationId)
                    NavigationHelper.fromReservationToMesLocations(ReservationActivity.this, reservationIdCreee);
                });
            }

            @Override
            public void onError(String messageErreur) {
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    progressBarReservation.setVisibility(View.GONE);
                    enCoursEnvoi = false;
                    btnEnvoyerDemande.setEnabled(true);
                    Toast.makeText(ReservationActivity.this, messageErreur, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private long debutJourneeMillis(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private Date normaliserDate(int year, int month, int dayOfMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, dayOfMonth, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private double obtenirPrixDepuisApiMock(int idObjet) {
        return idObjet > 0 ? 120.0 : 0.0;
    }

    private List<PeriodeIndisponible> obtenirPeriodesDepuisApiMock(int idObjet) {
        List<PeriodeIndisponible> liste = new ArrayList<>();
        liste.add(new PeriodeIndisponible(1, idObjet, "05/12/2026", "08/12/2026", "Indisponible"));
        return liste;
    }

    private void envoyerDemandeVersApi(
            int idObjet,
            String dateDebut,
            String dateFin,
            double prixTotal,
            CallbackCreationReservation callback
    ) {
        mainHandler.postDelayed(() -> {
            if (idObjet > 0 && prixTotal > 0 && !dateDebut.isEmpty() && !dateFin.isEmpty()) {
                callback.onSuccess(101);
            } else {
                callback.onError("Échec de l'envoi de la demande de réservation.");
            }
        }, 350);
    }

    private interface CallbackCreationReservation {
        void onSuccess(int reservationIdCreee);
        void onError(String messageErreur);
    }
}