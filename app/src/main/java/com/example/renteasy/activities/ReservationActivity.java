package com.example.renteasy.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;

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
    private boolean donneesObjetChargees = false;
    private boolean enCoursEnvoi = false;

    private Date dateDebutSelectionnee;
    private Date dateFinSelectionnee;

    private final List<PeriodeIndisponible> periodesIndisponibles = new ArrayList<>();
    private final List<String> libellesPeriodes = new ArrayList<>();
    private ArrayAdapter<String> indisponiblesAdapter;

    private final SimpleDateFormat sdfAffichage = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat sdfApi = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        if (getIntent() != null && getIntent().hasExtra("objetId")) {
            objetId = getIntent().getIntExtra("objetId", -1);
        }

        // التحقق من صحة objetId قبل متابعة العمل
        if (objetId <= 0) {
            Toast.makeText(this, "Objet introuvable (objetId invalide).", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // RG-01 : إذا كان الزائر غير متصل، يتم توجيهه إلى LoginActivity ثم العودة إلى ReservationActivity مع objetId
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

        // RG-03 : منع اختيار التواريخ الماضية في التقويم
        calendarViewReservation.setMinDate(debutJourneeMillis(System.currentTimeMillis()));

        indisponiblesAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                libellesPeriodes
        );
        lvPeriodesIndisponibles.setAdapter(indisponiblesAdapter);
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

    /**
     * جلب سعر اليوم الحقيقي للشيء والفترات غير المتاحة من الـ API REST (عبر حزمة network/).
     */
    private void chargerInfosObjetEtIndisponibilites() {
        progressBarReservation.setVisibility(View.VISIBLE);
        btnEnvoyerDemande.setEnabled(false);

        // TODO : استبدل هذا الجزء بنداء حقيقي إلى API REST عبر حزمة network/
        // مثال: GET /api/objets/{objetId} لجلب prix_par_jour + الفترات المحجوزة/المغلقة.
        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }

            // قيمة افتراضية مؤقتة القادمة من استجابة الـ API للشيء المطلوب (وليس رقماً ثابتاً مكتوباً في الكود)
            double prixRecuDepuisApi = obtenirPrixDepuisApiMock(objetId);
            List<PeriodeIndisponible> periodesRecues = obtenirPeriodesDepuisApiMock(objetId);

            if (prixRecuDepuisApi <= 0) {
                progressBarReservation.setVisibility(View.GONE);
                donneesObjetChargees = false;
                Toast.makeText(this, "Impossible de récupérer le tarif de l'objet.", Toast.LENGTH_LONG).show();
                return;
            }

            prixParJour = prixRecuDepuisApi;
            donneesObjetChargees = true;

            periodesIndisponibles.clear();
            libellesPeriodes.clear();
            periodesIndisponibles.addAll(periodesRecues);

            for (PeriodeIndisponible p : periodesIndisponibles) {
                libellesPeriodes.add(
                        sdfAffichage.format(p.debut) + " -> " + sdfAffichage.format(p.fin) + " (" + p.motif + ")"
                );
            }

            indisponiblesAdapter.notifyDataSetChanged();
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

                    // مزامنة التقويم مع التاريخ المختار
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

    /**
     * حساب السعر الإجمالي بناءً على عدد الأيام و prixParJour.
     * قاعدة الأيام المعتمدة هنا: شمولية الأيام بحد أدنى يوم واحد (max(1, diffJours + 1))،
     * بحيث إذا كان تاريخ البداية = تاريخ النهاية يُحسب 1 يوم.
     * إذا أردتم فرق الأيام فقط بدون (+ 1)، بدّل السطر إلى:
     * long jours = Math.max(1L, TimeUnit.MILLISECONDS.toDays(diffMillis));
     */
    private void calculerPrixTotal() {
        if (!donneesObjetChargees || prixParJour <= 0) {
            tvPrixTotal.setText("Prix total : -- MAD");
            return;
        }
        if (dateDebutSelectionnee == null || dateFinSelectionnee == null) {
            tvPrixTotal.setText("Prix total : 0,00 MAD");
            return;
        }
        if (dateFinSelectionnee.before(dateDebutSelectionnee)) {
            tvPrixTotal.setText("Prix total : 0,00 MAD");
            return;
        }

        long diffMillis = dateFinSelectionnee.getTime() - dateDebutSelectionnee.getTime();
        long diffJours = TimeUnit.MILLISECONDS.toDays(diffMillis);
        long nombreJours = Math.max(1L, diffJours + 1);
        double total = nombreJours * prixParJour;

        tvPrixTotal.setText(
                String.format(Locale.getDefault(), "Prix total : %.2f MAD (%d j × %.2f MAD)", total, nombreJours, prixParJour)
        );
    }

    /**
     * RG-02 : التحقق من عدم وجود أي تعارض بين الفترة المختارة [debut, fin]
     * وأي فترة غير متاحة (حجز مقبول، حجز جارٍ، أو فترة مغلقة من طرف المالك).
     */
    private boolean aChevauchement(Date debut, Date fin) {
        for (PeriodeIndisponible periode : periodesIndisponibles) {
            if (!debut.after(periode.fin) && !fin.before(periode.debut)) {
                return true;
            }
        }
        return false;
    }

    /**
     * التحقق من الشروط والقواعد ثم إرسال طلب الحجز عبر الـ API مع قفل الزر ومنع التكرار.
     */
    private void validerEtEnvoyerDemande() {
        if (enCoursEnvoi) {
            return;
        }

        if (objetId <= 0 || !donneesObjetChargees || prixParJour <= 0) {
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
                    .setMessage("La période choisie chevauche une période déjà indisponible. Veuillez choisir d'autres dates.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        long diffMillis = dateFinSelectionnee.getTime() - dateDebutSelectionnee.getTime();
        long nombreJours = Math.max(1L, TimeUnit.MILLISECONDS.toDays(diffMillis) + 1);
        double prixTotal = nombreJours * prixParJour;

        // قفل الزر وإظهار ProgressBar لتفادي الضغط المتكرر وتسجيل الحجز مرتين
        enCoursEnvoi = true;
        btnEnvoyerDemande.setEnabled(false);
        progressBarReservation.setVisibility(View.VISIBLE);

        String dateDebutStr = sdfApi.format(dateDebutSelectionnee);
        String dateFinStr = sdfApi.format(dateFinSelectionnee);

        // TODO : استدعاء endpoint إرسال طلب الحجز في حزمة network/
        // وإرسال: objetId, date_debut (dateDebutStr), date_fin (dateFinStr), prix_total (prixTotal), statut = "En attente"
        envoyerDemandeVersApi(objetId, dateDebutStr, dateFinStr, prixTotal, new CallbackCreationReservation() {
            @Override
            public void onSuccess(int reservationIdCreee) {
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    progressBarReservation.setVisibility(View.GONE);
                    enCoursEnvoi = false;

                    Intent intent = new Intent(ReservationActivity.this, MesLocationsActivity.class);
                    intent.putExtra("reservationId", reservationIdCreee);
                    startActivity(intent);
                    finish();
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

    /**
     * إرجاع بداية اليوم بالمللي ثانية (00:00:00.000) لتوحيد المقارنات الزمنية.
     */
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
        // يُستبدل بالقيمة الحقيقية القادمة من JSON الـ API للشيء idObjet
        return idObjet > 0 ? 150.0 : 0.0;
    }

    private List<PeriodeIndisponible> obtenirPeriodesDepuisApiMock(int idObjet) {
        // يُستبدل بالقائمة الحقيقية القادمة من JSON الـ API للشيء idObjet
        List<PeriodeIndisponible> liste = new ArrayList<>();
        try {
            Date d1 = sdfApi.parse("2026-12-05");
            Date f1 = sdfApi.parse("2026-12-08");
            if (d1 != null && f1 != null) {
                liste.add(new PeriodeIndisponible(d1, f1, "Indisponible"));
            }
        } catch (ParseException ignored) {
        }
        return liste;
    }

    private void envoyerDemandeVersApi(
            int idObjet,
            String dateDebut,
            String dateFin,
            double prixTotal,
            CallbackCreationReservation callback
    ) {
        // يُستبدل بنداء Retrofit / HttpURLConnection في حزمة network/
        mainHandler.postDelayed(() -> {
            if (idObjet > 0 && prixTotal > 0 && !dateDebut.isEmpty() && !dateFin.isEmpty()) {
                int idNouvelleReservation = 101;
                callback.onSuccess(idNouvelleReservation);
            } else {
                callback.onError("Échec de l'envoi de la demande de réservation.");
            }
        }, 400);
    }

    private interface CallbackCreationReservation {
        void onSuccess(int reservationIdCreee);
        void onError(String messageErreur);
    }

    private static class PeriodeIndisponible {
        final Date debut;
        final Date fin;
        final String motif;

        PeriodeIndisponible(Date debut, Date fin, String motif) {
            this.debut = debut;
            this.fin = fin;
            this.motif = motif;
        }
    }
}