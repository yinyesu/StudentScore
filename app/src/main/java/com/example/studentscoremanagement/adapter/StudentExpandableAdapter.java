package com.example.studentscoremanagement.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentscoremanagement.R;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.model.Student;
import com.example.studentscoremanagement.util.UiUtils;
import com.example.studentscoremanagement.util.Validators;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 两级 RecyclerView：一级为学生（分组），二级为该学生的各门课程成绩（子项）。
 * 展开/收起通过重建行列表实现，支持搜索后保留已展开状态。
 */
public class StudentExpandableAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onStudentClick(Student student);

        void onGradeClick(GradeRecord grade);

        void onToggle(Student student);
    }

    private static final int TYPE_GROUP = 0;
    private static final int TYPE_CHILD = 1;

    private static class Row {
        int type;
        Student student;
        GradeRecord grade;
    }

    private final List<Row> rows = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();
    private final Map<Long, List<GradeRecord>> gradesByStudent = new HashMap<>();
    private final Set<Long> expandedIds = new HashSet<>();
    private final Listener listener;
    private int passLine = 60;

    public StudentExpandableAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Student> newStudents, List<GradeRecord> allGrades, int passLine) {
        this.passLine = passLine;
        students.clear();
        students.addAll(newStudents);

        gradesByStudent.clear();
        for (GradeRecord g : allGrades) {
            List<GradeRecord> list = gradesByStudent.get(g.studentId);
            if (list == null) {
                list = new ArrayList<>();
                gradesByStudent.put(g.studentId, list);
            }
            list.add(g);
        }

        Set<Long> visibleIds = new HashSet<>();
        for (Student s : students) {
            visibleIds.add(s.id);
        }
        expandedIds.retainAll(visibleIds);

        rebuildRows();
        notifyDataSetChanged();
    }

    private void rebuildRows() {
        rows.clear();
        for (Student s : students) {
            Row group = new Row();
            group.type = TYPE_GROUP;
            group.student = s;
            rows.add(group);

            if (expandedIds.contains(s.id)) {
                List<GradeRecord> children = gradesByStudent.get(s.id);
                if (children != null) {
                    for (GradeRecord g : children) {
                        Row child = new Row();
                        child.type = TYPE_CHILD;
                        child.grade = g;
                        rows.add(child);
                    }
                }
            }
        }
    }

    public void toggle(Student student) {
        if (!expandedIds.remove(student.id)) {
            expandedIds.add(student.id);
        }
        rebuildRows();
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_GROUP) {
            View view = inflater.inflate(R.layout.item_student_group, parent, false);
            return new GroupHolder(view);
        }
        View view = inflater.inflate(R.layout.item_student_grade_child, parent, false);
        return new ChildHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = rows.get(position);
        if (holder instanceof GroupHolder) {
            bindGroup((GroupHolder) holder, row.student);
        } else if (holder instanceof ChildHolder) {
            bindChild((ChildHolder) holder, row.grade);
        }
    }

    private void bindGroup(GroupHolder holder, Student s) {
        Context context = holder.itemView.getContext();
        holder.tvAvatar.setText(initialOf(s.name));
        holder.tvName.setText(s.name);
        holder.tvMeta.setText(s.studentNo + " · " + s.major);

        boolean hasGrades = s.gradeCount > 0;
        int primary = UiUtils.themeColor(context, com.google.android.material.R.attr.colorPrimary);
        holder.tvAvg.setText(hasGrades ? Validators.formatAverage(s.avgScore) : "—");
        holder.tvAvg.setTextColor(hasGrades ? primary : ContextCompat.getColor(context, R.color.text_hint));
        holder.tvAvgLabel.setText(hasGrades ? "平均分 · " + s.gradeCount + " 条" : "暂无成绩");

        holder.btnExpand.setRotation(expandedIds.contains(s.id) ? 180f : 0f);
        holder.itemView.setOnClickListener(v -> listener.onStudentClick(s));
        holder.btnExpand.setOnClickListener(v -> listener.onToggle(s));
    }

    private void bindChild(ChildHolder holder, GradeRecord g) {
        Context context = holder.itemView.getContext();
        boolean pass = g.isPass(passLine);
        int color = ContextCompat.getColor(context, pass ? R.color.success : R.color.danger);

        holder.tvCourseName.setText(g.courseName);
        holder.tvCourseMeta.setText(g.semester + " · " + Validators.formatScore(g.credit) + " 学分 · " + g.teacher);
        holder.tvScore.setText(Validators.formatScore(g.score));
        holder.tvScore.setTextColor(color);
        holder.tvStatus.setText(pass ? "及格" : "不及格");
        holder.tvStatus.setTextColor(color);
        holder.vIndicator.setBackground(UiUtils.roundedRect(context, color, 2));
        holder.itemView.setOnClickListener(v -> listener.onGradeClick(g));
    }

    private String initialOf(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        return name.trim().substring(0, 1);
    }

    static class GroupHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar;
        TextView tvName;
        TextView tvMeta;
        TextView tvAvg;
        TextView tvAvgLabel;
        ImageButton btnExpand;

        GroupHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvName = itemView.findViewById(R.id.tvName);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvAvg = itemView.findViewById(R.id.tvAvg);
            tvAvgLabel = itemView.findViewById(R.id.tvAvgLabel);
            btnExpand = itemView.findViewById(R.id.btnExpand);
        }
    }

    static class ChildHolder extends RecyclerView.ViewHolder {
        View vIndicator;
        TextView tvCourseName;
        TextView tvCourseMeta;
        TextView tvScore;
        TextView tvStatus;

        ChildHolder(@NonNull View itemView) {
            super(itemView);
            vIndicator = itemView.findViewById(R.id.vIndicator);
            tvCourseName = itemView.findViewById(R.id.tvCourseName);
            tvCourseMeta = itemView.findViewById(R.id.tvCourseMeta);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
