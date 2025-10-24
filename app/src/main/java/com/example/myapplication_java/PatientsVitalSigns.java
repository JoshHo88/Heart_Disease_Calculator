package com.example.myapplication_java;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientsVitalSigns extends AppCompatActivity {

    Button btnVitalNext, btnVitalBack, btnSelectSymptoms;
    EditText inputHeartRate, inputBloodPressure, inputCholesterol;
    TextView tvSelectedSymptoms, tvLastEntry;

    private List<String> selectedSymptoms = new ArrayList<>();
    private String userEmail;

    // Heart disease symptoms list
    private final String[] HEART_DISEASE_SYMPTOMS = {
            "Chest pain or discomfort",
            "Shortness of breath",
            "Heart palpitations",
            "Dizziness or lightheadedness",
            "Fatigue",
            "Swelling in legs, ankles, or feet",
            "Rapid heartbeat",
            "Pain in neck, jaw, or throat",
            "Pain in upper abdomen or back",
            "Nausea or vomiting",
            "Cold sweats",
            "Fainting"
    };

    private static final String TAG = "PatientsVitalSigns";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patients_vital_signs);

        // Get user email from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        Log.d(TAG, "User email from preferences: " + (userEmail.isEmpty() ? "EMPTY" : userEmail));

        initializeViews();
        setupClickListeners();
        loadLastVitalSigns();

        // Test database connection
        testDatabaseConnection();
    }

    private void initializeViews() {
        inputHeartRate = findViewById(R.id.patientHeartRate);
        inputBloodPressure = findViewById(R.id.patientBloodPressure);
        inputCholesterol = findViewById(R.id.patientCholesterol);
        btnSelectSymptoms = findViewById(R.id.btnSelectSymptoms);
        tvSelectedSymptoms = findViewById(R.id.tvSelectedSymptoms);
        tvLastEntry = findViewById(R.id.tvLastEntry);

        btnVitalNext = findViewById(R.id.btnVitalSignsNext);
        btnVitalBack = findViewById(R.id.btnRestultsBack);
    }

    private void setupClickListeners() {
        btnSelectSymptoms.setOnClickListener(v -> showSymptomsDialog());

        btnVitalNext.setOnClickListener(v -> saveVitalSigns());

        btnVitalBack.setOnClickListener(v -> {
            Intent intent = new Intent(PatientsVitalSigns.this, Dashboard.class);
            startActivity(intent);
            finish();
        });
    }

    private void showSymptomsDialog() {
        // Create a boolean array for selected items
        final boolean[] checkedItems = new boolean[HEART_DISEASE_SYMPTOMS.length];

        // Initialize with current selections
        for (int i = 0; i < HEART_DISEASE_SYMPTOMS.length; i++) {
            checkedItems[i] = selectedSymptoms.contains(HEART_DISEASE_SYMPTOMS[i]);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Heart Disease Symptoms")
                .setMultiChoiceItems(HEART_DISEASE_SYMPTOMS, checkedItems, (dialog, which, isChecked) -> {
                    checkedItems[which] = isChecked;
                })
                .setPositiveButton("OK", (dialog, id) -> {
                    selectedSymptoms.clear();
                    for (int i = 0; i < HEART_DISEASE_SYMPTOMS.length; i++) {
                        if (checkedItems[i]) {
                            selectedSymptoms.add(HEART_DISEASE_SYMPTOMS[i]);
                        }
                    }
                    updateSelectedSymptomsText();
                })
                .setNegativeButton("Cancel", (dialog, id) -> {
                    // User cancelled the dialog
                });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void updateSelectedSymptomsText() {
        if (selectedSymptoms.isEmpty()) {
            tvSelectedSymptoms.setText("No symptoms selected");
        } else {
            String symptomsText = String.join(", ", selectedSymptoms);
            if (symptomsText.length() > 50) {
                symptomsText = symptomsText.substring(0, 47) + "...";
            }
            tvSelectedSymptoms.setText(symptomsText);
        }
    }

    private void saveVitalSigns() {
        String heartRate = inputHeartRate.getText().toString().trim();
        String bloodPressure = inputBloodPressure.getText().toString().trim();
        String cholesterol = inputCholesterol.getText().toString().trim();

        // Validation
        if (heartRate.isEmpty()) {
            inputHeartRate.setError("Heart rate is required");
            return;
        }
        if (bloodPressure.isEmpty()) {
            inputBloodPressure.setError("Blood pressure is required");
            return;
        }
        if (cholesterol.isEmpty()) {
            inputCholesterol.setError("Cholesterol is required");
            return;
        }

        if (userEmail.isEmpty()) {
            Toast.makeText(this, "User not logged in. Please login again.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "User email is empty - cannot save vital signs");
            return;
        }

        // Convert symptoms list to JSON array string
        String symptomsJson = new JSONArray(selectedSymptoms).toString();
        String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        try {
            JSONObject vitalSigns = new JSONObject();
            vitalSigns.put("user_email", userEmail);
            vitalSigns.put("heart_rate", heartRate);
            vitalSigns.put("blood_pressure", bloodPressure);
            vitalSigns.put("cholesterol", cholesterol);
            vitalSigns.put("symptoms", symptomsJson);
            vitalSigns.put("created_at", currentTime);

            String requestBodyString = "[" + vitalSigns.toString() + "]";
            Log.d(TAG, "Sending vital signs data: " + requestBodyString);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json"),
                    requestBodyString
            );

            SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);
            Call<ResponseBody> call = api.insertVitalSigns(body);

            Toast.makeText(this, "Saving vital signs...", Toast.LENGTH_SHORT).show();

            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    Log.d(TAG, "Response received. Code: " + response.code());

                    if (response.isSuccessful()) {
                        Log.d(TAG, "Vital signs saved successfully");
                        runOnUiThread(() -> {
                            Toast.makeText(PatientsVitalSigns.this, "Vital signs saved successfully!", Toast.LENGTH_SHORT).show();
                            clearForm();
                            loadLastVitalSigns();
                        });
                    } else {
                        // Create final variable for error message
                        final StringBuilder errorMessageBuilder = new StringBuilder();
                        errorMessageBuilder.append("Failed to save vital signs. Error code: ").append(response.code());

                        try {
                            if (response.errorBody() != null) {
                                String errorBody = response.errorBody().string();
                                errorMessageBuilder.append("\nError details: ").append(errorBody);
                                Log.e(TAG, "Error response body: " + errorBody);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing error body", e);
                        }

                        final String errorMessage = errorMessageBuilder.toString();
                        Log.e(TAG, errorMessage);

                        runOnUiThread(() ->
                                Toast.makeText(PatientsVitalSigns.this, errorMessage, Toast.LENGTH_LONG).show()
                        );
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    final String errorMsg = "Network error: " + t.getMessage();
                    Log.e(TAG, errorMsg, t);
                    runOnUiThread(() ->
                            Toast.makeText(PatientsVitalSigns.this, errorMsg, Toast.LENGTH_LONG).show()
                    );
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Error creating JSON request", e);
            Toast.makeText(this, "Error creating request: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadLastVitalSigns() {
        if (userEmail.isEmpty()) {
            Log.d(TAG, "Cannot load last vital signs - user email empty");
            return;
        }

        Log.d(TAG, "Loading last vital signs for user: " + userEmail);

        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);
        Call<List<VitalSigns>> call = api.getVitalSignsByEmail(
                userEmail,
                "*",
                "created_at.desc",
                "1"
        );

        call.enqueue(new Callback<List<VitalSigns>>() {
            @Override
            public void onResponse(Call<List<VitalSigns>> call, Response<List<VitalSigns>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    VitalSigns lastVital = response.body().get(0);
                    Log.d(TAG, "Last vital signs loaded: " + lastVital.heart_rate + " bpm");
                    displayLastEntry(lastVital);
                } else {
                    Log.d(TAG, "No previous vital signs found or empty response");
                    runOnUiThread(() ->
                            tvLastEntry.setText("No previous entries found")
                    );
                }
            }

            @Override
            public void onFailure(Call<List<VitalSigns>> call, Throwable t) {
                Log.e(TAG, "Failed to load last vital signs: " + t.getMessage());
                runOnUiThread(() ->
                        tvLastEntry.setText("Error loading last entry")
                );
            }
        });
    }

    private void displayLastEntry(VitalSigns vitalSigns) {
        String lastEntry = "Last Entry:\n" +
                "Heart Rate: " + vitalSigns.heart_rate + " bpm\n" +
                "Blood Pressure: " + vitalSigns.blood_pressure + "\n" +
                "Cholesterol: " + vitalSigns.cholesterol + " mg/dL";

        if (vitalSigns.symptoms != null && !vitalSigns.symptoms.equals("[]")) {
            String symptoms = vitalSigns.symptoms.replace("[", "").replace("]", "").replace("\"", "");
            if (!symptoms.isEmpty()) {
                lastEntry += "\nSymptoms: " + symptoms;
            }
        }

        tvLastEntry.setText(lastEntry);
    }

    private void clearForm() {
        inputHeartRate.setText("");
        inputBloodPressure.setText("");
        inputCholesterol.setText("");
        selectedSymptoms.clear();
        updateSelectedSymptomsText();
    }

    private void testDatabaseConnection() {
        if (userEmail.isEmpty()) return;

        Log.d(TAG, "Testing database connection...");

        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);
        Call<List<VitalSigns>> call = api.getVitalSignsByEmail(userEmail, "id", "created_at.desc", "1");

        call.enqueue(new Callback<List<VitalSigns>>() {
            @Override
            public void onResponse(Call<List<VitalSigns>> call, Response<List<VitalSigns>> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Database connection test: SUCCESS");
                } else {
                    Log.e(TAG, "Database connection test: FAILED - Code " + response.code());
                    if (response.code() == 404) {
                        Log.e(TAG, "Table 'vital_signs' might not exist. Please create it in Supabase.");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<VitalSigns>> call, Throwable t) {
                Log.e(TAG, "Database connection test: NETWORK ERROR - " + t.getMessage());
            }
        });
    }
}