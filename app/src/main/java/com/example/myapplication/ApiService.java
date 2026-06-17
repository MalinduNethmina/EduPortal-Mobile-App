package com.example.myapplication;

import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ── AUTH ──────────────────────────────────────────────────
    @POST("login.php")
    Call<Map<String, Object>> login(@Body Map<String, String> body);

    @POST("register.php")
    Call<Map<String, Object>> register(@Body Map<String, String> body);

    // ── COURSES ───────────────────────────────────────────────
    @GET("courses.php")
    Call<Map<String, Object>> getCourses();

    @POST("courses.php")
    Call<Map<String, Object>> addCourse(@Body Map<String, String> body);

    @PUT("courses.php")
    Call<Map<String, Object>> updateCourse(@Body Map<String, String> body);

    @HTTP(method = "DELETE", path = "courses.php", hasBody = true)
    Call<Map<String, Object>> deleteCourse(@Body Map<String, String> body);

    // ── LECTURERS ─────────────────────────────────────────────
    @GET("lecturers.php")
    Call<Map<String, Object>> getLecturers();

    @POST("lecturers.php")
    Call<Map<String, Object>> addLecturer(@Body Map<String, String> body);

    @PUT("lecturers.php")
    Call<Map<String, Object>> updateLecturer(@Body Map<String, String> body);

    @HTTP(method = "DELETE", path = "lecturers.php", hasBody = true)
    Call<Map<String, Object>> deleteLecturer(@Body Map<String, String> body);

    // ── STUDENTS ──────────────────────────────────────────────
    @GET("students.php")
    Call<Map<String, Object>> getStudents(@Query("type") String type);

    @PUT("students.php")
    Call<Map<String, Object>> updateStudentStatus(@Body Map<String, String> body);

    @PUT("students.php")
    Call<Map<String, Object>> updateProfile(@Body Map<String, String> body);

    @GET("students.php")
    Call<Map<String, Object>> getProfile(@Query("email") String email);

    // ── ENROLLMENTS ───────────────────────────────────────────
    @GET("enroll.php")
    Call<Map<String, Object>> getEnrolledCourses(@Query("email") String email);

    @POST("enroll.php")
    Call<Map<String, Object>> enrollCourse(@Body Map<String, String> body);

    @POST("enroll.php")
    Call<Map<String, Object>> unenrollCourse(@Body Map<String, String> body);

    // ── FEEDBACK ──────────────────────────────────────────────
    @GET("feedback.php")
    Call<Map<String, Object>> getFeedback(@Query("course_id") String courseId);

    @POST("feedback.php")
    Call<Map<String, Object>> submitFeedback(@Body Map<String, Object> body);

    // ── UPLOAD PHOTO ──────────────────────────────────────────
    @Multipart
    @POST("upload.php")                    // Change if your backend uses different endpoint
    Call<Map<String, Object>> uploadPhoto(
            @Part("email") RequestBody email,
            @Part MultipartBody.Part photo
    );
}