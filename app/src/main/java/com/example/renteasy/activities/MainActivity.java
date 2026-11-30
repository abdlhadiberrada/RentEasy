
package com.example.renteasy.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView text = new TextView(this);
        text.setText("Welcome to RentEasy!");
        text.setTextSize(25);
        text.setGravity(17);

        setContentView(text);
    }
}
