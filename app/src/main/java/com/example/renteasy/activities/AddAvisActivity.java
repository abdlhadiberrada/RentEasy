package com.example.renteasy.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.utils.NavigationHelper;

public class AddAvisActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_avis);

        TextView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> NavigationHelper.goBack(this));

        int reservationId = getIntent().getIntExtra("reservationId", -1);
        int proprietaireId = getIntent().getIntExtra("proprietaireId", -1);

        RatingBar ratingBar = findViewById(R.id.ratingBar);
        EditText edtComment = findViewById(R.id.edtComment);
        Button btnPublishReview = findViewById(R.id.btnPublishReview);

        if (btnPublishReview != null) {
            btnPublishReview.setOnClickListener(v -> {
                int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                        .getInt("userId", -1);

                float note = ratingBar != null ? ratingBar.getRating() : 0f;
                String commentaire = edtComment != null ? edtComment.getText().toString().trim() : "";

                if (note <= 0) {
                    Toast.makeText(this, "Veuillez choisir une note", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (commentaire.isEmpty()) {
                    edtComment.setError("Veuillez écrire un commentaire");
                    edtComment.requestFocus();
                    return;
                }

                long id = DatabaseHelper.getInstance(this)
                        .addAvis(reservationId, currentUserId, proprietaireId, note, commentaire);

                if (id > 0) {
                    Toast.makeText(this, "Avis publié !", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Vous avez déjà laissé un avis pour cette location.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}