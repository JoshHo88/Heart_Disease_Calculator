package com.example.myapplication_java;

import java.util.List;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseApi {

    // ===== USERS =====
    @GET("users")
    Call<List<User>> getUsers(@Query("select") String select);

    @Headers({
            "Prefer: return=representation",
            "Content-Type: application/json"
    })
    @POST("users")
    Call<List<User>> insertUsers(@Body List<User> users);

    // ===== PROFILES =====
    @Headers({
            "Prefer: return=representation",
            "Content-Type: application/json"
    })
    @POST("profiles")
    Call<ResponseBody> insertProfile(@Body RequestBody body);

    @GET("profiles")
    Call<List<ProfileDetails>> getProfilesByEmail(
            @Query("email") String emailEq,
            @Query("select") String select
    );

    // ===== LIFESTYLE ANSWERS =====
    @Headers({
            "Prefer: resolution=merge-duplicates",
            "Prefer: return=representation",
            "Content-Type: application/json"
    })
    @POST("lifestyle_answers?on_conflict=email")
    Call<ResponseBody> upsertLifestyleAnswers(@Body RequestBody body);

    // ===== VITAL SIGNS =====
    @Headers({
            "Prefer: return=representation", // Returns the inserted record
            "Content-Type: application/json"
    })
    @POST("vital_signs")
    Call<ResponseBody> insertVitalSigns(@Body RequestBody body);

    @GET("vital_signs")
    Call<List<VitalSigns>> getVitalSignsByEmail(
            @Query("user_email") String userEmailEq,
            @Query("select") String select,
            @Query("order") String order,
            @Query("limit") String limit
    );

    // Alternative method without limit parameter
    @GET("vital_signs")
    Call<List<VitalSigns>> getVitalSigns(
            @Query("user_email") String userEmailEq,
            @Query("select") String select,
            @Query("order") String order
    );
}