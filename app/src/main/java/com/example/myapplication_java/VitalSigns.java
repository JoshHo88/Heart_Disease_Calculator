package com.example.myapplication_java;

public class VitalSigns {
    public String id;
    public String user_email;
    public String heart_rate;
    public String blood_pressure;
    public String cholesterol;
    public String symptoms;
    public String created_at;

    public VitalSigns() {}

    public VitalSigns(String user_email, String heart_rate, String blood_pressure,
                      String cholesterol, String symptoms) {
        this.user_email = user_email;
        this.heart_rate = heart_rate;
        this.blood_pressure = blood_pressure;
        this.cholesterol = cholesterol;
        this.symptoms = symptoms;
    }
}