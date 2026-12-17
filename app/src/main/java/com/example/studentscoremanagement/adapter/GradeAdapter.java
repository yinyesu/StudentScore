package com.example.studentscoremanagement.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentscoremanagement.R;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.util.UiUtils;
import com.example.studentscoremanagement.util.Validators;

import java.util.ArrayList;
import java.util.List;

public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.Holder> {

    public interface Listener {
        void onGradeClick(GradeRecord grade);
    }

    private final List<GradeRecord> items = new ArrayList<>();
    private final Listener listener;
    private int passLine = 60;

    public GradeAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<GradeRecord> data, int passLine) {
        this.passLine = passLine;
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grade, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        GradeRecord g = items.get(position);
        Context context = holder.itemView.getContext();
        boolean pass = g.isPass(passLine);
        int color = ContextCompat.getColor(context, pass ? R.color.success : R.color.danger);

        holder.tvAvatar.setText(initialOf(g.studentName));
        holder.tvStudent.setText(g.studentName + " · " + g.studentNo);
        holder.tvCourse.setText(g.courseName);
        holder.tvMeta.setText(g.semester + " · " + g.teacher + " · " + Validators.formatScore(g.credit) + " 学分");
        holder.tvScore.setText(Validators.formatScore(g.score));
        holder.tvScore.setTextColor(color);
        holder.tvStatus.setText(pass ? "及格" : "不及格");
        holder.tvStatus.setTextColor(color);
        holder.tvStatus.setBackgroundResource(pass ? R.drawable.bg_pill_success : R.drawable.bg_pill_danger);
        int hp = UiUtils.dp(context, 9);
        int vp = UiUtils.dp(context, 2);
        holder.tvStatus.setPadding(hp, vp, hp, vp);
        holder.itemView.setOnClickListener(v -> listener.onGradeClick(g));
    }

    private String initialOf(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        return name.trim().substring(0, 1);
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvAvatar;
        TextView tvStudent;
        TextView tvCourse;
        TextView tvMeta;
        TextView tvScore;
        TextView tvStatus;

        Holder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvGradeAvatar);
            tvStudent = itemView.findViewById(R.id.tvGradeStudent);
            tvCourse = itemView.findViewById(R.id.tvGradeCourse);
            tvMeta = itemView.findViewById(R.id.tvGradeMeta);
            tvScore = itemView.findViewById(R.id.tvGradeScore);
            tvStatus = itemView.findViewById(R.id.tvGradeStatus);
        }
    }
}
