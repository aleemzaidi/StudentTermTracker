package com.azaidi6.studenttermtracker.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.activities.AddEditCourseActivity;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;

import java.util.List;

public class ExistingCourseAdapter extends RecyclerView.Adapter<ExistingCourseAdapter.TermViewHolder> {
    List<Course> courseList;
    private ExistingCourseAdapter.OnCourseClickListener onCourseClickListener;

    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    public ExistingCourseAdapter(List<Course> courseList, ExistingCourseAdapter.OnCourseClickListener listener) {
        this.courseList = courseList;
        this.onCourseClickListener = listener;
    }


    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.course_list_item2, parent, false);
        return new TermViewHolder(view, parent.getContext()).linkAdapter(this);
    }

    @Override
    public void onBindViewHolder(@NonNull TermViewHolder holder, int position) {
        Course course = courseList.get(position);
        holder.bind(course);

    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    public class TermViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewCourseTitle;
        private TextView textViewCourseDates;
        private ExistingCourseAdapter adapter;
        private DatabaseHelper db = new DatabaseHelper(itemView.getContext());

        public TermViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            textViewCourseTitle = itemView.findViewById(R.id.textViewCourseTitle);
            textViewCourseDates = itemView.findViewById(R.id.textViewCourseDates);
            itemView.setOnClickListener(v -> {
                onCourseClickListener.onCourseClick(courseList.get(getAdapterPosition()));
            });

        }

        public TermViewHolder linkAdapter(ExistingCourseAdapter adapter) {
            this.adapter = adapter;
            return this;
        }

        public void bind(Course course) {
            textViewCourseTitle.setText(course.getTitle());
            textViewCourseDates.setText(String.format("%s - %s", course.getStart(), course.getEnd()));
        }

    }
}

