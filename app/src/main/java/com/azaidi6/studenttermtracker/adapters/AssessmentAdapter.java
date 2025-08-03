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
import com.azaidi6.studenttermtracker.activities.AddEditCourseActivity;
import com.azaidi6.studenttermtracker.helper.AlarmHelper;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.Course;

import java.util.List;

public class AssessmentAdapter extends RecyclerView.Adapter<AssessmentAdapter.TermViewHolder> {
    List<Assessment> assessmentList;
    private AssessmentAdapter.OnAssessmentClickListener onAssessmentClickListener;

    public interface OnAssessmentClickListener {
        void onAssessmentClick(Assessment assessment);
    }

    public AssessmentAdapter(List<Assessment> assessmentList, AssessmentAdapter.OnAssessmentClickListener listener) {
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
        private AssessmentAdapter adapter;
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
                builder.setTitle("Delete Assessment");
                builder.setMessage("Are you sure you want to delete the assessment?");
                builder.setPositiveButton("Yes", (dialogInterface, i) -> {
                    Log.d("ASSESSMENT_ADAPTER", "Removing Assessment from DB");

                    AlarmHelper am = new AlarmHelper();
                    try {
                        am.cancelAlarm(context,
                                Integer.parseInt(String.valueOf(103) + String.valueOf(assessment.getId())));
                        Log.d("ALARM_MANAGER", "Alarm for " + assessment.getTitle() + " cancelled.");
                    } catch (Exception e) {
                        Log.d("ALARM_ERROR", e.getMessage());
                    }

                    boolean result = db.deleteAssessment(adapter.assessmentList.get(getAdapterPosition()).getId());
                    adapter.assessmentList.remove(getAdapterPosition());
                    adapter.notifyItemRemoved(getAdapterPosition());
                    if (result) {
                        Toast.makeText(context, "Assessment deleted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error deleting assessment", Toast.LENGTH_SHORT).show();
                    }
                });
                builder.setNegativeButton("No", (dialogInterface, i) -> {
                    Toast.makeText(context, "Assessment deletion cancelled", Toast.LENGTH_SHORT).show();

                });
                AlertDialog dialog = builder.create();
                dialog.show();
            });
        }

        public TermViewHolder linkAdapter(AssessmentAdapter adapter) {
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

