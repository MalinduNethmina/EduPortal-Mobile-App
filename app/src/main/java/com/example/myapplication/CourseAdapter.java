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
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder> {

    Context context;
    ArrayList<String[]> courseList;
    DatabaseHelper db;
    String studentEmail;

    public CourseAdapter(Context context, ArrayList<String[]> courseList,
                         DatabaseHelper db, String studentEmail) {
        this.context = context;
        this.courseList = courseList;
        this.db = db;
        this.studentEmail = studentEmail;
    }

    @NonNull
    @Override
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

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Course")
                    .setMessage("Delete \"" + course[1] + "\"?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.deleteCourse(Integer.parseInt(course[0]));
                        courseList.remove(position);
                        notifyDataSetChanged();
                        Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        holder.btnEdit.setOnClickListener(v -> showEditDialog(course, position));
    }

    private void showEditDialog(String[] course, int position) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_course, null);
        TextInputEditText etName = dialogView.findViewById(R.id.etCourseName);
        TextInputEditText etCode = dialogView.findViewById(R.id.etCourseCode);
        TextInputEditText etCredits = dialogView.findViewById(R.id.etCredits);
        TextInputEditText etInstructor = dialogView.findViewById(R.id.etInstructor);
        TextInputEditText etSchedule = dialogView.findViewById(R.id.etSchedule);
        TextInputEditText etPrice = dialogView.findViewById(R.id.etPrice);
        TextInputEditText etDesc = dialogView.findViewById(R.id.etDescription);
        TextInputEditText etCareer = dialogView.findViewById(R.id.etCareerPaths);

        etName.setText(course[1]);
        etCode.setText(course[2]);
        etCredits.setText(course[3]);
        etInstructor.setText(course[4]);
        etSchedule.setText(course[5]);
        if (course.length > 6) etPrice.setText(course[6]);
        if (course.length > 7) etDesc.setText(course[7]);
        if (course.length > 8) etCareer.setText(course[8]);

        new AlertDialog.Builder(context)
                .setTitle("Edit Course")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    boolean updated = db.updateCourse(
                            Integer.parseInt(course[0]),
                            etName.getText().toString(),
                            etCode.getText().toString(),
                            etCredits.getText().toString(),
                            etInstructor.getText().toString(),
                            etSchedule.getText().toString(),
                            etPrice.getText().toString(),
                            etDesc.getText().toString(),
                            etCareer.getText().toString()
                    );
                    if (updated) {
                        notifyDataSetChanged();
                        Toast.makeText(context, "✅ Updated!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() { return courseList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseName, tvCourseCode, tvInstructor;
        MaterialButton btnEdit, btnDelete;
        ViewHolder(View v) {
            super(v);
            tvCourseName = v.findViewById(R.id.tvCourseName);
            tvCourseCode = v.findViewById(R.id.tvCourseCode);
            tvInstructor = v.findViewById(R.id.tvInstructor);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}