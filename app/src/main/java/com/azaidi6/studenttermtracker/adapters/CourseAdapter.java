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
import com.azaidi6.studenttermtracker.activities.AddExistingCourseActivity;
import com.azaidi6.studenttermtracker.activities.TermDetailActivity;
import com.azaidi6.studenttermtracker.helper.AlarmHelper;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.Term;

import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.TermViewHolder> {
    List<Course> courseList;
    private CourseAdapter.OnCourseClickListener onCourseClickListener;

    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    public CourseAdapter(List<Course> courseList, CourseAdapter.OnCourseClickListener listener) {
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
        private CourseAdapter adapter;
        private DatabaseHelper db = new DatabaseHelper(itemView.getContext());

        public TermViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            textViewCourseTitle = itemView.findViewById(R.id.textViewCourseTitle);
            textViewCourseDates = itemView.findViewById(R.id.textViewCourseDates);
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                onCourseClickListener.onCourseClick(courseList.get(position));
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
                builder.setTitle("Delete Course");
                builder.setMessage("Are you sure you want to delete the course?");
                builder.setPositiveButton("Yes", (dialogInterface, i) -> {
                    Log.d("COURSE_ADAPTER", "Removing Course from DB");
                    AlarmHelper am = new AlarmHelper();
                    try {
                        am.cancelAlarm(context,
                                Integer.parseInt(String.valueOf(101) + String.valueOf(course.getId())));
                    } catch (Exception e) {
                        Log.d("ALARM_ERROR", e.getMessage());
                    }

                    try {
                        am.cancelAlarm(context,
                                Integer.parseInt(String.valueOf(102) + String.valueOf(course.getId())));
                        Log.d("ALARM_MANAGER", "Alarm for " + course.getTitle() + " cancelled.");
                    } catch (Exception e) {
                        Log.d("ALARM_ERROR", e.getMessage());
                    }

                    boolean result = db.deleteCourse(adapter.courseList.get(getAdapterPosition()).getId());
                    adapter.courseList.remove(getAdapterPosition());
                    adapter.notifyItemRemoved(getAdapterPosition());
                    if (result) {
                        Toast.makeText(context, "Course deleted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error deleting course", Toast.LENGTH_SHORT).show();
                    }
                });
                builder.setNegativeButton("No", (dialogInterface, i) -> {
                    Toast.makeText(context, "Course deletion cancelled", Toast.LENGTH_SHORT).show();

                });
                AlertDialog dialog = builder.create();
                dialog.show();
            });
        }

        public TermViewHolder linkAdapter(CourseAdapter adapter) {
            this.adapter = adapter;
            return this;
        }

        public void bind(Course course) {
            textViewCourseTitle.setText(course.getTitle());
            textViewCourseDates.setText(String.format("%s - %s", course.getStart(), course.getEnd()));
        }

    }
}

