package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivLogo = findViewById(R.id.ivLogo);
        TextView tvAppName = findViewById(R.id.tvAppName);
        TextView tvTagline = findViewById(R.id.tvTagline);

        // Start invisible
        ivLogo.setAlpha(0f);
        ivLogo.setScaleX(0f);
        ivLogo.setScaleY(0f);
        tvAppName.setAlpha(0f);
        tvTagline.setAlpha(0f);

        // Logo animation
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(ivLogo, View.SCALE_X, 0f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(ivLogo, View.SCALE_Y, 0f, 1f);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(ivLogo, View.ALPHA, 0f, 1f);
        AnimatorSet logoAnim = new AnimatorSet();
        logoAnim.playTogether(scaleX, scaleY, fadeIn);
        logoAnim.setDuration(700);
        logoAnim.setInterpolator(new OvershootInterpolator());
        logoAnim.start();

        // Text animations
        tvAppName.animate().alpha(1f).translationYBy(-20f).setStartDelay(500).setDuration(500).start();
        tvTagline.animate().alpha(1f).translationYBy(-20f).setStartDelay(700).setDuration(500).start();

        // Navigate after 2.5 seconds
        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("StudentApp", MODE_PRIVATE);
            String email = prefs.getString("loggedEmail", "");
            String role = prefs.getString("role", "");

            Intent intent;
            if (!email.isEmpty()) {
                intent = new Intent(this,
                        role.equals("admin") ? AdminDashboardActivity.class : StudentDashboardActivity.class);
            } else {
                intent = new Intent(this, LoginActivity.class);
            }
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2500);
    }
}