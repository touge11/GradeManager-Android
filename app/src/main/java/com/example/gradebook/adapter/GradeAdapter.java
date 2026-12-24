package com.example.gradebook.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.R;
import com.example.gradebook.model.Grade;

import java.util.List;

/** 成绩列表适配器：分数按及格线着色 */
public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.VH> {
    private final List<Grade> data;
    private final int passLine;
    private OnItemClick onItemClick;
    private OnItemLongClick onItemLongClick;

    public interface OnItemClick { void onClick(Grade g, int pos); }
    public interface OnItemLongClick { void onLongClick(Grade g, int pos); }

    public GradeAdapter(List<Grade> data, int passLine) {
        this.data = data;
        this.passLine = passLine;
    }
    public void setOnItemClick(OnItemClick l) { this.onItemClick = l; }
    public void setOnItemLongClick(OnItemLongClick l) { this.onItemLongClick = l; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grade, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Grade g = data.get(pos);
        h.student.setText(g.getStudentName());
        h.course.setText(g.getCourseName());
        h.semester.setText("学期：" + (g.getSemester() == null ? "—" : g.getSemester()));
        h.score.setText(String.format("%.0f", g.getScore()));
        int colorRes = g.getScore() < passLine ? R.color.danger : R.color.accent;
        h.score.setTextColor(ContextCompat.getColor(h.itemView.getContext(), colorRes));
        h.itemView.setOnClickListener(v -> {
            if (onItemClick != null) onItemClick.onClick(g, pos);
        });
        h.itemView.setOnLongClickListener(v -> {
            if (onItemLongClick != null) onItemLongClick.onLongClick(g, pos);
            return true;
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView student, course, semester, score;
        VH(View v) {
            super(v);
            student = v.findViewById(R.id.tvStudent);
            course = v.findViewById(R.id.tvCourse);
            semester = v.findViewById(R.id.tvSemester);
            score = v.findViewById(R.id.tvScore);
        }
    }
}
