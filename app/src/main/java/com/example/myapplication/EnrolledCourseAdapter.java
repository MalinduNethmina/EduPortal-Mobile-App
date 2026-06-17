package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EnrolledCourseAdapter extends RecyclerView.Adapter<EnrolledCourseAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<String[]> courseList;
    private final String studentEmail;
    private final Runnable onRefresh;

    public EnrolledCourseAdapter(Context context, ArrayList<String[]> courseList,
                                 String studentEmail, Runnable onRefresh) {
        this.context = context;
        this.courseList = courseList;
        this.studentEmail = studentEmail;
        this.onRefresh = onRefresh;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_enrolled_course, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] course = courseList.get(position);
        holder.tvCourseName.setText(course[1]);

        // Click to open course details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CourseDetailActivity.class);
            intent.putExtra("course", course);
            intent.putExtra("studentEmail", studentEmail);
            context.startActivity(intent);
        });

        // Long press to unenroll
        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Unenroll")
                    .setMessage("Remove " + course[1] + "?")
                    .setPositiveButton("Yes", (d, w) -> unenroll(course[0], position))
                    .setNegativeButton("No", null)
                    .show();
            return true;
        });
    }

    private void unenroll(String courseId, int position) {
        Map<String, String> body = new HashMap<>();
        body.put("email", studentEmail);
        body.put("course_id", courseId);

        ApiClient.getApi().unenrollCourse(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && Boolean.TRUE.equals(response.body() != null ? response.body().get("success") : false)) {
                    Toast.makeText(context, "✅ Unenrolled successfully!", Toast.LENGTH_SHORT).show();
                    if (onRefresh != null) onRefresh.run();
                } else {
                    Toast.makeText(context, "❌ Failed to unenroll", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(context, "❌ Server error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseName;

        ViewHolder(View v) {
            super(v);
            tvCourseName = v.findViewById(R.id.tvCourseName);
        }
    }
}