package com.example.myapplication_java;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login extends AppCompatActivity {

    Button btnLogin_login;
    EditText inputName, inputPassword;
    TextView signUpTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        inputName = findViewById(R.id.LoginName);
        inputPassword = findViewById(R.id.LoginPassword);
        btnLogin_login = findViewById(R.id.btnLogin_Login);
        signUpTextView = findViewById(R.id.signUpTextView);

        // 🔹 Handle Sign-Up redirect
        signUpTextView.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, Register.class);
            startActivity(intent);
        });

        // 🔹 Handle Login button
        btnLogin_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String nameStored = inputName.getText().toString().trim();
                String passwordStored = inputPassword.getText().toString().trim();

                if (nameStored.isEmpty() || passwordStored.isEmpty()) {
                    Toast.makeText(Login.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                verifyUser(nameStored, passwordStored);
            }
        });
    }

    private void verifyUser(String name, String enteredPassword) {
        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);
        Call<List<User>> call = api.getUsers("*");

        call.enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<User> users = response.body();
                    boolean found = false;

                    for (User u : users) {
                        if (u.email != null && u.email.equalsIgnoreCase(name)) {
                            found = true;
                            boolean ok = PasswordHasher.verifyPassword(enteredPassword, u.password);

                            if (ok) {
                                Toast.makeText(Login.this, "Login successful!", Toast.LENGTH_SHORT).show();

                                // ✅ Check if profile already completed
                                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                                boolean profileCompleted = prefs.getBoolean("profile_completed", false);

                                Intent intent;
                                if (profileCompleted) {
                                    // Go straight to Dashboard
                                    intent = new Intent(Login.this, Dashboard.class);
                                } else {
                                    // Go to ProfileDetails (first-time setup)
                                    intent = new Intent(Login.this, Dashboard.class);
                                    intent.putExtra("email", u.email);
                                }

                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(Login.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        }
                    }

                    if (!found) {
                        Toast.makeText(Login.this, "User not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Login.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                Toast.makeText(Login.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
