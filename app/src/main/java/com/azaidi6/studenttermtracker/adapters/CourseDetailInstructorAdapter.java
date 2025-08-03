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
import com.azaidi6.studenttermtracker.activities.AddEditInstructorActivity;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.Instructor;

import java.util.List;

public class CourseDetailInstructorAdapter extends RecyclerView.Adapter<CourseDetailInstructorAdapter.TermViewHolder> {
    List<Instructor> instructorList;
    private OnInstructorClickListener onInstructorClickListener;

    public interface OnInstructorClickListener {
        void onInstructorClick(Instructor instructor);
    }

    public CourseDetailInstructorAdapter(List<Instructor> instructorList, OnInstructorClickListener listener) {
        this.instructorList = instructorList;
        this.onInstructorClickListener = listener;
    }

    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.instructor_list_item, parent, false);
        return new TermViewHolder(view, parent.getContext()).linkAdapter(this);
    }

    @Override
    public void onBindViewHolder(@NonNull TermViewHolder holder, int position) {
        Instructor instructor = instructorList.get(position);
        holder.bind(instructor);

    }

    @Override
    public int getItemCount() {
        return instructorList.size();
    }

    public class TermViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewInstructorName;
        private TextView textViewInstructorEmail;
        private TextView textViewInstructorNumber;
        private CourseDetailInstructorAdapter adapter;
        private DatabaseHelper db = new DatabaseHelper(itemView.getContext());

        public TermViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            textViewInstructorName = itemView.findViewById(R.id.textViewInstructorName);
            textViewInstructorEmail = itemView.findViewById(R.id.textViewInstructorEmail);
            textViewInstructorNumber = itemView.findViewById(R.id.textViewInstructorNumber);
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                onInstructorClickListener.onInstructorClick(instructorList.get(position));
            });

            ImageButton editButton = itemView.findViewById(R.id.editInstructorButton);
            editButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if(position != RecyclerView.NO_POSITION) {
                    Intent intent = new Intent(context, AddEditInstructorActivity.class);
                    intent.putExtra("instructorId", adapter.instructorList.get(position).getId());
                    context.startActivity(intent);
                    adapter.notifyItemChanged(position);
                }
            });

            ImageButton deleteButton = itemView.findViewById(R.id.deleteInstructorButton);
            deleteButton.setOnClickListener(v -> {
                Instructor instructor =  db.getInstructor(adapter.instructorList.get(getAdapterPosition()).getId());
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Remove Instructor from Course");
                builder.setMessage("Are you sure you want to remove the associated instructor from course?");
                builder.setPositiveButton("Yes", (dialogInterface, i) -> {
                    // Update existing term
                    Log.d("INSTRUCTOR_ADAPTER", "Updating Instructor course ID in DB");
                    int courseId = instructor.getCourseId();
                    boolean result = db.updateInstructor(instructor.getId(), instructor.getName(), instructor.getEmail(), instructor.getPhone(), 0);
                    adapter.instructorList = db.getAllInstructors(courseId);
                    adapter.notifyItemChanged(getAdapterPosition());
                    if (result) {
                        Toast.makeText(context, "Instructor removed from course successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error removing instructor from course", Toast.LENGTH_SHORT).show();
                    }
                });
                builder.setNegativeButton("No", (dialogInterface, i) -> {
                    Toast.makeText(context, "Instructor removal cancelled", Toast.LENGTH_SHORT).show();
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            });
        }

        public TermViewHolder linkAdapter(CourseDetailInstructorAdapter adapter) {
            this.adapter = adapter;
            return this;
        }

        public void bind(Instructor instructor) {
            textViewInstructorName.setText(instructor.getName());
            textViewInstructorEmail.setText( instructor.getEmail());
            textViewInstructorNumber.setText(instructor.getPhone());
        }

    }
}

