package com.example.skillsloop;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.Locale;

public class AchievementsActivity extends AppCompatActivity {

    private LinearLayout achievementsContainer;
    private TextView tvEmptyAchievements;
    private TextView tvAverageRating;
    private FirebaseFirestore db;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        achievementsContainer = findViewById(R.id.achievementsContainer);
        tvEmptyAchievements = findViewById(R.id.tvEmptyAchievements);
        tvAverageRating = findViewById(R.id.tvAverageRating);
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        loadAchievements();
    }

    private void loadAchievements() {
        db.collection("users").document(uid).collection("ratings").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        achievementsContainer.removeAllViews();
                        if (!task.isSuccessful() || task.getResult() == null || task.getResult().isEmpty()) {
                            tvEmptyAchievements.setVisibility(View.VISIBLE);
                            tvAverageRating.setText("Average rating: - / 5");
                            return;
                        }

                        tvEmptyAchievements.setVisibility(View.GONE);
                        int totalStars = 0;
                        int count = 0;
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            achievementsContainer.addView(buildAchievementCard(doc));
                            Long stars = doc.getLong("stars");
                            if (stars != null) {
                                totalStars += stars.intValue();
                                count++;
                            }
                        }

                        double average = count > 0 ? (double) totalStars / count : 0;
                        tvAverageRating.setText(String.format(Locale.US,
                                "Average rating: %.1f / 5 from %d challenge(s)", average, count));
                    }
                });
    }

    private View buildAchievementCard(QueryDocumentSnapshot doc) {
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
        tvTitle.setText(doc.getString("challengeTitle"));
        tvTitle.setTextSize(16);
        tvTitle.setTextColor(Color.parseColor("#006C35"));
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(tvTitle);

        TextView tvDetails = new TextView(this);
        tvDetails.setText(doc.getString("companyName") + " - " + doc.getString("requiredSkill"));
        tvDetails.setTextSize(13);
        tvDetails.setTextColor(Color.parseColor("#4A5D52"));
        card.addView(tvDetails);

        Long starsValue = doc.getLong("stars");
        int stars = starsValue != null ? starsValue.intValue() : 0;
        StringBuilder starText = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            starText.append(i <= stars ? "★" : "☆");
        }

        TextView tvStars = new TextView(this);
        tvStars.setText(starText + "  " + stars + "/5");
        tvStars.setTextSize(18);
        tvStars.setTextColor(Color.parseColor("#C9A227"));
        card.addView(tvStars);

        return card;
    }
}
