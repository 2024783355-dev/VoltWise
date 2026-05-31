package com.aliesa.voltwise;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private Button btnBackAbout;
    private TextView tvGithubLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Initialize views
        btnBackAbout = findViewById(R.id.btnBackAbout);
        tvGithubLink = findViewById(R.id.tvGithubLink);

        // Make GitHub link clickable
        tvGithubLink.setMovementMethod(LinkMovementMethod.getInstance());

        // Back button
        btnBackAbout.setOnClickListener(v -> finish());
    }
}