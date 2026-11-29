
package com.example.renteasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(60, 60, 60, 60);

        addButton(root, "Connexion", LoginActivity.class);
        addButton(root, "Mon profil", ProfileActivity.class);
        addButton(root, "Liste des avis", AvisListActivity.class);
        addButton(root, "Ajouter un avis", AddAvisActivity.class);

        setContentView(root);
    }

    private void addButton(LinearLayout root, String text, Class<?> target) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> startActivity(new Intent(this, target)));
        root.addView(b);
    }
}
