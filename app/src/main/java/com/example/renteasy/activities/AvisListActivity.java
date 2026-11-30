package com.example.renteasy.activities;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import com.example.renteasy.R;
import com.example.renteasy.utils.NavigationHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class AvisListActivity extends Activity {

    private ListView listReviews;
    private TextView txtAverageRating, txtReviewCount;
    private TextView txtEmptyReviews, btnBack;
    private Button btnAddReview;

    private ArrayList<String> reviews;
    private ArrayAdapter<String> adapter;
    private int userId = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avis_list);

        if (getIntent() != null) {
            userId = getIntent().getIntExtra("userId", 10);
        }

        listReviews = findViewById(R.id.listAvis);
        txtAverageRating = findViewById(R.id.txtAverageRating);
        txtReviewCount = findViewById(R.id.txtReviewCount);
        txtEmptyReviews = findViewById(R.id.txtEmptyAvis);
        btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> NavigationHelper.goBack(this));
        }

        reviews = new ArrayList<>();

        btnAddReview = new Button(this);
        btnAddReview.setText("Ajouter un avis");
        btnAddReview.setTextColor(0xFFFFFFFF);
        btnAddReview.setBackgroundColor(0xFFF47712);

        loadReviews();

        listReviews.addFooterView(btnAddReview);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                reviews
        );

        listReviews.setAdapter(adapter);

        btnAddReview.setOnClickListener(v ->
                NavigationHelper.fromReservationDetailToAddAvis(this, 104, userId));
    }

    private void loadReviews() {
        Set<String> savedReviews = getSharedPreferences(
                "RentEasyReviews", MODE_PRIVATE
        ).getStringSet("reviews", new HashSet<>());

        reviews.clear();
        if (savedReviews.isEmpty()) {
            reviews.add("5.0|Yassine : Matériel impeccable et remise ponctuelle !");
            reviews.add("4.8|Salma : Très bon propriétaire, communication rapide.");
        } else {
            reviews.addAll(savedReviews);
        }

        updateDisplay();
    }

    private void updateDisplay() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        txtReviewCount.setText(reviews.size() + " avis");

        txtEmptyReviews.setVisibility(
                reviews.isEmpty() ? View.VISIBLE : View.GONE
        );

        float total = 0;
        for (String review : reviews) {
            String[] parts = review.split("\\|", 2);
            try {
                total += Float.parseFloat(parts[0]);
            } catch (Exception ignored) {
            }
        }

        float average = reviews.isEmpty() ? 0 : total / reviews.size();

        txtAverageRating.setText(
                String.format(java.util.Locale.US, "%.1f / 5", average)
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReviews();
        updateDisplay();
    }
}