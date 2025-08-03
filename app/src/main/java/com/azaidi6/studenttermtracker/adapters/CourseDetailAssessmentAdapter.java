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
import com.azaidi6.studenttermtracker.activities.AddEditAssessmentActivity;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.Course;

import java.util.List;

public class CourseDetailAssessmentAdapter extends RecyclerView.Adapter<CourseDetailAssessmentAdapter.TermViewHolder> {
    List<Assessment> assessmentList;
    private CourseDetailAssessmentAdapter.OnAssessmentClickListener onAssessmentClickListener;

    public interface OnAssessmentClickListener {
        void onAssessmentClick(Assessment assessment);
    }

    public CourseDetailAssessmentAdapter(List<Assessment> assessmentList, CourseDetailAssessmentAdapter.OnAssessmentClickListener listener) {
        this.assessmentList = assessmentList;
        this.onAssessmentClickListener = listener;
    }


    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.assessment_list_item, parent, false);
        return new TermViewHolder(view, parent.getContext()).linkAdapter(this);
    }

    @Override
    public void onBindViewHolder(@NonNull TermViewHolder holder, int position) {
        Assessment assessment = assessmentList.get(position);
        holder.bind(assessment);

    }

    @Override
    public int getItemCount() {
        return assessmentList.size();
    }

    public class TermViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewAssessmentTitle;
        private TextView textViewAssessmentStartDate;
        private TextView textViewAssessmentEndDate;
        private CourseDetailAssessmentAdapter adapter;
        private DatabaseHelper db = new DatabaseHelper(itemView.getContext());

        public TermViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            textViewAssessmentTitle = itemView.findViewById(R.id.textViewAssessmentTitle);
            textViewAssessmentStartDate = itemView.findViewById(R.id.textViewAssessmentStartDate);
            textViewAssessmentEndDate = itemView.findViewById(R.id.textViewAssessmentEndDate);
            itemView.setOnClickListener(v -> {
                //
            });

            ImageButton editButton = itemView.findViewById(R.id.editAssessmentButton);
            editButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if(position != RecyclerView.NO_POSITION) {
                    Intent intent = new Intent(context, AddEditAssessmentActivity.class);
                    intent.putExtra("assessmentId", adapter.assessmentList.get(position).getId());
                    context.startActivity(intent);
                    adapter.notifyItemChanged(position);
                }
            });

            ImageButton deleteButton = itemView.findViewById(R.id.deleteAssessmentButton);
            deleteButton.setOnClickListener(v -> {
                Assessment assessment =  db.getAssessment(adapter.assessmentList.get(getAdapterPosition()).getId());
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Remove Assessment from Course");
                builder.setMessage("Are you sure you want to remove the associated assessment from course?");
                builder.setPositiveButton("Yes", (dialogInterface, i) -> {
                    // Update existing term
                    Log.d("ASSESSMENT_ADAPTER", "Updating Assessment course ID in DB");
                    int courseId = assessment.getCourseId();
                    boolean result = db.updateAssessment(assessment.getId(), assessment.getTitle(), assessment.getStartDate(), assessment.getEndDate(), assessment.getType(), 0);
                    adapter.assessmentList = db.getAllAssessments(courseId);
                    adapter.notifyItemChanged(getAdapterPosition());
                    if (result) {
                        Toast.makeText(context, "Assessment removed from course successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error removing assessment from course", Toast.LENGTH_SHORT).show();
                    }
                });
                builder.setNegativeButton("No", (dialogInterface, i) -> {
                    Toast.makeText(context, "Assessment removal cancelled", Toast.LENGTH_SHORT).show();
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            });
        }

        public TermViewHolder linkAdapter(CourseDetailAssessmentAdapter adapter) {
            this.adapter = adapter;
            return this;
        }

        public void bind(Assessment assessment) {
            textViewAssessmentTitle.setText(assessment.getTitle());
            textViewAssessmentStartDate.setText(String.format("%s", assessment.getStartDate()));
            textViewAssessmentEndDate.setText(String.format("%s", assessment.getEndDate()));
        }

    }
}

