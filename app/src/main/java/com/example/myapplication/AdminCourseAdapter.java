package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminCourseAdapter extends RecyclerView.Adapter<AdminCourseAdapter.ViewHolder> {

    Context context;
    ArrayList<String[]> courseList;
    Runnable onRefresh;
    OnEditClick onEdit;

    interface OnEditClick { void onEdit(String[] course); }

    public AdminCourseAdapter(Context context, ArrayList<String[]> courseList,
                              Runnable onRefresh, OnEditClick onEdit) {
        this.context    = context;
        this.courseList = courseList;
        this.onRefresh  = onRefresh;
        this.onEdit     = onEdit;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_course_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] course = courseList.get(position);
        holder.tvCourseName.setText(course[1]);
        holder.tvCourseCode.setText(course[2]);
        holder.tvInstructor.setText("👨‍🏫 " + course[4]);

        holder.itemView.setAlpha(0f);
        holder.itemView.animate().alpha(1f).translationYBy(-30f)
                .setStartDelay(position * 80L).setDuration(400).start();

        holder.btnEdit.setOnClickListener(v -> onEdit.onEdit(course));

        holder.btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(context, R.style.DarkDialog)
                        .setTitle("Delete Course")
                        .setMessage("Delete \"" + course[1] + "\"?")
                        .setPositiveButton("Delete", (d, w) -> deleteCourse(course[0]))
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    void deleteCourse(String courseId) {
        Map<String, String> body = new HashMap<>();
        body.put("course_id", courseId);

        ApiClient.getApi().deleteCourse(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && Boolean.TRUE.equals(response.body().get("success"))) {
                    Toast.makeText(context, "🗑️ Deleted", Toast.LENGTH_SHORT).show();
                    onRefresh.run();
                } else {
                    Toast.makeText(context, "❌ Delete failed", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(context, "❌ Server error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override public int getItemCount() { return courseList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseName, tvCourseCode, tvInstructor;
        MaterialButton btnEdit, btnDelete;
        ViewHolder(View v) {
            super(v);
            tvCourseName = v.findViewById(R.id.tvCourseName);
            tvCourseCode = v.findViewById(R.id.tvCourseCode);
            tvInstructor = v.findViewById(R.id.tvInstructor);
            btnEdit      = v.findViewById(R.id.btnEdit);
            btnDelete    = v.findViewById(R.id.btnDelete);
        }
    }
}