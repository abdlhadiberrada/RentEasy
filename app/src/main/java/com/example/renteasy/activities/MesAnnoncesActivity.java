package com.example.renteasy.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.renteasy.R;
import com.example.renteasy.adapters.AnnonceAdapter;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.utils.LocalDataStore;

import java.util.ArrayList;
import java.util.List;

public class MesAnnoncesActivity extends AppCompatActivity implements AnnonceAdapter.OnAnnonceActionListener {

    private RecyclerView rvMesAnnonces;
    private AnnonceAdapter adapter;
    private final List<Annonce> filteredAnnonces = new ArrayList<>();
    private String currentFilter = "TOUTES";

    private TextView chipToutes, chipDisponibles, chipSuspendues;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_annonces);

        ImageButton btnBack = findViewById(R.id.btnBackMesAnnonces);
        Button btnAjouter = findViewById(R.id.btnAjouterAnnonce);
        rvMesAnnonces = findViewById(R.id.rvMesAnnonces);
        chipToutes = findViewById(R.id.chipToutes);
        chipDisponibles = findViewById(R.id.chipDisponibles);
        chipSuspendues = findViewById(R.id.chipSuspendues);

        btnBack.setOnClickListener(v -> finish());

        btnAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditAnnonceActivity.class);
            intent.putExtra("MODE", "CREATE");
            startActivity(intent);
        });

        setupRecyclerView();
        setupFilterListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilter(currentFilter);
    }

    private void setupRecyclerView() {
        rvMesAnnonces.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AnnonceAdapter(this, filteredAnnonces, this);
        rvMesAnnonces.setAdapter(adapter);
    }

    private void setupFilterListeners() {
        chipToutes.setOnClickListener(v -> applyFilter("TOUTES"));
        chipDisponibles.setOnClickListener(v -> applyFilter("Disponible"));
        chipSuspendues.setOnClickListener(v -> applyFilter("Suspendue"));
    }

    private void applyFilter(String statutFilter) {
        currentFilter = statutFilter;
        updateChipStyle(chipToutes, "TOUTES".equals(statutFilter));
        updateChipStyle(chipDisponibles, "Disponible".equals(statutFilter));
        updateChipStyle(chipSuspendues, "Suspendue".equals(statutFilter));

        filteredAnnonces.clear();
        for (Annonce a : LocalDataStore.getInstance().getAnnonces()) {
            if ("TOUTES".equals(statutFilter) || a.getStatut().equalsIgnoreCase(statutFilter)) {
                filteredAnnonces.add(a);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void updateChipStyle(TextView chip, boolean active) {
        if (active) {
            chip.setBackgroundResource(R.drawable.bg_button_orange);
            chip.setTextColor(ContextCompat.getColor(this, R.color.card_white));
        } else {
            chip.setBackgroundResource(R.drawable.bg_input_rounded);
            chip.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
        }
    }

    @Override
    public void onEditClick(Annonce annonce) {
        Intent intent = new Intent(this, AddEditAnnonceActivity.class);
        intent.putExtra("MODE", "EDIT");
        intent.putExtra("objetId", annonce.getId());
        startActivity(intent);
    }

    @Override
    public void onGererDatesClick(Annonce annonce) {
        Intent intent = new Intent(this, BloquerDatesActivity.class);
        intent.putExtra("objetId", annonce.getId());
        intent.putExtra("objetTitre", annonce.getTitre());
        startActivity(intent);
    }

    @Override
    public void onToggleStatutClick(Annonce annonce, int position) {
        String nouveauStatut = "Disponible".equals(annonce.getStatut()) ? "Suspendue" : "Disponible";
        annonce.setStatut(nouveauStatut);
        applyFilter(currentFilter);
        Toast.makeText(this, "Annonce " + nouveauStatut.toLowerCase(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(Annonce annonce, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer l'annonce")
                .setMessage("Voulez-vous vraiment supprimer « " + annonce.getTitre() + " » ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    LocalDataStore.getInstance().deleteAnnonce(annonce.getId());
                    applyFilter(currentFilter);
                    Toast.makeText(this, "Annonce supprimée", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}