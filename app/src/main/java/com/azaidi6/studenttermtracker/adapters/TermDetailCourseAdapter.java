package com.azaidi6.studenttermtracker.adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.activities.AddEditCourseActivity;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;

import java.util.List;

public class TermDetailCourseAdapter extends RecyclerView.Adapter<TermDetailCourseAdapter.TermViewHolder> {
    List<Course> courseList;
    private TermDetailCourseAdapter.OnCourseClickListener onCourseClickListener;

    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    public TermDetailCourseAdapter(List<Course> courseList, TermDetailCourseAdapter.OnCourseClickListener listener) {
        this.courseList = courseList;
        this.onCourseClickListener = listener;
    }


    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.course_list_item, parent, false);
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
        private TermDetailCourseAdapter adapter;
        private DatabaseHelper db = new DatabaseHelper(itemView.getContext());

        public TermViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            textViewCourseTitle = itemView.findViewById(R.id.textViewCourseTitle);
            textViewCourseDates = itemView.findViewById(R.id.textViewCourseDates);
            itemView.setOnClickListener(v -> {
                //
            });

            ImageButton editButton = itemView.findViewById(R.id.editCourseButton);
            editButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if(position != RecyclerView.NO_POSITION) {
                    Intent intent = new Intent(context, AddEditCourseActivity.class);
                    intent.putExtra("courseId", adapter.courseList.get(position).getId());
                    context.startActivity(intent);
                    adapter.notifyItemChanged(position);
                }
            });

            ImageButton deleteButton = itemView.findViewById(R.id.deleteCourseButton);
            deleteButton.setOnClickListener(v -> {
                Course course =  db.getCourse(adapter.courseList.get(getAdapterPosition()).getId());
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Remove Course from Term");
                builder.setMessage("Are you sure you want to remove the associated course from term?");
                builder.setPositiveButton("Yes", (dialogInterface, i) -> {
                    // Update existing term
                    Log.d("COURSE_ADAPTER", "Updating Course term ID in DB");
                    int termId = course.getTermId();
                    boolean result = db.updateCourse(course.getId(), course.getTitle(), course.getStart(), course.getEnd(), course.getStatus(), course.getNotes(), 0);
                    adapter.courseList = db.getAllCourses(termId);
                    adapter.notifyItemChanged(getAdapterPosition());
                    if (result) {
                        Toast.makeText(context, "Course removed from term successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error removing course from term", Toast.LENGTH_SHORT).show();
                    }
                });
                builder.setNegativeButton("No", (dialogInterface, i) -> {
                    Toast.makeText(context, "Course removal cancelled", Toast.LENGTH_SHORT).show();
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            });
        }

        public TermViewHolder linkAdapter(TermDetailCourseAdapter adapter) {
            this.adapter = adapter;
            return this;
        }

        public void bind(Course course) {
            textViewCourseTitle.setText(course.getTitle());
            textViewCourseDates.setText(String.format("%s - %s", course.getStart(), course.getEnd()));
        }

    }
}

