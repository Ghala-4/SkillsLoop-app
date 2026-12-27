package com.example.skillsloop;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.HashMap;
import java.util.Map;

public class MySkillsActivity extends AppCompatActivity {

    private EditText etSkillName, etEvidence;
    private Button btnAddSkill;
    private LinearLayout skillsContainer;
    private TextView tvEmptySkills;
    private FirebaseFirestore db;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_skills);

        etSkillName = findViewById(R.id.etSkillName);
        etEvidence = findViewById(R.id.etEvidence);
        btnAddSkill = findViewById(R.id.btnAddSkill);
        skillsContainer = findViewById(R.id.skillsContainer);
        tvEmptySkills = findViewById(R.id.tvEmptySkills);

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        btnAddSkill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addSkill();
            }
        });

        loadSkills();
    }

    private void addSkill() {
        String skillName = etSkillName.getText().toString().trim();
        String evidence = etEvidence.getText().toString().trim();

        if (skillName.isEmpty()) {
            etSkillName.setError("Enter a skill name");
            etSkillName.requestFocus();
            return;
        }

        String status = evidence.isEmpty() ? "Self-added" : "Evidence attached";

        Map<String, Object> skill = new HashMap<>();
        skill.put("name", skillName);
        skill.put("evidence", evidence);
        skill.put("status", status);

        btnAddSkill.setEnabled(false);
        db.collection("users").document(uid).collection("skills").add(skill)
                .addOnCompleteListener(new OnCompleteListener<com.google.firebase.firestore.DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<com.google.firebase.firestore.DocumentReference> task) {
                        btnAddSkill.setEnabled(true);
                        if (!task.isSuccessful()) {
                            Toast.makeText(MySkillsActivity.this, "Could not save skill", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        etSkillName.setText("");
                        etEvidence.setText("");
                        Toast.makeText(MySkillsActivity.this, "Skill added!", Toast.LENGTH_SHORT).show();
                        loadSkills();
                    }
                });
    }

    private void loadSkills() {
        db.collection("users").document(uid).collection("skills").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        skillsContainer.removeAllViews();
                        if (!task.isSuccessful() || task.getResult() == null) {
                            tvEmptySkills.setVisibility(View.VISIBLE);
                            return;
                        }
                        tvEmptySkills.setVisibility(task.getResult().isEmpty() ? View.VISIBLE : View.GONE);
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            skillsContainer.addView(buildSkillCard(doc));
                        }
                    }
                });
    }

    private View buildSkillCard(final QueryDocumentSnapshot doc) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(40, 32, 40, 32);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 32);
        card.setLayoutParams(params);

        TextView tvName = new TextView(this);
        tvName.setText(doc.getString("name"));
        tvName.setTextSize(16);
        tvName.setTextColor(Color.parseColor("#006C35"));
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(tvName);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(doc.getString("status"));
        tvStatus.setTextSize(13);
        tvStatus.setTextColor(Color.parseColor("#C9A227"));
        card.addView(tvStatus);

        String evidence = doc.getString("evidence");
        if (evidence != null && !evidence.isEmpty()) {
            TextView tvEvidence = new TextView(this);
            tvEvidence.setText(evidence);
            tvEvidence.setTextSize(13);
            tvEvidence.setTextColor(Color.parseColor("#4A5D52"));
            card.addView(tvEvidence);
        }

        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setTextSize(12);
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.collection("users").document(uid).collection("skills")
                        .document(doc.getId()).delete()
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                loadSkills();
                            }
                        });
            }
        });
        card.addView(btnDelete);

        return card;
    }
}
