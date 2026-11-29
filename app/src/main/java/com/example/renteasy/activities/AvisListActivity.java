
package com.example.renteasy.activities;
import com.example.renteasy.R;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class AvisListActivity extends Activity {

    private ListView listReviews;
    private TextView txtAverageRating, txtReviewCount;
    private TextView txtEmptyReviews;
    private Button btnAddReview;

    private ArrayList<String> reviews;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avis_list);

        listReviews = findViewById(R.id.listReviews);
        txtAverageRating = findViewById(R.id.txtAverageRating);
        txtReviewCount = findViewById(R.id.txtReviewCount);
        txtEmptyReviews = findViewById(R.id.txtEmptyReviews);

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

        btnAddReview.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AvisListActivity.this,
                    AddAvisActivity.class
            );
            startActivity(intent);
        });
    }

    private void loadReviews() {

        Set<String> savedReviews = getSharedPreferences(
                "RentEasyReviews", MODE_PRIVATE
        ).getStringSet("reviews", new HashSet<>());

        reviews.clear();
        reviews.addAll(savedReviews);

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
            } catch (Exception e) {
                // Ignorer une note incorrecte
            }
        }

        float average = reviews.isEmpty()
                ? 0
                : total / reviews.size();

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
