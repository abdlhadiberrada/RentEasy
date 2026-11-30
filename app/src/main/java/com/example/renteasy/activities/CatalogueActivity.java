package com.example.renteasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.ObjetAdapter;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.models.ObjetItem;
import com.example.renteasy.utils.LocalDataStore;
import com.example.renteasy.utils.NavigationHelper;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class CatalogueActivity extends AppCompatActivity {

    private SearchView searchViewCatalogue;
    private Spinner spinnerCategorie;
    private EditText etPrixMin;
    private EditText etPrixMax;
    private Button btnAppliquerFiltres;
    private ProgressBar progressBarCatalogue;
    private TextView tvCatalogueVide;
    private ListView listViewCatalogue;

    private final List<ObjetItem> tousLesObjets = new ArrayList<>();
    private final List<ObjetItem> objetsAffiches = new ArrayList<>();
    private ObjetAdapter adapter;

    private String modeTri = "recents";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogue);

        initialiserVues();
        configurerSpinnerCategories();
        chargerDonnees();
        appliquerExtrasRecus();
        configurerEvenements();
        filtrerEtTrier();
    }

    private void initialiserVues() {
        searchViewCatalogue = findViewById(R.id.searchViewCatalogue);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        etPrixMin = findViewById(R.id.etPrixMin);
        etPrixMax = findViewById(R.id.etPrixMax);
        btnAppliquerFiltres = findViewById(R.id.btnAppliquerFiltres);
        progressBarCatalogue = findViewById(R.id.progressBarCatalogue);
        tvCatalogueVide = findViewById(R.id.tvCatalogueVide);
        listViewCatalogue = findViewById(R.id.listViewCatalogue);

        adapter = new ObjetAdapter(this, objetsAffiches);
        listViewCatalogue.setAdapter(adapter);
    }

    private void configurerSpinnerCategories() {
        String[] categories = {"Toutes", "Électronique", "Outils", "Bricolage", "Sport", "Gaming", "Photo", "Maison"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(spinnerAdapter);
    }

    private void chargerDonnees() {
        progressBarCatalogue.setVisibility(View.VISIBLE);
        tousLesObjets.clear();

        int ordre = 10;
        for (Annonce a : LocalDataStore.getInstance().getAnnonces()) {
            if ("Disponible".equalsIgnoreCase(a.getStatut())) {
                tousLesObjets.add(new ObjetItem(
                        a.getId(), a.getTitre(), a.getCategorie(),
                        a.getPrixParJour(), 4.8, a.getVille(), ordre--, 0
                ));
            }
        }

        if (tousLesObjets.isEmpty()) {
            tousLesObjets.add(new ObjetItem(1, "Console PlayStation 5", "Gaming", 120.0, 4.8, "Marrakech", 4, 0));
            tousLesObjets.add(new ObjetItem(2, "Appareil photo Canon EOS R50", "Photo", 100.0, 4.7, "Casablanca", 3, 0));
            tousLesObjets.add(new ObjetItem(3, "Perceuse Bosch", "Outils", 80.0, 4.7, "Rabat", 2, 0));
            tousLesObjets.add(new ObjetItem(4, "Casque Sony WH-1000XM5", "Électronique", 70.0, 4.9, "Marrakech", 1, 0));
            tousLesObjets.add(new ObjetItem(5, "Ballon et kit fitness", "Sport", 50.0, 4.5, "Agadir", 0, 0));
        }

        progressBarCatalogue.setVisibility(View.GONE);
    }

    private void appliquerExtrasRecus() {
        Intent intent = getIntent();
        if (intent == null) return;

        String categorieRecue = intent.getStringExtra("categorie");
        String motCleRecu = intent.getStringExtra("motCle");
        if (TextUtils.isEmpty(motCleRecu)) {
            motCleRecu = intent.getStringExtra("mot_cle");
        }

        if (!TextUtils.isEmpty(categorieRecue)) {
            String catNorm = normaliser(categorieRecue);
            for (int i = 0; i < spinnerCategorie.getCount(); i++) {
                if (catNorm.equals(normaliser(spinnerCategorie.getItemAtPosition(i).toString()))) {
                    spinnerCategorie.setSelection(i);
                    break;
                }
            }
        }

        if (!TextUtils.isEmpty(motCleRecu)) {
            searchViewCatalogue.setQuery(motCleRecu, false);
        }
    }

    private String normaliser(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private void configurerEvenements() {
        searchViewCatalogue.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filtrerEtTrier();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filtrerEtTrier();
                return true;
            }
        });

        btnAppliquerFiltres.setOnClickListener(v -> filtrerEtTrier());

        spinnerCategorie.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtrerEtTrier();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        listViewCatalogue.setOnItemClickListener((parent, view, position, id) -> {
            ObjetItem objetClique = objetsAffiches.get(position);
            NavigationHelper.toObjetDetail(CatalogueActivity.this, objetClique.getId());
        });
    }

    private void filtrerEtTrier() {
        progressBarCatalogue.setVisibility(View.VISIBLE);

        String motCle = searchViewCatalogue.getQuery() != null
                ? searchViewCatalogue.getQuery().toString().trim().toLowerCase(Locale.ROOT)
                : "";

        String categorieSelectionnee = spinnerCategorie.getSelectedItem() != null
                ? spinnerCategorie.getSelectedItem().toString()
                : "Toutes";

        Double prixMin = parseDoubleOuNull(etPrixMin.getText().toString().trim());
        Double prixMax = parseDoubleOuNull(etPrixMax.getText().toString().trim());

        if (prixMin != null && prixMax != null && prixMin > prixMax) {
            Toast.makeText(this, "Le prix min ne doit pas dépasser le prix max.", Toast.LENGTH_SHORT).show();
            progressBarCatalogue.setVisibility(View.GONE);
            return;
        }

        objetsAffiches.clear();
        for (ObjetItem item : tousLesObjets) {
            boolean matchMotCle = TextUtils.isEmpty(motCle)
                    || item.getTitre().toLowerCase(Locale.ROOT).contains(motCle)
                    || item.getVille().toLowerCase(Locale.ROOT).contains(motCle);

            boolean matchCategorie = "Toutes".equalsIgnoreCase(categorieSelectionnee)
                    || normaliser(item.getCategorie()).equals(normaliser(categorieSelectionnee));

            boolean matchPrixMin = prixMin == null || item.getPrixParJour() >= prixMin;
            boolean matchPrixMax = prixMax == null || item.getPrixParJour() <= prixMax;

            if (matchMotCle && matchCategorie && matchPrixMin && matchPrixMax) {
                objetsAffiches.add(item);
            }
        }

        appliquerTri(objetsAffiches);
        adapter.notifyDataSetChanged();

        progressBarCatalogue.setVisibility(View.GONE);
        tvCatalogueVide.setVisibility(objetsAffiches.isEmpty() ? View.VISIBLE : View.GONE);
        listViewCatalogue.setVisibility(objetsAffiches.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void appliquerTri(List<ObjetItem> liste) {
        switch (modeTri) {
            case "prix_asc":
                Collections.sort(liste, Comparator.comparingDouble(ObjetItem::getPrixParJour));
                break;
            case "prix_desc":
                Collections.sort(liste, (a, b) -> Double.compare(b.getPrixParJour(), a.getPrixParJour()));
                break;
            case "mieux_notes":
                Collections.sort(liste, (a, b) -> Double.compare(b.getNoteMoyenne(), a.getNoteMoyenne()));
                break;
            case "recents":
            default:
                Collections.sort(liste, (a, b) -> Integer.compare(b.getOrdreRecent(), a.getOrdreRecent()));
                break;
        }
    }

    private Double parseDoubleOuNull(String valeur) {
        if (TextUtils.isEmpty(valeur)) return null;
        try {
            return Double.parseDouble(valeur);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_catalogue_tri, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.tri_prix_croissant) {
            modeTri = "prix_asc";
            filtrerEtTrier();
            return true;
        } else if (id == R.id.tri_prix_decroissant) {
            modeTri = "prix_desc";
            filtrerEtTrier();
            return true;
        } else if (id == R.id.tri_plus_recents) {
            modeTri = "recents";
            filtrerEtTrier();
            return true;
        } else if (id == R.id.tri_mieux_notes) {
            modeTri = "mieux_notes";
            filtrerEtTrier();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}