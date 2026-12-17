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
import com.example.studentscoremanagement.model.Course;
import com.example.studentscoremanagement.util.UiUtils;
import com.example.studentscoremanagement.util.Validators;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.Holder> {

    public interface Listener {
        void onCourseClick(Course course);
    }

    private final List<Course> items = new ArrayList<>();
    private final Listener listener;

    public CourseAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Course> data) {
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Course c = items.get(position);
        Context context = holder.itemView.getContext();
        holder.tvAvatar.setText(initialOf(c.name));
        holder.tvName.setText(c.name);
        holder.tvMeta.setText(c.teacher + " · " + Validators.formatScore(c.credit) + " 学分 · " + c.gradeCount + " 条成绩");
        boolean hasGrades = c.gradeCount > 0;
        int primary = UiUtils.themeColor(context, com.google.android.material.R.attr.colorPrimary);
        holder.tvAvg.setText(hasGrades ? Validators.formatAverage(c.avgScore) : "—");
        holder.tvAvg.setTextColor(hasGrades ? primary : ContextCompat.getColor(context, R.color.text_hint));
        holder.tvAvgLabel.setText(hasGrades ? "课程均分" : "暂无成绩");
        holder.itemView.setOnClickListener(v -> listener.onCourseClick(c));
    }

    private String initialOf(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "课";
        }
        return name.trim().substring(0, 1);
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvAvatar;
        TextView tvName;
        TextView tvMeta;
        TextView tvAvg;
        TextView tvAvgLabel;

        Holder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvCourseAvatar);
            tvName = itemView.findViewById(R.id.tvCourseName);
            tvMeta = itemView.findViewById(R.id.tvCourseMeta);
            tvAvg = itemView.findViewById(R.id.tvCourseAvg);
            tvAvgLabel = itemView.findViewById(R.id.tvCourseAvgLabel);
        }
    }
}
