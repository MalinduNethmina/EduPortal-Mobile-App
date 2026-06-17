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

public class ApprovedStudentAdapter extends RecyclerView.Adapter<ApprovedStudentAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<String[]> studentList;
    private final Runnable onRefresh;
    private final Runnable onStatsRefresh;

    public ApprovedStudentAdapter(Context context, ArrayList<String[]> studentList,
                                  Runnable onRefresh, Runnable onStatsRefresh) {
        this.context = context;
        this.studentList = studentList;
        this.onRefresh = onRefresh;
        this.onStatsRefresh = onStatsRefresh;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_approved_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] s = studentList.get(position);

        holder.tvName.setText(s[1]);
        holder.tvEmail.setText(s[2]);
        holder.tvStudentId.setText("ID: " + (s[3].isEmpty() ? "N/A" : s[3]));
        holder.tvStatus.setText("✅ Approved");
        holder.tvStatus.setTextColor(context.getResources().getColor(R.color.green_success));

        // Approved students don't need an "Approve" button
        holder.btnApprove.setVisibility(View.GONE);
        holder.btnReject.setText("🚫 Revoke");

        // Entry Animation
        holder.itemView.setAlpha(0f);
        holder.itemView.animate().alpha(1f).setStartDelay(position * 60L).setDuration(300).start();

        holder.btnReject.setOnClickListener(v ->
                new AlertDialog.Builder(context, R.style.DarkDialog)
                        .setTitle("Revoke Access")
                        .setMessage("Revoke access for " + s[1] + "?")
                        .setPositiveButton("Revoke", (d, w) -> updateStatus(s[0], "rejected"))
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    private void updateStatus(String id, String status) {
        Map<String, String> body = new HashMap<>();
        body.put("id", id);
        body.put("status", status);

        ApiClient.getApi().updateStudentStatus(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, @NonNull Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null && Boolean.TRUE.equals(response.body().get("success"))) {
                    Toast.makeText(context, "✅ Access revoked", Toast.LENGTH_SHORT).show();
                    onRefresh.run();
                    if (onStatsRefresh != null) onStatsRefresh.run();
                } else {
                    Toast.makeText(context, "❌ Failed to update", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                Toast.makeText(context, "❌ Server error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    // ==================== VIEW HOLDER ====================
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvEmail, tvStudentId, tvStatus;
        // Fix: Changed from Button to MaterialButton to match the import
        MaterialButton btnApprove, btnReject;

        ViewHolder(View v) {
            super(v);

            tvName = v.findViewById(R.id.tvStudentName);
            tvEmail = v.findViewById(R.id.tvStudentEmail);
            tvStudentId = v.findViewById(R.id.tvStudentId);
            tvStatus = v.findViewById(R.id.tvStatus);

            btnApprove = v.findViewById(R.id.btnApprove);
            btnReject = v.findViewById(R.id.btnReject);
        }
    }
}