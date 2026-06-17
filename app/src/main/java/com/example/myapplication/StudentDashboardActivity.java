package com.example.myapplication;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentDashboardActivity extends AppCompatActivity {

    RecyclerView recyclerCourses, recyclerEnrolled;
    MaterialButton btnLogout;
    TextView tvStudentName, tvGreeting;
    TextView tvProfileName, tvProfileEmail, tvProfileStudentId, tvEnrolledCount, tvEnrolledBadge;
    LinearLayout tabCourses, tabEnrolled, tabProfile;
    View sectionCourses, sectionEnrolled, sectionProfile;

    // Profile edit fields
    ImageView imgProfilePhoto;
    TextInputEditText etEditName, etEditStudentId, etEditPassword, etEditConfirmPassword;
    MaterialButton btnSaveProfile, btnChangePhoto;
    ProgressBar progressProfile;

    SharedPreferences prefs;
    String studentEmail, studentName, studentId;
    Uri selectedPhotoUri = null;

    ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        prefs = getSharedPreferences("StudentApp", MODE_PRIVATE);
        studentEmail = prefs.getString("loggedEmail", "");
        studentName = prefs.getString("name", "Student");
        studentId = prefs.getString("student_id", "N/A");

        if (studentEmail.isEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedPhotoUri = result.getData().getData();
                        imgProfilePhoto.setImageURI(selectedPhotoUri);
                    }
                }
        );

        bindViews();
        setupGreeting();
        setupLogout();

        tabCourses.setOnClickListener(v -> showTab(0));
        tabEnrolled.setOnClickListener(v -> showTab(1));
        tabProfile.setOnClickListener(v -> showTab(2));

        setupProfileButtons();
        showTab(0);
    }

    void bindViews() {
        tvStudentName = findViewById(R.id.tvStudentName);
        tvGreeting = findViewById(R.id.tvGreeting);
        btnLogout = findViewById(R.id.btnLogout);
        recyclerCourses = findViewById(R.id.recyclerCourses);
        recyclerEnrolled = findViewById(R.id.recyclerEnrolled);
        tabCourses = findViewById(R.id.tabCourses);
        tabEnrolled = findViewById(R.id.tabEnrolled);
        tabProfile = findViewById(R.id.tabProfile);
        sectionCourses = findViewById(R.id.sectionCourses);
        sectionEnrolled = findViewById(R.id.sectionEnrolled);
        sectionProfile = findViewById(R.id.sectionProfile);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileStudentId = findViewById(R.id.tvProfileStudentId);
        tvEnrolledCount = findViewById(R.id.tvEnrolledCount);
        tvEnrolledBadge = findViewById(R.id.tvEnrolledBadge);

        imgProfilePhoto = findViewById(R.id.imgProfilePhoto);
        etEditName = findViewById(R.id.etEditName);
        etEditStudentId = findViewById(R.id.etEditStudentId);
        etEditPassword = findViewById(R.id.etEditPassword);
        etEditConfirmPassword = findViewById(R.id.etEditConfirmPassword);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        progressProfile = findViewById(R.id.progressProfile);
    }

    void setupGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        tvGreeting.setText(hour < 12 ? "Good Morning ☀️" : hour < 17 ? "Good Afternoon 🌤️" : "Good Evening 🌙");
        tvStudentName.setText(studentName);
    }

    void setupLogout() {
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this, R.style.DarkDialog)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (d, w) -> {
                        prefs.edit().clear().apply();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    void setupProfileButtons() {
        btnChangePhoto.setOnClickListener(v -> showPhotoSourceDialog());
        btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void showPhotoSourceDialog() {
        String[] options = {"📷 Camera", "🖼️ Gallery"};
        new AlertDialog.Builder(this, R.style.DarkDialog)
                .setTitle("Choose Photo Source")
                .setItems(options, (dialog, which) -> {
                    Intent intent;
                    if (which == 0) {
                        intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    } else {
                        intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        intent.setType("image/*");
                    }
                    imagePickerLauncher.launch(intent);
                })
                .show();
    }

    void showTab(int index) {
        sectionCourses.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        sectionEnrolled.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        sectionProfile.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        int orange = getResources().getColor(R.color.orange_primary);
        int grey = getResources().getColor(R.color.grey_text);

        setTabColor(tabCourses, index == 0 ? orange : grey);
        setTabColor(tabEnrolled, index == 1 ? orange : grey);
        setTabColor(tabProfile, index == 2 ? orange : grey);

        if (index == 0) loadAllCourses();
        else if (index == 1) loadEnrolledCourses();
        else loadProfile();
    }

    void setTabColor(LinearLayout tab, int color) {
        for (int i = 0; i < tab.getChildCount(); i++) {
            View child = tab.getChildAt(i);
            if (child instanceof TextView) ((TextView) child).setTextColor(color);
        }
    }

    // ─── ALL COURSES ───────────────────────────────────────────
    void loadAllCourses() {
        ApiClient.getApi().getCourses().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("courses");
                    ArrayList<String[]> list = new ArrayList<>();

                    if (rawList != null) {
                        for (Map<String, Object> c : rawList) {
                            list.add(new String[]{
                                    str(c, "course_id"), str(c, "course_name"),
                                    str(c, "course_code"), str(c, "credits"),
                                    str(c, "instructor"), str(c, "schedule"),
                                    str(c, "price"), str(c, "description"),
                                    str(c, "career_paths")
                            });
                        }
                    }

                    StudentCourseAdapter adapter = new StudentCourseAdapter(
                            StudentDashboardActivity.this, list, course -> {
                        Intent intent = new Intent(StudentDashboardActivity.this, CourseDetailActivity.class);
                        intent.putExtra("course", course);
                        intent.putExtra("studentEmail", studentEmail);
                        startActivity(intent);
                    });

                    recyclerCourses.setLayoutManager(new LinearLayoutManager(StudentDashboardActivity.this));
                    recyclerCourses.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(StudentDashboardActivity.this, "❌ Cannot connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }

    // ─── ENROLLED COURSES ──────────────────────────────────────
    void loadEnrolledCourses() {
        ApiClient.getApi().getEnrolledCourses(studentEmail).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("courses");
                    ArrayList<String[]> list = new ArrayList<>();

                    if (rawList != null) {
                        for (Map<String, Object> c : rawList) {
                            list.add(new String[]{
                                    str(c, "course_id"), str(c, "course_name"),
                                    str(c, "course_code"), str(c, "credits"),
                                    str(c, "instructor"), str(c, "schedule"),
                                    str(c, "price"), str(c, "description"),
                                    str(c, "career_paths")
                            });
                        }
                    }

                    int count = list.size();
                    tvEnrolledCount.setText("You are enrolled in " + count + " course" + (count != 1 ? "s" : ""));
                    tvEnrolledBadge.setText(String.valueOf(count));
                    tvEnrolledBadge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);

                    // ✅ FIXED
                    EnrolledCourseAdapter adapter = new EnrolledCourseAdapter(
                            StudentDashboardActivity.this,
                            list,
                            studentEmail,
                            StudentDashboardActivity.this::loadEnrolledCourses
                    );

                    recyclerEnrolled.setLayoutManager(new LinearLayoutManager(StudentDashboardActivity.this));
                    recyclerEnrolled.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(StudentDashboardActivity.this, "❌ Cannot connect to server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ─── PROFILE ───────────────────────────────────────────────
    void loadProfile() {
        tvProfileName.setText(studentName);
        tvProfileEmail.setText(studentEmail);
        tvProfileStudentId.setText("Student ID: " + studentId);
        etEditName.setText(studentName);
        etEditStudentId.setText(studentId.equals("N/A") ? "" : studentId);

        // Load latest profile from server (including photo)
        ApiClient.getApi().getProfile(studentEmail).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> data = response.body();
                    String photoBase64 = str(data, "photo");
                    String nameFromServer = str(data, "name");
                    String sidFromServer = str(data, "student_id");

                    if (!photoBase64.isEmpty()) {
                        try {
                            byte[] bytes = Base64.decode(photoBase64, Base64.DEFAULT);
                            Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                            imgProfilePhoto.setImageBitmap(bmp);
                        } catch (Exception ignored) {}
                    }

                    if (!nameFromServer.isEmpty()) {
                        tvProfileName.setText(nameFromServer);
                        etEditName.setText(nameFromServer);
                    }
                    if (!sidFromServer.isEmpty()) {
                        tvProfileStudentId.setText("Student ID: " + sidFromServer);
                        etEditStudentId.setText(sidFromServer);
                    }
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });
    }

    void saveProfile() {
        String newName = etEditName.getText().toString().trim();
        String newStudentId = etEditStudentId.getText().toString().trim();
        String newPassword = etEditPassword.getText().toString().trim();
        String confirmPwd = etEditConfirmPassword.getText().toString().trim();

        if (newName.isEmpty()) {
            etEditName.setError("Name is required");
            return;
        }

        if (!newPassword.isEmpty()) {
            if (newPassword.length() < 6) {
                etEditPassword.setError("Minimum 6 characters");
                return;
            }
            if (!newPassword.equals(confirmPwd)) {
                etEditConfirmPassword.setError("Passwords do not match");
                return;
            }
        }

        progressProfile.setVisibility(View.VISIBLE);
        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Saving...");

        if (selectedPhotoUri != null) {
            uploadPhotoThenSaveProfile(newName, newStudentId, newPassword);
        } else {
            saveProfileData(newName, newStudentId, newPassword);
        }
    }

    void uploadPhotoThenSaveProfile(String name, String sid, String password) {
        try {
            InputStream is = getContentResolver().openInputStream(selectedPhotoUri);
            byte[] bytes = toBytes(is);

            RequestBody emailBody = RequestBody.create(MediaType.parse("text/plain"), studentEmail);
            RequestBody photoBody = RequestBody.create(MediaType.parse("image/jpeg"), bytes);
            MultipartBody.Part photoPart = MultipartBody.Part.createFormData("photo", "profile.jpg", photoBody);

            ApiClient.getApi().uploadPhoto(emailBody, photoPart).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    saveProfileData(name, sid, password);
                }
                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    saveProfileData(name, sid, password);
                }
            });
        } catch (Exception e) {
            saveProfileData(name, sid, password);
        }
    }

    void saveProfileData(String name, String sid, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("email", studentEmail);
        body.put("name", name);
        body.put("student_id", sid);
        if (!password.isEmpty()) body.put("password", password);

        ApiClient.getApi().updateProfile(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                progressProfile.setVisibility(View.GONE);
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Save Changes");

                if (response.isSuccessful() && Boolean.TRUE.equals(response.body() != null ? response.body().get("success") : false)) {
                    prefs.edit()
                            .putString("name", name)
                            .putString("student_id", sid)
                            .apply();

                    studentName = name;
                    studentId = sid;

                    Toast.makeText(StudentDashboardActivity.this, "✅ Profile updated!", Toast.LENGTH_SHORT).show();

                    // Refresh to load new photo
                    loadProfile();
                } else {
                    Toast.makeText(StudentDashboardActivity.this, "❌ Failed to update profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progressProfile.setVisibility(View.GONE);
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Save Changes");
                Toast.makeText(StudentDashboardActivity.this, "❌ Server error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    byte[] toBytes(InputStream is) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        while ((n = is.read(chunk)) != -1) buffer.write(chunk, 0, n);
        return buffer.toByteArray();
    }

    String str(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : "";
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllCourses();
    }
}