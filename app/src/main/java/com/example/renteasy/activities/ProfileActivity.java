package com.example.renteasy.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.utils.NavigationHelper;

import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private int targetUserId = -1;
    private boolean isMyProfile = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> NavigationHelper.goBack(this));

        int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);

        int userIdExtra = getIntent().getIntExtra("userId", -1);
        if (userIdExtra > 0 && userIdExtra != currentUserId) {
            targetUserId = userIdExtra;
            isMyProfile = false;
        } else {
            targetUserId = currentUserId;
            isMyProfile = true;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerProfilDepuisSQLite();
    }

    private void chargerProfilDepuisSQLite() {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        DatabaseHelper.UserRecord user = db.getUserById(targetUserId);
        if (user == null) return;

        ImageView imgPhoto = findViewById(R.id.imgPhoto);
        TextView txtProfileName = findViewById(R.id.txtProfileName);
        TextView txtProfileEmail = findViewById(R.id.txtProfileEmail);
        TextView txtProfilePhone = findViewById(R.id.txtProfilePhone);
        TextView txtProfileCity = findViewById(R.id.txtProfileCity);
        RatingBar ratingProfile = findViewById(R.id.ratingProfile);
        TextView txtRating = findViewById(R.id.txtRating);
        Button btnReviews = findViewById(R.id.btnReviews);
        Button btnEditProfile = findViewById(R.id.btnEditProfile);
        TextView btnLogout = findViewById(R.id.btnLogout);

        if (imgPhoto != null && user.photoUrl != null && !user.photoUrl.isEmpty()) {
            imgPhoto.setImageURI(Uri.parse(user.photoUrl));
        }
        if (txtProfileName != null) txtProfileName.setText(user.nom);
        if (txtProfileEmail != null) txtProfileEmail.setText(user.email);
        if (txtProfilePhone != null) txtProfilePhone.setText(" Téléphone : " + user.telephone);
        if (txtProfileCity != null) txtProfileCity.setText(" Ville : " + user.ville);

        double avg = db.getAverageRatingForOwner(targetUserId);
        int count = db.getAvisForOwner(targetUserId).size();
        if (ratingProfile != null) {
            ratingProfile.setRating((float) avg);
        }
        if (txtRating != null) {
            txtRating.setText(String.format(Locale.FRANCE, "%.1f / 5 (%d avis)", avg, count));
        }

        if (btnReviews != null) {
            btnReviews.setOnClickListener(v -> NavigationHelper.fromProfileToAvisList(this, user.id));
        }

        if (btnEditProfile != null) {
            btnEditProfile.setVisibility(isMyProfile ? View.VISIBLE : View.GONE);
            btnEditProfile.setOnClickListener(v -> NavigationHelper.fromProfileToEditProfile(this));
        }

        if (btnLogout != null) {
            btnLogout.setVisibility(isMyProfile ? View.VISIBLE : View.GONE);
            btnLogout.setOnClickListener(v -> {
                getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                        .edit()
                        .clear()
                        .apply();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}