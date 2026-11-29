
package com.example.renteasy.activities;
import com.example.renteasy.R;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import java.util.HashSet;
import java.util.Set;

public class AddAvisActivity extends Activity {

    private RatingBar ratingBar;
    private EditText edtComment;
    private Button btnPublishReview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_avis);

        ratingBar = findViewById(R.id.ratingBar);
        edtComment = findViewById(R.id.edtComment);
        btnPublishReview = findViewById(R.id.btnPublishReview);

        btnPublishReview.setOnClickListener(v -> publishReview());
    }

    private void publishReview() {

        float rating = ratingBar.getRating();

        String comment = edtComment.getText()
                .toString().trim();

        if (rating < 1) {
            Toast.makeText(this,
                    "Veuillez choisir une note",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (comment.isEmpty()) {
            edtComment.setError("Commentaire obligatoire");
            edtComment.requestFocus();
            return;
        }

        SharedPreferences preferences =
                getSharedPreferences("RentEasyReviews", MODE_PRIVATE);

        Set<String> reviews = new HashSet<>(
                preferences.getStringSet("reviews", new HashSet<>())
        );

        String review = rating + "|" + comment;

        reviews.add(review);

        preferences.edit()
                .putStringSet("reviews", reviews)
                .apply();

        Toast.makeText(this,
                "Votre avis a été ajouté avec succès",
                Toast.LENGTH_SHORT).show();

        finish();
    }
}
