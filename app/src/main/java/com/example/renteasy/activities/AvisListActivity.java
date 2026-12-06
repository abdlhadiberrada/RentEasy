package com.example.renteasy.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.AvisAdapter;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.Avis;
import com.example.renteasy.utils.NavigationHelper;

import java.util.List;
import java.util.Locale;

public class AvisListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avis_list);

        TextView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> NavigationHelper.goBack(this));

        int userId = getIntent().getIntExtra("userId", -1);

        TextView txtAverageRating = findViewById(R.id.txtAverageRating);
        RatingBar ratingAverage = findViewById(R.id.ratingAverage);
        TextView txtReviewCount = findViewById(R.id.txtReviewCount);
        ListView listAvis = findViewById(R.id.listAvis);
        TextView txtEmptyAvis = findViewById(R.id.txtEmptyAvis);

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        List<Avis> avisList = db.getAvisForOwner(userId);
        double avg = db.getAverageRatingForOwner(userId);

        if (txtAverageRating != null) {
            txtAverageRating.setText(String.format(Locale.FRANCE, "%.1f / 5", avg));
        }
        if (ratingAverage != null) {
            ratingAverage.setRating((float) avg);
        }
        if (txtReviewCount != null) {
            txtReviewCount.setText(avisList.size() + " avis");
        }

        if (avisList.isEmpty()) {
            if (txtEmptyAvis != null) txtEmptyAvis.setVisibility(View.VISIBLE);
            if (listAvis != null) listAvis.setVisibility(View.GONE);
        } else {
            if (txtEmptyAvis != null) txtEmptyAvis.setVisibility(View.GONE);
            if (listAvis != null) {
                listAvis.setVisibility(View.VISIBLE);
                listAvis.setAdapter(new AvisAdapter(this, avisList));
            }
        }
    }
}