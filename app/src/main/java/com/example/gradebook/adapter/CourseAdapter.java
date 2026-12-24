package com.example.gradebook.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.R;
import com.example.gradebook.model.Course;

import java.util.List;

/** 课程列表适配器 */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.VH> {
    private final List<Course> data;
    private OnItemClick onItemClick;
    private OnItemLongClick onItemLongClick;

    public interface OnItemClick { void onClick(Course c, int pos); }
    public interface OnItemLongClick { void onLongClick(Course c, int pos); }

    public CourseAdapter(List<Course> data) { this.data = data; }
    public void setOnItemClick(OnItemClick l) { this.onItemClick = l; }
    public void setOnItemLongClick(OnItemLongClick l) { this.onItemLongClick = l; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Course c = data.get(pos);
        h.cname.setText(c.getCname());
        h.teacher.setText("教师：" + (c.getTeacher() == null ? "—" : c.getTeacher()));
        h.credit.setText("学分：" + c.getCredit());
        h.itemView.setOnClickListener(v -> {
            if (onItemClick != null) onItemClick.onClick(c, pos);
        });
        h.itemView.setOnLongClickListener(v -> {
            if (onItemLongClick != null) onItemLongClick.onLongClick(c, pos);
            return true;
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView cname, teacher, credit;
        VH(View v) {
            super(v);
            cname = v.findViewById(R.id.tvCname);
            teacher = v.findViewById(R.id.tvTeacher);
            credit = v.findViewById(R.id.tvCredit);
        }
    }
}
