package com.example.renteasy.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.renteasy.R;
import com.example.renteasy.adapters.PeriodeAdapter;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.PeriodeIndisponible;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BloquerDatesActivity extends AppCompatActivity implements PeriodeAdapter.OnPeriodeDeleteListener {

    private TextView tvObjetNomDates, tvDateDebut, tvDateFin;
    private EditText etMotifBlocage;
    private RecyclerView rvPeriodes;

    private PeriodeAdapter adapter;
    private final List<PeriodeIndisponible> periodesList = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);

    private int objetId = 1;
    private Calendar calDebut = null;
    private Calendar calFin = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bloquer_dates);

        ImageButton btnBack = findViewById(R.id.btnBackBloquerDates);
        tvObjetNomDates = findViewById(R.id.tvObjetNomDates);
        tvDateDebut = findViewById(R.id.tvDateDebut);
        tvDateFin = findViewById(R.id.tvDateFin);
        etMotifBlocage = findViewById(R.id.etMotifBlocage);
        Button btnBloquer = findViewById(R.id.btnBloquerDates);
        rvPeriodes = findViewById(R.id.rvPeriodesIndisponibles);

        btnBack.setOnClickListener(v -> finish());

        if (getIntent() != null) {
            objetId = getIntent().getIntExtra("objetId", 1);
            String titre = getIntent().getStringExtra("objetTitre");
            if (titre != null) tvObjetNomDates.setText(titre);
        }

        findViewById(R.id.rowDateDebut).setOnClickListener(v -> pickDate(true));
        findViewById(R.id.rowDateFin).setOnClickListener(v -> pickDate(false));
        btnBloquer.setOnClickListener(v -> ajouterBlocage());

        setupRecyclerView();
        refreshPeriodes();
    }

    private void setupRecyclerView() {
        rvPeriodes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PeriodeAdapter(this, periodesList, this);
        rvPeriodes.setAdapter(adapter);
    }

    private void refreshPeriodes() {
        periodesList.clear();
        periodesList.addAll(DatabaseHelper.getInstance(this).getPeriodesForObjet(objetId));
        adapter.notifyDataSetChanged();
    }

    private void pickDate(boolean isStart) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 0, 0, 0);
            chosen.set(Calendar.MILLISECOND, 0);

            if (isStart) {
                calDebut = chosen;
                tvDateDebut.setText(sdf.format(chosen.getTime()));
            } else {
                calFin = chosen;
                tvDateFin.setText(sdf.format(chosen.getTime()));
            }
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));

        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void ajouterBlocage() {
        if (calDebut == null || calFin == null) {
            Toast.makeText(this, "Veuillez choisir la date de début et de fin", Toast.LENGTH_SHORT).show();
            return;
        }
        if (calFin.before(calDebut)) {
            Toast.makeText(this, "La date de fin doit être après la date de début", Toast.LENGTH_SHORT).show();
            return;
        }

        Date start = calDebut.getTime();
        Date end = calFin.getTime();

        if (hasOverlap(start, end)) {
            Toast.makeText(this, "Ces dates chevauchent une période déjà bloquée ou réservée !", Toast.LENGTH_LONG).show();
            return;
        }

        String motif = etMotifBlocage.getText().toString().trim();
        if (TextUtils.isEmpty(motif)) {
            motif = "Blocage manuel";
        }

        PeriodeIndisponible nouvelle = DatabaseHelper.getInstance(this)
                .addPeriode(objetId, sdf.format(start), sdf.format(end), motif);

        periodesList.add(0, nouvelle);
        adapter.notifyItemInserted(0);
        rvPeriodes.scrollToPosition(0);

        calDebut = null;
        calFin = null;
        tvDateDebut.setText("Choisir une date");
        tvDateFin.setText("Choisir une date");
        etMotifBlocage.setText("");

        Toast.makeText(this, "Période bloquée avec succès", Toast.LENGTH_SHORT).show();
    }

    private boolean hasOverlap(Date newStart, Date newEnd) {
        for (PeriodeIndisponible p : periodesList) {
            try {
                Date existingStart = sdf.parse(p.getDateDebut());
                Date existingEnd = sdf.parse(p.getDateFin());
                if (existingStart != null && existingEnd != null) {
                    if (!newEnd.before(existingStart) && !newStart.after(existingEnd)) {
                        return true;
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public void onDeletePeriode(PeriodeIndisponible periode, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Débloquer la période")
                .setMessage("Retirer l'indisponibilité du " + periode.getDateDebut() + " au " + periode.getDateFin() + " ?")
                .setPositiveButton("Retirer", (dialog, which) -> {
                    DatabaseHelper.getInstance(this).deletePeriode(periode.getId());
                    periodesList.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(this, "Période débloquée", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}