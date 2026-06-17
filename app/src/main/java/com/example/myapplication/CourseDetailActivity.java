package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourseDetailActivity extends AppCompatActivity {

    String[] course;
    String studentEmail;
    String courseId;
    boolean isEnrolled = false;

    private TextView tvCourseCode, tvCourseName, tvPrice, tvInstructor, tvCredits,
            tvSchedule, tvDescription, tvCareerPaths, tvAvgRating, tvEnrollStatus;
    private RatingBar ratingBarAvg, ratingBarInput;
    private MaterialButton btnEnroll, btnUnenroll, btnSubmitFeedback, btnBack;
    private TextInputEditText etFeedback;
    private RecyclerView recyclerFeedback;
    private LinearLayout feedbackSection;
    private ProgressBar progressEnroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        course = (String[]) getIntent().getSerializableExtra("course");
        studentEmail = getIntent().getStringExtra("studentEmail");

        if (course == null || studentEmail == null) {
            Toast.makeText(this, "Error loading course details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        courseId = course[0];

        bindViews();
        populateDetails();
        checkEnrollmentStatus();
        loadFeedback();

        btnBack.setOnClickListener(v -> finish());
    }

    void bindViews() {
        tvCourseCode      = findViewById(R.id.tvCourseCode);
        tvCourseName      = findViewById(R.id.tvCourseName);
        tvPrice           = findViewById(R.id.tvPrice);
        tvInstructor      = findViewById(R.id.tvInstructor);
        tvCredits         = findViewById(R.id.tvCredits);
        tvSchedule        = findViewById(R.id.tvSchedule);
        tvDescription     = findViewById(R.id.tvDescription);
        tvCareerPaths     = findViewById(R.id.tvCareerPaths);
        tvAvgRating       = findViewById(R.id.tvAvgRating);
        ratingBarAvg      = findViewById(R.id.ratingBarAvg);
        btnEnroll         = findViewById(R.id.btnEnroll);
        btnUnenroll       = findViewById(R.id.btnUnenroll);
        tvEnrollStatus    = findViewById(R.id.tvEnrollStatus);
        feedbackSection   = findViewById(R.id.feedbackSection);
        ratingBarInput    = findViewById(R.id.ratingBarInput);
        etFeedback        = findViewById(R.id.etFeedback);
        btnSubmitFeedback = findViewById(R.id.btnSubmitFeedback);
        recyclerFeedback  = findViewById(R.id.recyclerFeedback);
        progressEnroll    = findViewById(R.id.progressEnroll);
        btnBack           = findViewById(R.id.btnBack);
    }

    void populateDetails() {
        tvCourseCode.setText(course[2]);
        tvCourseName.setText(course[1]);
        tvPrice.setText("$" + course[6]);
        tvInstructor.setText("👨‍🏫 Instructor: " + course[4]);
        tvCredits.setText("📚 Credits: " + course[3]);
        tvSchedule.setText("🕐 Schedule: " + course[5]);
        tvDescription.setText(course[7]);
        tvCareerPaths.setText(course[8]);
    }

    // ─── ENROLLMENT ────────────────────────────────────────────
    void checkEnrollmentStatus() {
        progressEnroll.setVisibility(View.VISIBLE);
        btnEnroll.setVisibility(View.GONE);
        btnUnenroll.setVisibility(View.GONE);

        ApiClient.getApi().getEnrolledCourses(studentEmail).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                progressEnroll.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> courses = (List<Map<String, Object>>) response.body().get("courses");
                    isEnrolled = false;
                    if (courses != null) {
                        for (Map<String, Object> c : courses) {
                            if (courseId.equals(String.valueOf(c.get("course_id")))) {
                                isEnrolled = true;
                                break;
                            }
                        }
                    }
                    setEnrolledUI(isEnrolled);
                    if (isEnrolled) loadMyFeedback();
                } else {
                    setEnrolledUI(false);
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progressEnroll.setVisibility(View.GONE);
                setEnrolledUI(false);
                Toast.makeText(CourseDetailActivity.this, "Failed to check enrollment", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void setEnrolledUI(boolean enrolled) {
        isEnrolled = enrolled;
        if (enrolled) {
            btnEnroll.setVisibility(View.GONE);
            btnUnenroll.setVisibility(View.VISIBLE);
            tvEnrollStatus.setVisibility(View.VISIBLE);
            tvEnrollStatus.setText("✅ You are enrolled in this course");
            feedbackSection.setVisibility(View.VISIBLE);
            setupUnenrollButton();
        } else {
            btnUnenroll.setVisibility(View.GONE);
            feedbackSection.setVisibility(View.GONE);
            tvEnrollStatus.setVisibility(View.GONE);
            setupEnrollButton();
        }
    }

    void setupEnrollButton() {
        btnEnroll.setVisibility(View.VISIBLE);
        btnEnroll.setEnabled(true);
        btnEnroll.setText("🎓 Enroll Now");
        btnEnroll.setOnClickListener(v -> enrollCourse());
    }

    void setupUnenrollButton() {
        btnUnenroll.setEnabled(true);
        btnUnenroll.setText("Remove Enrollment");
        btnUnenroll.setOnClickListener(v -> showUnenrollDialog());
    }

    private void showUnenrollDialog() {
        new AlertDialog.Builder(this, R.style.DarkDialog)
                .setTitle("Remove Enrollment")
                .setMessage("Remove yourself from " + course[1] + "?\n\nYour feedback will also be deleted.")
                .setPositiveButton("Remove", (dialog, which) -> unenrollCourse())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Enroll & Unenroll methods remain same as before (they were working)

    void enrollCourse() { /* ... keep your existing enrollCourse() ... */ }
    void unenrollCourse() { /* ... keep your existing unenrollCourse() ... */ }

    private void resetEnrollButton() {
        btnEnroll.setEnabled(true);
        btnEnroll.setText("🎓 Enroll Now");
    }

    private void resetUnenrollButton() {
        btnUnenroll.setEnabled(true);
        btnUnenroll.setText("Remove Enrollment");
    }

    // ─── FEEDBACK ──────────────────────────────────────────────
    void loadFeedback() {
        ApiClient.getApi().getFeedback(courseId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();

                    Object avgObj = body.get("average_rating");
                    float avg = avgObj != null ? Float.parseFloat(avgObj.toString()) : 0f;
                    ratingBarAvg.setRating(avg);
                    tvAvgRating.setText(avg > 0 ? String.format("%.1f / 5.0", avg) : "No ratings yet");

                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) body.get("feedback");
                    ArrayList<String[]> list = new ArrayList<>();
                    if (rawList != null) {
                        for (Map<String, Object> f : rawList) {
                            list.add(new String[]{
                                    str(f, "reviewer_name"),
                                    str(f, "rating"),
                                    str(f, "comment"),
                                    str(f, "date_posted")
                            });
                        }
                    }
                    FeedbackAdapter adapter = new FeedbackAdapter(CourseDetailActivity.this, list);
                    recyclerFeedback.setLayoutManager(new LinearLayoutManager(CourseDetailActivity.this));
                    recyclerFeedback.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(CourseDetailActivity.this, "Failed to load feedback", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void loadMyFeedback() {
        ApiClient.getApi().getFeedback(courseId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> feedbackList = (List<Map<String, Object>>) response.body().get("feedback");
                    if (feedbackList != null) {
                        for (Map<String, Object> f : feedbackList) {
                            if (studentEmail.equals(str(f, "email"))) {
                                ratingBarInput.setRating(Float.parseFloat(str(f, "rating")));
                                etFeedback.setText(str(f, "comment"));
                                btnSubmitFeedback.setText("Update Feedback");
                                break;
                            }
                        }
                    }
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });
    }

    void submitFeedback() {
        int rating = (int) ratingBarInput.getRating();
        String comment = etFeedback.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Please select a star rating", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("email", studentEmail);
        body.put("course_id", courseId);
        body.put("rating", rating);
        body.put("comment", comment);

        btnSubmitFeedback.setEnabled(false);
        btnSubmitFeedback.setText("Submitting...");

        ApiClient.getApi().submitFeedback(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnSubmitFeedback.setEnabled(true);
                btnSubmitFeedback.setText("Submit Feedback");

                if (response.isSuccessful() && response.body() != null &&
                        Boolean.TRUE.equals(response.body().get("success"))) {

                    Toast.makeText(CourseDetailActivity.this, "✅ Feedback submitted successfully!", Toast.LENGTH_SHORT).show();
                    etFeedback.setText("");
                    ratingBarInput.setRating(0);
                    loadFeedback();        // Refresh
                } else {
                    Toast.makeText(CourseDetailActivity.this, "❌ Failed to submit feedback", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnSubmitFeedback.setEnabled(true);
                btnSubmitFeedback.setText("Submit Feedback");
                Toast.makeText(CourseDetailActivity.this, "❌ Server error - Check connection", Toast.LENGTH_SHORT).show();
            }
        });
    }

    String str(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : "";
    }
}