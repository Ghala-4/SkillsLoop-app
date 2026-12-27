package com.example.skillsloop;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class PostChallengeActivity extends AppCompatActivity {

    private EditText etChallengeTitle, etRequiredSkill, etChallengeDescription;
    private Button btnPublishChallenge;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_challenge);

        etChallengeTitle = findViewById(R.id.etChallengeTitle);
        etRequiredSkill = findViewById(R.id.etRequiredSkill);
        etChallengeDescription = findViewById(R.id.etChallengeDescription);
        btnPublishChallenge = findViewById(R.id.btnPublishChallenge);
        db = FirebaseFirestore.getInstance();

        btnPublishChallenge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                publishChallenge();
            }
        });
    }

    private void publishChallenge() {
        String title = etChallengeTitle.getText().toString().trim();
        String requiredSkill = etRequiredSkill.getText().toString().trim();
        String description = etChallengeDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etChallengeTitle.setError("Enter a title");
            etChallengeTitle.requestFocus();
            return;
        }
        if (requiredSkill.isEmpty()) {
            etRequiredSkill.setError("Enter the required skill");
            etRequiredSkill.requestFocus();
            return;
        }
        if (description.isEmpty()) {
            etChallengeDescription.setError("Enter a description");
            etChallengeDescription.requestFocus();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SkillsLoopPrefs", MODE_PRIVATE);
        String companyEmail = prefs.getString("current_email", "");
        String companyName = prefs.getString(companyEmail + "_name", "Company");
        String companyUid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        Map<String, Object> challenge = new HashMap<>();
        challenge.put("title", title);
        challenge.put("requiredSkill", requiredSkill);
        challenge.put("description", description);
        challenge.put("companyName", companyName);
        challenge.put("companyUid", companyUid);
        challenge.put("createdAt", System.currentTimeMillis());

        btnPublishChallenge.setEnabled(false);
        db.collection("challenges").add(challenge)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        btnPublishChallenge.setEnabled(true);
                        if (!task.isSuccessful()) {
                            Toast.makeText(PostChallengeActivity.this, "Could not publish challenge", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Toast.makeText(PostChallengeActivity.this, "Challenge published!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }
}
