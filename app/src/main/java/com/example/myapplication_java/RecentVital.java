package com.example.myapplication_java;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecentVital extends AppCompatActivity {

    Button btnVitalsBack;
    TextView tvPatientAge, tvPatientGender, tvPatientWeight, tvPatientHeight, tvPatientSmoker,
            tvPatientHeartDisease, tvPatientDiabetes, tvPatientHypertension;
    LinearLayout vitalSignsContainer;

    private String userEmail;

    // 🔹 Define SharedPreferences keys
    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String AGE = "age";
    public static final String GENDER = "gender";
    public static final String WEIGHT = "weight";
    public static final String HEIGHT = "height";
    public static final String SMOKER = "smoker";
    public static final String HEART_DISEASE = "heart_disease";
    public static final String DIABETES = "diabetes";
    public static final String HYPERTENSION = "hypertension";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.recent_vitals);

        // Get user email
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        initializeViews();
        loadPatientData();
        loadVitalSignsHistory();

        btnVitalsBack.setOnClickListener(v -> {
            Intent intent = new Intent(RecentVital.this, Dashboard.class);
            startActivity(intent);
        });
    }

    private void initializeViews() {
        tvPatientAge = findViewById(R.id.tvPatientAge);
        tvPatientGender = findViewById(R.id.tvPatientGender);
        tvPatientWeight = findViewById(R.id.tvPatientWeight);
        tvPatientHeight = findViewById(R.id.tvPatientHeight);
        tvPatientSmoker = findViewById(R.id.tvPatientSmoker);
        tvPatientHeartDisease = findViewById(R.id.tvPatientHeartDisease);
        tvPatientDiabetes = findViewById(R.id.tvPatientDiabetes);
        tvPatientHypertension = findViewById(R.id.tvPatientHypertension);
        vitalSignsContainer = findViewById(R.id.vitalSignsContainer);
        btnVitalsBack = findViewById(R.id.btnBackVitals);
    }

    private void loadPatientData() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);

        String age = sharedPreferences.getString(AGE, "N/A");
        String gender = sharedPreferences.getString(GENDER, "N/A");
        String weight = sharedPreferences.getString(WEIGHT, "N/A");
        String height = sharedPreferences.getString(HEIGHT, "N/A");
        String smoker = sharedPreferences.getString(SMOKER, "N/A");
        boolean hasHeartDisease = sharedPreferences.getBoolean(HEART_DISEASE, false);
        boolean hasDiabetes = sharedPreferences.getBoolean(DIABETES, false);
        boolean hasHypertension = sharedPreferences.getBoolean(HYPERTENSION, false);

        tvPatientAge.setText("Age: " + age);
        tvPatientGender.setText("Gender: " + gender);
        tvPatientWeight.setText("Weight: " + weight);
        tvPatientHeight.setText("Height: " + height);
        tvPatientSmoker.setText("Smoker: " + smoker);
        tvPatientHeartDisease.setText("Heart Disease: " + (hasHeartDisease ? "Yes" : "No"));
        tvPatientDiabetes.setText("Diabetes: " + (hasDiabetes ? "Yes" : "No"));
        tvPatientHypertension.setText("Hypertension: " + (hasHypertension ? "Yes" : "No"));
    }

    private void loadVitalSignsHistory() {
        if (userEmail.isEmpty()) return;

        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);
        Call<List<VitalSigns>> call = api.getVitalSignsByEmail(
                userEmail,
                "*",
                "created_at.desc",
                "4"
        );

        call.enqueue(new Callback<List<VitalSigns>>() {
            @Override
            public void onResponse(Call<List<VitalSigns>> call, Response<List<VitalSigns>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayVitalSignsHistory(response.body());
                } else {
                    showNoDataMessage();
                }
            }

            @Override
            public void onFailure(Call<List<VitalSigns>> call, Throwable t) {
                showNoDataMessage();
            }
        });
    }

    private void displayVitalSignsHistory(List<VitalSigns> vitalSignsList) {
        vitalSignsContainer.removeAllViews();

        if (vitalSignsList.isEmpty()) {
            showNoDataMessage();
            return;
        }

        for (VitalSigns vital : vitalSignsList) {
            CardView cardView = createVitalSignCard(vital);
            vitalSignsContainer.addView(cardView);
        }
    }

    private CardView createVitalSignCard(VitalSigns vital) {
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(0, 0, 0, 16);
        cardView.setLayoutParams(layoutParams);
        cardView.setCardElevation(8);
        cardView.setRadius(16);
        cardView.setCardBackgroundColor(getColor(android.R.color.white));

        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setPadding(32, 32, 32, 32);

        // Format date - FIXED: Use created_at instead of created_date
        String displayDate = vital.created_at != null ?
                vital.created_at.split(" ")[0] : "Unknown date";

        TextView dateText = new TextView(this);
        dateText.setText("Date: " + displayDate);
        dateText.setTextSize(16);
        dateText.setTextColor(getColor(android.R.color.black));
        dateText.setPadding(0, 0, 0, 8);

        TextView heartRateText = new TextView(this);
        heartRateText.setText("Heart Rate: " + vital.heart_rate + " bpm");
        heartRateText.setTextSize(14);
        heartRateText.setPadding(0, 0, 0, 4);

        TextView bloodPressureText = new TextView(this);
        bloodPressureText.setText("Blood Pressure: " + vital.blood_pressure);
        bloodPressureText.setTextSize(14);
        bloodPressureText.setPadding(0, 0, 0, 4);

        TextView cholesterolText = new TextView(this);
        cholesterolText.setText("Cholesterol: " + vital.cholesterol + " mg/dL");
        cholesterolText.setTextSize(14);
        cholesterolText.setPadding(0, 0, 0, 8);

        // Parse symptoms from JSON array
        String symptomsText = "Symptoms: ";
        try {
            if (vital.symptoms != null && !vital.symptoms.equals("[]")) {
                symptomsText += vital.symptoms.replace("[", "").replace("]", "").replace("\"", "");
            } else {
                symptomsText += "None";
            }
        } catch (Exception e) {
            symptomsText += "Error parsing symptoms";
        }

        TextView symptomsTextView = new TextView(this);
        symptomsTextView.setText(symptomsText);
        symptomsTextView.setTextSize(12);
        symptomsTextView.setTextColor(getColor(android.R.color.darker_gray));

        cardContent.addView(dateText);
        cardContent.addView(heartRateText);
        cardContent.addView(bloodPressureText);
        cardContent.addView(cholesterolText);
        cardContent.addView(symptomsTextView);

        cardView.addView(cardContent);
        return cardView;
    }

    private void showNoDataMessage() {
        TextView noDataText = new TextView(this);
        noDataText.setText("No vital signs history found");
        noDataText.setTextSize(16);
        noDataText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        noDataText.setPadding(0, 32, 0, 32);
        vitalSignsContainer.addView(noDataText);
    }
}