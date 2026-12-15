package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_welcome);

        Button loginButton = findViewById(R.id.welcomeLoginButton);
        Button signUpButton = findViewById(R.id.welcomeSignUpButton);

        AnimUtils.bounceClick(loginButton);
        AnimUtils.bounceClick(signUpButton);

        loginButton.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            AnimUtils.slideForward(this);
        });

        signUpButton.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            AnimUtils.slideForward(this);
        });
    }
}