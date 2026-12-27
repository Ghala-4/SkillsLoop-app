package com.example.skillsloop;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ChallengesActivity extends AppCompatActivity {

    private LinearLayout challengesContainer;
    private TextView tvEmptyChallenges;
    private FirebaseFirestore db;
    private String uid;
    private final Map<String, String> mySkills = new HashMap<>();
    private final Set<String> appliedIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenges);

        challengesContainer = findViewById(R.id.challengesContainer);
        tvEmptyChallenges = findViewById(R.id.tvEmptyChallenges);
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        loadMySkillsThenChallenges();
    }

    private void loadMySkillsThenChallenges() {
        db.collection("users").document(uid).collection("skills").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        mySkills.clear();
                        if (task.isSuccessful() && task.getResult() != null) {
                            for (QueryDocumentSnapshot doc : task.getResult()) {
                                String name = doc.getString("name");
                                if (name != null) {
                                    mySkills.put(name.toLowerCase(), doc.getString("status"));
                                }
                            }
                        }
                        loadApplicationsThenChallenges();
                    }
                });
    }

    private void loadApplicationsThenChallenges() {
        db.collection("users").document(uid).collection("applications").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        appliedIds.clear();
                        if (task.isSuccessful() && task.getResult() != null) {
                            for (QueryDocumentSnapshot doc : task.getResult()) {
                                appliedIds.add(doc.getId());
                            }
                        }
                        loadChallenges();
                    }
                });
    }

    private void loadChallenges() {
        db.collection("challenges").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        challengesContainer.removeAllViews();
                        if (!task.isSuccessful() || task.getResult() == null) {
                            tvEmptyChallenges.setVisibility(View.VISIBLE);
                            return;
                        }
                        tvEmptyChallenges.setVisibility(task.getResult().isEmpty() ? View.VISIBLE : View.GONE);
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            challengesContainer.addView(buildChallengeCard(doc));
                        }
                    }
                });
    }

    private int matchPercent(String requiredSkill) {
        if (requiredSkill == null) {
            return 0;
        }
        String status = mySkills.get(requiredSkill.toLowerCase());
        if (status == null) {
            return 0;
        }
        return "Evidence attached".equals(status) ? 100 : 70;
    }

    private View buildChallengeCard(final QueryDocumentSnapshot doc) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(40, 32, 40, 32);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 32);
        card.setLayoutParams(params);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(doc.getString("title"));
        tvTitle.setTextSize(16);
        tvTitle.setTextColor(Color.parseColor("#006C35"));
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(tvTitle);

        TextView tvCompany = new TextView(this);
        tvCompany.setText(doc.getString("companyName"));
        tvCompany.setTextSize(13);
        tvCompany.setTextColor(Color.parseColor("#C9A227"));
        card.addView(tvCompany);

        String requiredSkill = doc.getString("requiredSkill");
        TextView tvSkill = new TextView(this);
        tvSkill.setText("Required skill: " + requiredSkill);
        tvSkill.setTextSize(14);
        card.addView(tvSkill);

        TextView tvDescription = new TextView(this);
        tvDescription.setText(doc.getString("description"));
        tvDescription.setTextSize(14);
        tvDescription.setTextColor(Color.parseColor("#4A5D52"));
        card.addView(tvDescription);

        int percent = matchPercent(requiredSkill);
        TextView tvMatch = new TextView(this);
        tvMatch.setTypeface(null, android.graphics.Typeface.BOLD);
        tvMatch.setTextSize(14);
        if (percent == 100) {
            tvMatch.setText("Match: 100% - You have this skill with evidence");
            tvMatch.setTextColor(Color.parseColor("#006C35"));
        } else if (percent == 70) {
            tvMatch.setText("Match: 70% - Add evidence to reach 100%");
            tvMatch.setTextColor(Color.parseColor("#C9A227"));
        } else {
            tvMatch.setText("Match: 0% - Missing skill: " + requiredSkill);
            tvMatch.setTextColor(Color.parseColor("#D32F2F"));
        }
        card.addView(tvMatch);

        final Button btnApply = new Button(this);
        boolean applied = appliedIds.contains(doc.getId());
        btnApply.setText(applied ? "Applied" : "Apply");
        btnApply.setEnabled(!applied);
        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyToChallenge(doc, btnApply);
            }
        });
        card.addView(btnApply);

        return card;
    }

    private void applyToChallenge(final QueryDocumentSnapshot doc, final Button btnApply) {
        Map<String, Object> application = new HashMap<>();
        application.put("challengeTitle", doc.getString("title"));
        application.put("requiredSkill", doc.getString("requiredSkill"));
        application.put("companyName", doc.getString("companyName"));
        application.put("companyUid", doc.getString("companyUid"));
        application.put("applicantUid", uid);
        application.put("appliedAt", System.currentTimeMillis());

        btnApply.setEnabled(false);
        db.collection("users").document(uid).collection("applications")
                .document(doc.getId()).set(application)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (!task.isSuccessful()) {
                            btnApply.setEnabled(true);
                            Toast.makeText(ChallengesActivity.this, "Could not send application", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        appliedIds.add(doc.getId());
                        btnApply.setText("Applied");
                        Toast.makeText(ChallengesActivity.this, "Application sent!", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
