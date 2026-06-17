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

public class PendingStudentAdapter extends RecyclerView.Adapter<PendingStudentAdapter.ViewHolder> {

    Context context;
    ArrayList<String[]> studentList;
    Runnable onRefresh;
    Runnable onBadgeRefresh;

    public PendingStudentAdapter(Context context, ArrayList<String[]> studentList,
                                 Runnable onRefresh, Runnable onBadgeRefresh) {
        this.context        = context;
        this.studentList    = studentList;
        this.onRefresh      = onRefresh;
        this.onBadgeRefresh = onBadgeRefresh;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pending_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] s = studentList.get(position);
        holder.tvName.setText(s[1]);
        holder.tvEmail.setText(s[2]);
        holder.tvStudentId.setText("ID: " + (s[3].isEmpty() ? "N/A" : s[3]));
        holder.tvStatus.setText("⏳ Pending");
        holder.tvStatus.setTextColor(context.getResources().getColor(R.color.orange_primary));

        holder.itemView.setAlpha(0f);
        holder.itemView.animate().alpha(1f).setStartDelay(position * 60L).setDuration(300).start();

        holder.btnApprove.setOnClickListener(v -> updateStatus(s[0], "approved"));
        holder.btnReject.setOnClickListener(v ->
                new AlertDialog.Builder(context, R.style.DarkDialog)
                        .setTitle("Reject Student")
                        .setMessage("Reject registration for " + s[1] + "?")
                        .setPositiveButton("Reject", (d, w) -> updateStatus(s[0], "rejected"))
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    void updateStatus(String id, String status) {
        Map<String, String> body = new HashMap<>();
        body.put("id",     id);
        body.put("status", status);

        ApiClient.getApi().updateStudentStatus(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && Boolean.TRUE.equals(response.body().get("success"))) {
                    String msg = "approved".equals(status) ? "✅ Student approved!" : "❌ Student rejected";
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                    onRefresh.run();
                    if (onBadgeRefresh != null) onBadgeRefresh.run();
                } else {
                    Toast.makeText(context, "❌ Failed", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(context, "❌ Server error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override public int getItemCount() { return studentList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvStudentId, tvStatus;
        MaterialButton btnApprove, btnReject;
        ViewHolder(View v) {
            super(v);
            tvName      = v.findViewById(R.id.tvStudentName);
            tvEmail     = v.findViewById(R.id.tvStudentEmail);
            tvStudentId = v.findViewById(R.id.tvStudentId);
            tvStatus    = v.findViewById(R.id.tvStatus);
            btnApprove  = v.findViewById(R.id.btnApprove);
            btnReject   = v.findViewById(R.id.btnReject);
        }
    }
}