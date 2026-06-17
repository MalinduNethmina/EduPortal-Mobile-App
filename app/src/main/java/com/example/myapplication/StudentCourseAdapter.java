package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;

public class StudentCourseAdapter extends RecyclerView.Adapter<StudentCourseAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<String[]> courseList;
    private final OnCourseClick onClick;

    public interface OnCourseClick {
        void onClick(String[] course);
    }

    public StudentCourseAdapter(Context context, ArrayList<String[]> courseList, OnCourseClick onClick) {
        this.context = context;
        this.courseList = courseList;
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_course_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] course = courseList.get(position);

        holder.tvCourseName.setText(course[1]);
        holder.tvCourseCode.setText(course[2]);
        holder.tvCredits.setText(course[3] + " Credits");
        holder.tvInstructor.setText("👨‍🏫 " + course[4]);
        holder.tvSchedule.setText("🕐 " + course[5]);
        holder.tvPrice.setText("💰 $" + course[6]);

        // Click on whole item or button
        View.OnClickListener clickListener = v -> {
            if (onClick != null) onClick.onClick(course);
        };

        holder.itemView.setOnClickListener(clickListener);
        holder.btnJoin.setOnClickListener(clickListener);
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseName, tvCourseCode, tvCredits, tvInstructor, tvSchedule, tvPrice;
        MaterialButton btnJoin;

        ViewHolder(View v) {
            super(v);
            tvCourseName = v.findViewById(R.id.tvCourseName);
            tvCourseCode = v.findViewById(R.id.tvCourseCode);
            tvCredits = v.findViewById(R.id.tvCredits);
            tvInstructor = v.findViewById(R.id.tvInstructor);
            tvSchedule = v.findViewById(R.id.tvSchedule);
            tvPrice = v.findViewById(R.id.tvPrice);
            btnJoin = v.findViewById(R.id.btnJoin);
        }
    }
}