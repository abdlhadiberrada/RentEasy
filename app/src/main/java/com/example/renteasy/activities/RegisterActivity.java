
package com.example.renteasy.activities;
import com.example.renteasy.R;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends Activity {

    private EditText edtName, edtRegEmail, edtPhone, edtCity;
    private EditText edtRegPassword, edtConfirmPassword;
    private CheckBox checkTerms;
    private Button btnRegister;
    private TextView txtLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtName = findViewById(R.id.edtName);
        edtRegEmail = findViewById(R.id.edtRegEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtCity = findViewById(R.id.edtCity);
        edtRegPassword = findViewById(R.id.edtRegPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        checkTerms = findViewById(R.id.checkTerms);
        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);

        btnRegister.setOnClickListener(v -> register());

        txtLogin.setOnClickListener(v -> {
            startActivity(new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            ));
            finish();
        });
    }

    private void register() {

        String name = edtName.getText().toString().trim();
        String email = edtRegEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String city = edtCity.getText().toString().trim();
        String password = edtRegPassword.getText().toString();
        String confirm = edtConfirmPassword.getText().toString();

        if (name.isEmpty()) {
            edtName.setError("Nom obligatoire");
            return;
        }

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtRegEmail.setError("Email invalide");
            return;
        }

        if (phone.isEmpty()) {
            edtPhone.setError("Téléphone obligatoire");
            return;
        }

        if (city.isEmpty()) {
            edtCity.setError("Ville obligatoire");
            return;
        }

        if (password.length() < 6) {
            edtRegPassword.setError("Minimum 6 caractères");
            return;
        }

        if (!password.equals(confirm)) {
            edtConfirmPassword.setError(
                    "Les mots de passe ne correspondent pas"
            );
            return;
        }

        if (!checkTerms.isChecked()) {
            Toast.makeText(this,
                    "Veuillez accepter les conditions",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this,
                "Formulaire valide. Inscription serveur à intégrer.",
                Toast.LENGTH_LONG).show();
    }
}
