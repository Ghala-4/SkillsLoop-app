package com.example.skillsloop;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterRedirect);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError("Enter a valid email");
                    etEmail.requestFocus();
                } else {
                    signIn(email, password);
                }
            }
        });

        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    private void signIn(final String email, String password) {
        btnLogin.setEnabled(false);
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            btnLogin.setEnabled(true);
                            Toast.makeText(LoginActivity.this,
                                    "Login failed. Check your email and password",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();
                        db.collection("users").document(uid).get()
                                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<DocumentSnapshot> profileTask) {
                                        btnLogin.setEnabled(true);
                                        if (!profileTask.isSuccessful()
                                                || profileTask.getResult() == null
                                                || !profileTask.getResult().exists()) {
                                            Toast.makeText(LoginActivity.this,
                                                    "Profile not found. Please register again",
                                                    Toast.LENGTH_LONG).show();
                                            return;
                                        }

                                        DocumentSnapshot profile = profileTask.getResult();
                                        String name = profile.getString("name");
                                        String userType = profile.getString("type");
                                        if (userType == null) {
                                            userType = "STUDENT";
                                        }

                                        SharedPreferences prefs = getSharedPreferences("SkillsLoopPrefs", MODE_PRIVATE);
                                        prefs.edit()
                                                .putString("current_email", email)
                                                .putString(email + "_name", name != null ? name : "")
                                                .putString(email + "_type", userType)
                                                .apply();

                                        Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(LoginActivity.this,
                                                userType.equals("COMPANY")
                                                        ? CompanyDashboardActivity.class
                                                        : MainActivity.class);
                                        startActivity(intent);
                                        finish();
                                    }
                                });
                    }
                });
    }
}
