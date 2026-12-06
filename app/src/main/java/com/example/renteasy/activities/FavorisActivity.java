package com.example.renteasy.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.ObjetItem;
import com.example.renteasy.utils.NavigationHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FavorisActivity extends AppCompatActivity {

    private TextView tvCompteurFavoris;
    private LinearLayout layoutFavorisVide;
    private ListView listViewFavoris;

    private final List<ObjetItem> favorisList = new ArrayList<>();
    private BaseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favoris);

        tvCompteurFavoris = findViewById(R.id.tvCompteurFavoris);
        layoutFavorisVide = findViewById(R.id.layoutFavorisVide);
        listViewFavoris = findViewById(R.id.listViewFavoris);
        Button btnExplorer = findViewById(R.id.btnExplorerCatalogueFavoris);

        if (btnExplorer != null) {
            btnExplorer.setOnClickListener(v ->
                    NavigationHelper.fromMainToCatalogue(this, null, null));
        }

        final int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);

        adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return favorisList.size();
            }

            @Override
            public ObjetItem getItem(int position) {
                return favorisList.get(position);
            }

            @Override
            public long getItemId(int position) {
                return favorisList.get(position).getId();
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = convertView;
                if (view == null) {
                    view = LayoutInflater.from(FavorisActivity.this)
                            .inflate(R.layout.item_favori, parent, false);
                }

                ObjetItem item = getItem(position);
                TextView tvTitre = view.findViewById(R.id.tvFavoriTitre);
                TextView tvPrix = view.findViewById(R.id.tvFavoriPrix);
                TextView tvVille = view.findViewById(R.id.tvFavoriVille);
                View btnRetirer = view.findViewById(R.id.btnRetirerFavori);

                if (tvTitre != null) tvTitre.setText(item.getTitre());
                if (tvPrix != null) {
                    tvPrix.setText(String.format(Locale.FRANCE, "%.0f MAD/jour", item.getPrixParJour()));
                }
                if (tvVille != null) {
                    tvVille.setText(item.getCategorie() + " • " + item.getVille());
                }
                if (btnRetirer != null) {
                    btnRetirer.setOnClickListener(v -> {
                        if (currentUserId > 0) {
                            DatabaseHelper.getInstance(FavorisActivity.this)
                                    .removeFavori(currentUserId, item.getId());
                            chargerFavoris();
                            Toast.makeText(FavorisActivity.this, "Retiré des favoris", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                return view;
            }
        };

        listViewFavoris.setAdapter(adapter);
        listViewFavoris.setOnItemClickListener((parent, view, position, id) -> {
            ObjetItem item = favorisList.get(position);
            NavigationHelper.fromFavorisToObjetDetail(this, item.getId());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerFavoris();
    }

    private void chargerFavoris() {
        int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);

        favorisList.clear();
        if (currentUserId > 0) {
            favorisList.addAll(DatabaseHelper.getInstance(this).getFavorisForUser(currentUserId));
        }
        adapter.notifyDataSetChanged();

        int count = favorisList.size();
        if (tvCompteurFavoris != null) {
            tvCompteurFavoris.setText(count + (count > 1 ? " objets enregistrés" : " objet enregistré"));
        }
        if (layoutFavorisVide != null) {
            layoutFavorisVide.setVisibility(favorisList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        listViewFavoris.setVisibility(favorisList.isEmpty() ? View.GONE : View.VISIBLE);
    }
}