package com.example.myapplication;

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

public class LecturerAdapter extends RecyclerView.Adapter<LecturerAdapter.VH> {

    Context ctx;
    ArrayList<String[]> list;
    Runnable onRefresh;
    OnEditClick onEdit;

    public interface OnEditClick { void onEdit(String[] lec); }

    public LecturerAdapter(Context ctx, ArrayList<String[]> list,
                           Runnable onRefresh, OnEditClick onEdit) {
        this.ctx       = ctx;
        this.list      = list;
        this.onRefresh = onRefresh;
        this.onEdit    = onEdit;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_lecturer, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        String[] l = list.get(pos);
        h.tvName.setText(l[1]);
        h.tvEmail.setText(l[2]);
        h.tvDept.setText(l[3]);

        h.btnEdit.setOnClickListener(v -> onEdit.onEdit(l));

        h.btnDelete.setOnClickListener(v -> {
            Map<String, String> body = new HashMap<>();
            body.put("lec_id", l[0]);
            ApiClient.getApi().deleteLecturer(body).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    if (response.isSuccessful() && Boolean.TRUE.equals(response.body().get("success"))) {
                        Toast.makeText(ctx, "✅ Lecturer deleted", Toast.LENGTH_SHORT).show();
                        onRefresh.run();
                    } else {
                        Toast.makeText(ctx, "❌ Failed to delete", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Toast.makeText(ctx, "❌ Server error", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvDept;
        MaterialButton btnEdit, btnDelete;
        VH(View v) {
            super(v);
            tvName   = v.findViewById(R.id.tvLecName);
            tvEmail  = v.findViewById(R.id.tvLecEmail);
            tvDept   = v.findViewById(R.id.tvLecDept);
            btnEdit  = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}