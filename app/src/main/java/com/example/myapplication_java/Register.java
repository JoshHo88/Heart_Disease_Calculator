package com.example.myapplication_java;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Register extends AppCompatActivity {

    Button btnRegComp;
    EditText inputName, inputEmail, inputPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        inputName = findViewById(R.id.RegFullName);
        inputEmail = findViewById(R.id.RegEmail);
        inputPassword = findViewById(R.id.RegPassword);
        btnRegComp = findViewById(R.id.btnRegComp);

        btnRegComp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String nameStored = inputName.getText().toString().trim();
                String emailStored = inputEmail.getText().toString().trim();
                String passwordStored = inputPassword.getText().toString().trim();

                if (nameStored.isEmpty() || emailStored.isEmpty() || passwordStored.isEmpty()) {
                    Toast.makeText(Register.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                String hashedPassword = PasswordHasher.hashPassword(passwordStored);
                insertUserToSupabase(nameStored, emailStored, hashedPassword);
            }
        });
    }

    private void insertUserToSupabase(String name, String email, String password) {
        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);

        User newUser = new User();
        newUser.email = email;
        newUser.password = password;
        newUser.created_at = null;
        newUser.id = null;

        List<User> userList = new ArrayList<>();
        userList.add(newUser);

        Call<List<User>> call = api.insertUsers(userList);

        call.enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(Register.this, "Registration successful!", Toast.LENGTH_SHORT).show();

                    // ✅ Reset profile completion flag for new users
                    SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                    prefs.edit().putBoolean("profile_completed", false).apply();

                    // Go directly to profile completion screen
                    Intent intent = new Intent(Register.this, ProfileDetails.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(Register.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                Toast.makeText(Register.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
