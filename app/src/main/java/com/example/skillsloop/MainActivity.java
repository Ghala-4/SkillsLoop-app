package com.example.skillsloop;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private Button btnLogout, btnMySkills;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        btnMySkills = findViewById(R.id.btnMySkills);
        Button btnChallenges = findViewById(R.id.btnChallenges);

        // الترحيب بالمستخدم باسمه المحفوظ عند التسجيل
        SharedPreferences prefs = getSharedPreferences("SkillsLoopPrefs", MODE_PRIVATE);
        String currentEmail = prefs.getString("current_email", "");
        String name = prefs.getString(currentEmail + "_name", "");
        if (!name.isEmpty()) {
            tvWelcome.setText("Welcome, " + name + "!");
        }

        btnMySkills.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MySkillsActivity.class);
                startActivity(intent);
            }
        });
        btnChallenges.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ChallengesActivity.class);
                startActivity(intent);
            }
        });
        Button btnAchievements = findViewById(R.id.btnAchievements);
        btnAchievements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AchievementsActivity.class);
                startActivity(intent);
            }
        });
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // مسح الجلسة الحالية فقط، بدون حذف الحساب
                prefs.edit().remove("current_email").apply();
                Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
