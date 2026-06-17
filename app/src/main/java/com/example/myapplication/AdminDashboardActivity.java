package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardActivity extends AppCompatActivity {

    TextView tvAdminName, tvStatCourses, tvStatStudents, tvStatEnrollments, tvStatLecturers;
    MaterialButton btnLogout;
    LinearLayout tabCourses, tabStudents, tabLecturers, tabStats;
    View sectionCourses, sectionStudents, sectionLecturers, sectionStats;
    RecyclerView recyclerCourses, recyclerStudents, recyclerLecturers;
    MaterialButton btnAddCourse, btnAddLecturer;
    TextView tvPendingBadge;

    // Sub-tabs inside Students section
    LinearLayout subTabPending, subTabApproved;
    View subLineP, subLineA;
    int currentStudentSubTab = 0; // 0 = pending, 1 = approved

    SharedPreferences prefs;
    String adminEmail, adminName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        prefs      = getSharedPreferences("StudentApp", MODE_PRIVATE);
        adminEmail = prefs.getString("loggedEmail", "");
        adminName  = prefs.getString("name", "Admin");

        bindViews();
        tvAdminName.setText(adminName);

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

        setupTabs();
        showTab(0);
        loadStats();
    }

    void bindViews() {
        tvAdminName       = findViewById(R.id.tvAdminName);
        tvStatCourses     = findViewById(R.id.tvStatCourses);
        tvStatStudents    = findViewById(R.id.tvStatStudents);
        tvStatEnrollments = findViewById(R.id.tvStatEnrollments);
        tvStatLecturers   = findViewById(R.id.tvStatLecturers);
        btnLogout         = findViewById(R.id.btnLogout);
        tabCourses        = findViewById(R.id.tabCourses);
        tabStudents       = findViewById(R.id.tabStudents);
        tabLecturers      = findViewById(R.id.tabLecturers);
        tabStats          = findViewById(R.id.tabStats);
        sectionCourses    = findViewById(R.id.sectionCourses);
        sectionStudents   = findViewById(R.id.sectionStudents);
        sectionLecturers  = findViewById(R.id.sectionLecturers);
        sectionStats      = findViewById(R.id.sectionStats);
        recyclerCourses   = findViewById(R.id.recyclerCourses);
        recyclerStudents  = findViewById(R.id.recyclerStudents);
        recyclerLecturers = findViewById(R.id.recyclerLecturers);
        btnAddCourse      = findViewById(R.id.btnAddCourse);
        btnAddLecturer    = findViewById(R.id.btnAddLecturer);
        tvPendingBadge    = findViewById(R.id.tvPendingBadge);
        subTabPending     = findViewById(R.id.subTabPending);
        subTabApproved    = findViewById(R.id.subTabApproved);
        subLineP          = findViewById(R.id.subLineP);
        subLineA          = findViewById(R.id.subLineA);
    }

    void setupTabs() {
        btnAddCourse.setOnClickListener(v -> showCourseDialog(null, null));
        btnAddLecturer.setOnClickListener(v -> showLecturerDialog(null, null));
        tabCourses.setOnClickListener(v -> showTab(0));
        tabStudents.setOnClickListener(v -> showTab(1));
        tabLecturers.setOnClickListener(v -> showTab(2));
        tabStats.setOnClickListener(v -> showTab(3));

        subTabPending.setOnClickListener(v -> showStudentSubTab(0));
        subTabApproved.setOnClickListener(v -> showStudentSubTab(1));
    }

    void showStudentSubTab(int index) {
        currentStudentSubTab = index;
        int orange = getResources().getColor(R.color.orange_primary);
        int grey   = getResources().getColor(R.color.grey_text);

        setTabColor(subTabPending,  index == 0 ? orange : grey);
        setTabColor(subTabApproved, index == 1 ? orange : grey);
        subLineP.setBackgroundColor(index == 0 ? orange : 0x00000000);
        subLineA.setBackgroundColor(index == 1 ? orange : 0x00000000);

        if (index == 0) loadPendingStudents();
        else            loadApprovedStudents();
    }

    void showTab(int index) {
        sectionCourses.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        sectionStudents.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        sectionLecturers.setVisibility(index == 2 ? View.VISIBLE : View.GONE);
        sectionStats.setVisibility(index == 3 ? View.VISIBLE : View.GONE);

        int orange = getResources().getColor(R.color.orange_primary);
        int grey   = getResources().getColor(R.color.grey_text);
        setTabColor(tabCourses,   index == 0 ? orange : grey);
        setTabColor(tabStudents,  index == 1 ? orange : grey);
        setTabColor(tabLecturers, index == 2 ? orange : grey);
        setTabColor(tabStats,     index == 3 ? orange : grey);

        if      (index == 0) loadCourses();
        else if (index == 1) showStudentSubTab(currentStudentSubTab);
        else if (index == 2) loadLecturers();
        else                 loadStats();
    }

    void setTabColor(LinearLayout tab, int color) {
        for (int i = 0; i < tab.getChildCount(); i++) {
            View child = tab.getChildAt(i);
            if (child instanceof TextView) ((TextView) child).setTextColor(color);
        }
    }

    // ─── COURSES ───────────────────────────────────────────────────

    void loadCourses() {
        ApiClient.getApi().getCourses().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("courses");
                    ArrayList<String[]> list = new ArrayList<>();
                    if (rawList != null) {
                        for (Map<String, Object> c : rawList) {
                            list.add(new String[]{
                                    str(c, "course_id"), str(c, "course_name"), str(c, "course_code"),
                                    str(c, "credits"),   str(c, "instructor"), str(c, "schedule"),
                                    str(c, "price"),     str(c, "description"), str(c, "career_paths")
                            });
                        }
                    }
                    AdminCourseAdapter adapter = new AdminCourseAdapter(
                            AdminDashboardActivity.this, list,
                            AdminDashboardActivity.this::loadCourses,
                            course -> showCourseDialog(course, str(course, 0))
                    );
                    recyclerCourses.setLayoutManager(new LinearLayoutManager(AdminDashboardActivity.this));
                    recyclerCourses.setAdapter(adapter);
                    loadPendingBadge();
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AdminDashboardActivity.this, "❌ Cannot load courses", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void showCourseDialog(String[] course, String courseId) {
        View dv = LayoutInflater.from(this).inflate(R.layout.dialog_add_course, null);

        TextInputEditText etName       = dv.findViewById(R.id.etCourseName);
        TextInputEditText etCode       = dv.findViewById(R.id.etCourseCode);
        TextInputEditText etCredits    = dv.findViewById(R.id.etCredits);
        TextInputEditText etInstructor = dv.findViewById(R.id.etInstructor);
        TextInputEditText etSchedule   = dv.findViewById(R.id.etSchedule);
        TextInputEditText etPrice      = dv.findViewById(R.id.etPrice);
        TextInputEditText etDesc       = dv.findViewById(R.id.etDescription);
        TextInputEditText etCareer     = dv.findViewById(R.id.etCareerPaths);
        MaterialButton btnSave         = dv.findViewById(R.id.btnSave);
        MaterialButton btnCancel       = dv.findViewById(R.id.btnCancel);

        if (course != null) {
            etName.setText(course[1]);     etCode.setText(course[2]);
            etCredits.setText(course[3]);  etInstructor.setText(course[4]);
            etSchedule.setText(course[5]); etPrice.setText(course[6]);
            etDesc.setText(course[7]);     etCareer.setText(course[8]);
        }

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.DarkDialog)
                .setTitle(course == null ? "➕ Add New Course" : "✏️ Edit Course")
                .setView(dv).create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String code = etCode.getText().toString().trim();
            if (name.isEmpty() || code.isEmpty()) {
                Toast.makeText(this, "⚠️ Name & Code are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, String> body = new HashMap<>();
            body.put("course_name", name);
            body.put("course_code", code);
            body.put("credits",     etCredits.getText().toString());
            body.put("instructor",  etInstructor.getText().toString());
            body.put("schedule",    etSchedule.getText().toString());
            body.put("price",       etPrice.getText().toString());
            body.put("description", etDesc.getText().toString());
            body.put("career_paths", etCareer.getText().toString());

            Call<Map<String, Object>> apiCall;
            if (courseId == null) {
                apiCall = ApiClient.getApi().addCourse(body);
            } else {
                body.put("course_id", courseId);
                apiCall = ApiClient.getApi().updateCourse(body);
            }

            btnSave.setEnabled(false);
            btnSave.setText("Saving...");

            apiCall.enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save");
                    if (response.isSuccessful() && Boolean.TRUE.equals(response.body().get("success"))) {
                        Toast.makeText(AdminDashboardActivity.this, "✅ Course saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadCourses();
                        loadStats();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "❌ Failed to save course", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save");
                    Toast.makeText(AdminDashboardActivity.this, "❌ Server error", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // ─── STUDENTS ──────────────────────────────────────────────────

    void loadPendingStudents() {
        ApiClient.getApi().getStudents("pending").enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("students");
                    ArrayList<String[]> pending = new ArrayList<>();
                    if (rawList != null) {
                        for (Map<String, Object> s : rawList) {
                            pending.add(new String[]{
                                    str(s, "id"), str(s, "name"), str(s, "email"), str(s, "student_id")
                            });
                        }
                    }
                    PendingStudentAdapter adapter = new PendingStudentAdapter(
                            AdminDashboardActivity.this, pending,
                            AdminDashboardActivity.this::loadPendingStudents,
                            AdminDashboardActivity.this::loadPendingBadge
                    );
                    recyclerStudents.setLayoutManager(new LinearLayoutManager(AdminDashboardActivity.this));
                    recyclerStudents.setAdapter(adapter);
                    loadPendingBadge();
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AdminDashboardActivity.this, "❌ Cannot load students", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void loadApprovedStudents() {
        ApiClient.getApi().getStudents("approved").enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("students");
                    ArrayList<String[]> list = new ArrayList<>();
                    if (rawList != null) {
                        for (Map<String, Object> s : rawList) {
                            list.add(new String[]{
                                    str(s, "id"), str(s, "name"), str(s, "email"), str(s, "student_id")
                            });
                        }
                    }
                    ApprovedStudentAdapter adapter = new ApprovedStudentAdapter(
                            AdminDashboardActivity.this, list,
                            AdminDashboardActivity.this::loadApprovedStudents,
                            AdminDashboardActivity.this::loadStats
                    );
                    recyclerStudents.setLayoutManager(new LinearLayoutManager(AdminDashboardActivity.this));
                    recyclerStudents.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AdminDashboardActivity.this, "❌ Cannot load students", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void loadPendingBadge() {
        ApiClient.getApi().getStudents("pending").enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<?> students = (List<?>) response.body().get("students");
                    int count = students != null ? students.size() : 0;
                    tvPendingBadge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
                    tvPendingBadge.setText(String.valueOf(count));
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });
    }

    // ─── LECTURERS ─────────────────────────────────────────────────

    void loadLecturers() {
        ApiClient.getApi().getLecturers().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("lecturers");
                    ArrayList<String[]> list = new ArrayList<>();
                    if (rawList != null) {
                        for (Map<String, Object> l : rawList) {
                            list.add(new String[]{
                                    str(l, "lec_id"), str(l, "lec_name"),
                                    str(l, "lec_email"), str(l, "lec_department"), str(l, "lec_phone")
                            });
                        }
                    }
                    LecturerAdapter adapter = new LecturerAdapter(
                            AdminDashboardActivity.this, list,
                            AdminDashboardActivity.this::loadLecturers,
                            lec -> showLecturerDialog(lec, lec[0])
                    );
                    recyclerLecturers.setLayoutManager(new LinearLayoutManager(AdminDashboardActivity.this));
                    recyclerLecturers.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AdminDashboardActivity.this, "❌ Cannot load lecturers", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void showLecturerDialog(String[] lec, String lecId) {
        View dv = LayoutInflater.from(this).inflate(R.layout.dialog_add_lecturer, null);

        TextInputEditText etName  = dv.findViewById(R.id.etLecName);
        TextInputEditText etEmail = dv.findViewById(R.id.etLecEmail);
        TextInputEditText etDept  = dv.findViewById(R.id.etLecDept);
        TextInputEditText etPhone = dv.findViewById(R.id.etLecPhone);
        MaterialButton btnSave    = dv.findViewById(R.id.btnSave);
        MaterialButton btnCancel  = dv.findViewById(R.id.btnCancel);

        if (lec != null) {
            etName.setText(lec[1]);  etEmail.setText(lec[2]);
            etDept.setText(lec[3]);  etPhone.setText(lec[4]);
        }

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.DarkDialog)
                .setTitle(lec == null ? "➕ Add Lecturer" : "✏️ Edit Lecturer")
                .setView(dv).create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "⚠️ Name is required!", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, String> body = new HashMap<>();
            body.put("lec_name",       name);
            body.put("lec_email",      etEmail.getText().toString());
            body.put("lec_department", etDept.getText().toString());
            body.put("lec_phone",      etPhone.getText().toString());

            Call<Map<String, Object>> apiCall;
            if (lecId == null) {
                apiCall = ApiClient.getApi().addLecturer(body);
            } else {
                body.put("lec_id", lecId);
                apiCall = ApiClient.getApi().updateLecturer(body);
            }

            btnSave.setEnabled(false);
            btnSave.setText("Saving...");

            apiCall.enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save");
                    if (response.isSuccessful() && Boolean.TRUE.equals(response.body().get("success"))) {
                        Toast.makeText(AdminDashboardActivity.this, "✅ Lecturer saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadLecturers();
                        loadStats();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "❌ Failed to save lecturer", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save");
                    Toast.makeText(AdminDashboardActivity.this, "❌ Server error", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // ─── STATS ─────────────────────────────────────────────────────

    void loadStats() {
        ApiClient.getApi().getCourses().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<?> courses = (List<?>) response.body().get("courses");
                    tvStatCourses.setText(String.valueOf(courses != null ? courses.size() : 0));
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });

        ApiClient.getApi().getStudents("approved").enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<?> students = (List<?>) response.body().get("students");
                    tvStatStudents.setText(String.valueOf(students != null ? students.size() : 0));
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });

        ApiClient.getApi().getLecturers().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<?> lecs = (List<?>) response.body().get("lecturers");
                    tvStatLecturers.setText(String.valueOf(lecs != null ? lecs.size() : 0));
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });

        tvStatEnrollments.setText("—");
    }

    // ─── HELPERS ───────────────────────────────────────────────────

    String str(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : "";
    }

    String str(String[] arr, int index) {
        return (arr != null && index < arr.length) ? arr[index] : "";
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPendingBadge();
    }
}