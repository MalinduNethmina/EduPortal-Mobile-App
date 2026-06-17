package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.ViewHolder> {

    Context context;
    ArrayList<String[]> feedbackList;

    public FeedbackAdapter(Context context, ArrayList<String[]> feedbackList) {
        this.context = context;
        this.feedbackList = feedbackList;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_feedback, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] fb = feedbackList.get(position);
        // fb[0]=reviewer_name, [1]=rating, [2]=comment, [3]=date
        holder.tvReviewerName.setText(fb[0] != null ? fb[0] : "Anonymous");
        holder.ratingBar.setRating(Float.parseFloat(fb[1]));
        holder.tvComment.setText(fb[2] != null && !fb[2].isEmpty() ? fb[2] : "No comment");
        holder.tvDate.setText(fb[3] != null ? fb[3] : "");
    }

    @Override public int getItemCount() { return feedbackList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvReviewerName, tvComment, tvDate;
        RatingBar ratingBar;
        ViewHolder(View v) {
            super(v);
            tvReviewerName = v.findViewById(R.id.tvReviewerName);
            ratingBar = v.findViewById(R.id.ratingBar);
            tvComment = v.findViewById(R.id.tvComment);
            tvDate = v.findViewById(R.id.tvDate);
        }
    }
}