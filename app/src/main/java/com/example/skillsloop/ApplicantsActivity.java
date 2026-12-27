package com.example.skillsloop;

import android.content.SharedPreferences;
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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.HashMap;
import java.util.Map;

public class ApplicantsActivity extends AppCompatActivity {

    private LinearLayout applicantsContainer;
    private TextView tvEmptyApplicants;
    private FirebaseFirestore db;
    private String companyUid;
    private String companyName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicants);

        applicantsContainer = findViewById(R.id.applicantsContainer);
        tvEmptyApplicants = findViewById(R.id.tvEmptyApplicants);
        db = FirebaseFirestore.getInstance();
        companyUid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        SharedPreferences prefs = getSharedPreferences("SkillsLoopPrefs", MODE_PRIVATE);
        String companyEmail = prefs.getString("current_email", "");
        companyName = prefs.getString(companyEmail + "_name", "Company");

        loadApplicants();
    }

    private void loadApplicants() {
        db.collectionGroup("applications").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        applicantsContainer.removeAllViews();
                        if (!task.isSuccessful() || task.getResult() == null) {
                            tvEmptyApplicants.setVisibility(View.VISIBLE);
                            return;
                        }
                        int count = 0;
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            if (companyUid.equals(doc.getString("companyUid"))) {
                                applicantsContainer.addView(buildApplicantCard(doc));
                                count++;
                            }
                        }
                        tvEmptyApplicants.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
                    }
                });
    }

    private View buildApplicantCard(final QueryDocumentSnapshot doc) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(40, 32, 40, 32);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 32);
        card.setLayoutParams(params);

        final TextView tvName = new TextView(this);
        tvName.setText("Applicant");
        tvName.setTextSize(16);
        tvName.setTextColor(Color.parseColor("#006C35"));
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(tvName);

        String applicantUid = doc.getString("applicantUid");
        if (applicantUid != null) {
            db.collection("users").document(applicantUid).get()
                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                            if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                                String name = task.getResult().getString("name");
                                if (name != null && !name.isEmpty()) {
                                    tvName.setText(name);
                                }
                            }
                        }
                    });
        }

        TextView tvChallenge = new TextView(this);
        tvChallenge.setText("Challenge: " + doc.getString("challengeTitle")
                + " (" + doc.getString("requiredSkill") + ")");
        tvChallenge.setTextSize(14);
        tvChallenge.setTextColor(Color.parseColor("#4A5D52"));
        card.addView(tvChallenge);

        final int[] selectedStars = {5};
        final Button[] starButtons = new Button[5];
        LinearLayout starsRow = new LinearLayout(this);
        starsRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 5; i++) {
            final int starValue = i + 1;
            Button starButton = new Button(this);
            starButton.setText("★");
            starButton.setTextSize(22);
            starButton.setTextColor(Color.parseColor("#C9A227"));
            starButton.setBackgroundColor(Color.TRANSPARENT);
            starButton.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            starButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedStars[0] = starValue;
                    for (int j = 0; j < 5; j++) {
                        starButtons[j].setTextColor(j < starValue
                                ? Color.parseColor("#C9A227")
                                : Color.parseColor("#BDBDBD"));
                    }
                }
            });
            starButtons[i] = starButton;
            starsRow.addView(starButton);
        }
        card.addView(starsRow);

        Button btnRate = new Button(this);
        btnRate.setText("Submit Rating");
        btnRate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitRating(doc, selectedStars[0]);
            }
        });
        card.addView(btnRate);

        return card;
    }

    private void submitRating(QueryDocumentSnapshot doc, int stars) {
        String applicantUid = doc.getString("applicantUid");
        if (applicantUid == null) {
            Toast.makeText(this, "Applicant not found", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> rating = new HashMap<>();
        rating.put("challengeTitle", doc.getString("challengeTitle"));
        rating.put("requiredSkill", doc.getString("requiredSkill"));
        rating.put("companyName", companyName);
        rating.put("stars", stars);
        rating.put("ratedAt", System.currentTimeMillis());

        db.collection("users").document(applicantUid).collection("ratings").add(rating)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        Toast.makeText(ApplicantsActivity.this,
                                task.isSuccessful() ? "Rating submitted!" : "Could not submit rating",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
