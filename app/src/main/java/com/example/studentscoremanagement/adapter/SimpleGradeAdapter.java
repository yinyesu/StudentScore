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

/**
 * 详情页里的成绩简表：可用于「学生的成绩」或「课程的成绩名单」。
 */
public class SimpleGradeAdapter extends RecyclerView.Adapter<SimpleGradeAdapter.Holder> {

    public interface Listener {
        void onGradeClick(GradeRecord grade);
    }

    private final List<GradeRecord> items = new ArrayList<>();
    private final boolean showStudent;
    private final Listener listener;
    private int passLine = 60;

    public SimpleGradeAdapter(boolean showStudent, Listener listener) {
        this.showStudent = showStudent;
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grade_simple, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        GradeRecord g = items.get(position);
        Context context = holder.itemView.getContext();
        boolean pass = g.isPass(passLine);
        int color = ContextCompat.getColor(context, pass ? R.color.success : R.color.danger);

        if (showStudent) {
            holder.tvTitle.setText(g.studentName);
            holder.tvSubtitle.setText(g.studentNo + " · " + g.semester);
        } else {
            holder.tvTitle.setText(g.courseName);
            holder.tvSubtitle.setText(g.semester + " · " + Validators.formatScore(g.credit) + " 学分 · " + g.teacher);
        }
        holder.tvScore.setText(Validators.formatScore(g.score));
        holder.tvScore.setTextColor(color);
        holder.tvStatus.setText(pass ? "及格" : "不及格");
        holder.tvStatus.setTextColor(color);
        holder.vIndicator.setBackground(UiUtils.roundedRect(context, color, 2));
        holder.itemView.setOnClickListener(v -> listener.onGradeClick(g));
    }

    static class Holder extends RecyclerView.ViewHolder {
        View vIndicator;
        TextView tvTitle;
        TextView tvSubtitle;
        TextView tvScore;
        TextView tvStatus;

        Holder(@NonNull View itemView) {
            super(itemView);
            vIndicator = itemView.findViewById(R.id.vIndicator);
            tvTitle = itemView.findViewById(R.id.tvSimpleTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSimpleSubtitle);
            tvScore = itemView.findViewById(R.id.tvSimpleScore);
            tvStatus = itemView.findViewById(R.id.tvSimpleStatus);
        }
    }
}
