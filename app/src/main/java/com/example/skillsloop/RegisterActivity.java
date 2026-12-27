package com.example.skillsloop;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etRegEmail, etRegPassword;
    private RadioGroup rgUserType;
    private RadioButton rbStudent, rbCompany;
    private Button btnRegister;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName = findViewById(R.id.etFullName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        rgUserType = findViewById(R.id.rgUserType);
        rbStudent = findViewById(R.id.rbStudent);
        rbCompany = findViewById(R.id.rbCompany);
        btnRegister = findViewById(R.id.btnRegister);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etFullName.getText().toString().trim();
                String email = etRegEmail.getText().toString().trim();
                String password = etRegPassword.getText().toString().trim();

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etRegEmail.setError("Enter a valid email");
                    etRegEmail.requestFocus();
                } else if (password.length() < 6) {
                    etRegPassword.setError("Password must be at least 6 characters");
                    etRegPassword.requestFocus();
                } else {
                    int selectedId = rgUserType.getCheckedRadioButtonId();
                    String userType = selectedId == R.id.rbCompany ? "COMPANY" : "STUDENT";
                    createAccount(name, email, password, userType);
                }
            }
        });
    }

    private void createAccount(final String name, final String email, String password, final String userType) {
        btnRegister.setEnabled(false);
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            btnRegister.setEnabled(true);
                            String message = task.getException() != null
                                    ? task.getException().getMessage() : "Registration failed";
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();
                        Map<String, Object> user = new HashMap<>();
                        user.put("name", name);
                        user.put("email", email);
                        user.put("type", userType);

                        db.collection("users").document(uid).set(user)
                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> saveTask) {
                                        btnRegister.setEnabled(true);
                                        if (!saveTask.isSuccessful()) {
                                            Toast.makeText(RegisterActivity.this,
                                                    "Account created, but profile was not saved",
                                                    Toast.LENGTH_LONG).show();
                                            return;
                                        }

                                        // نسخة محلية للجلسة الحالية
                                        SharedPreferences prefs = getSharedPreferences("SkillsLoopPrefs", MODE_PRIVATE);
                                        prefs.edit()
                                                .putString("current_email", email)
                                                .putString(email + "_name", name)
                                                .putString(email + "_type", userType)
                                                .apply();

                                        Toast.makeText(RegisterActivity.this,
                                                userType.equals("COMPANY")
                                                        ? "Company Account Created!"
                                                        : "Student Account Created!",
                                                Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(RegisterActivity.this,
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
