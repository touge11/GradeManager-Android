package com.example.gradebook.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.R;
import com.example.gradebook.model.Student;

import java.util.List;

/** 学生列表适配器（第3章 RecyclerView） */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.VH> {
    private final List<Student> data;
    private OnItemClick onItemClick;
    private OnItemLongClick onItemLongClick;

    public interface OnItemClick { void onClick(Student s, int pos); }
    public interface OnItemLongClick { void onLongClick(Student s, int pos); }

    public StudentAdapter(List<Student> data) { this.data = data; }
    public void setOnItemClick(OnItemClick l) { this.onItemClick = l; }
    public void setOnItemLongClick(OnItemLongClick l) { this.onItemLongClick = l; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Student s = data.get(pos);
        h.name.setText(s.getName());
        h.sno.setText("学号：" + s.getSno());
        h.major.setText("专业：" + (s.getMajor() == null ? "—" : s.getMajor()));
        h.itemView.setOnClickListener(v -> {
            if (onItemClick != null) onItemClick.onClick(s, pos);
        });
        h.itemView.setOnLongClickListener(v -> {
            if (onItemLongClick != null) onItemLongClick.onLongClick(s, pos);
            return true;
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, sno, major;
        VH(View v) {
            super(v);
            name = v.findViewById(R.id.tvName);
            sno = v.findViewById(R.id.tvSno);
            major = v.findViewById(R.id.tvMajor);
        }
    }
}
