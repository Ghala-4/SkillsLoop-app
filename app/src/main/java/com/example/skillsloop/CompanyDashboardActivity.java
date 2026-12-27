package com.example.skillsloop;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class CompanyDashboardActivity extends AppCompatActivity {

    private TextView tvCompanyWelcome;
    private Button btnLogoutCompany, btnPostChallenge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_dashboard);

        tvCompanyWelcome = findViewById(R.id.tvCompanyWelcome);
        btnLogoutCompany = findViewById(R.id.btnLogoutCompany);
        btnPostChallenge = findViewById(R.id.btnPostChallenge);

        // الترحيب بالشركة باسمها المحفوظ عند التسجيل
        SharedPreferences prefs = getSharedPreferences("SkillsLoopPrefs", MODE_PRIVATE);
        String currentEmail = prefs.getString("current_email", "");
        String name = prefs.getString(currentEmail + "_name", "");
        if (!name.isEmpty()) {
            tvCompanyWelcome.setText("Welcome, " + name + "!");
        }

        btnPostChallenge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnPostChallenge.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(CompanyDashboardActivity.this, PostChallengeActivity.class);
                        startActivity(intent);
                    }
                });            }
        });

        Button btnApplicants = findViewById(R.id.btnApplicants);
        btnApplicants.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CompanyDashboardActivity.this, ApplicantsActivity.class);
                startActivity(intent);
            }
        });

        btnLogoutCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // مسح الجلسة الحالية فقط، بدون حذف الحساب
                prefs.edit().remove("current_email").apply();
                Toast.makeText(CompanyDashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(CompanyDashboardActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
