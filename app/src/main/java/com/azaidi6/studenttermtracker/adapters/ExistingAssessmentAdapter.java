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

import java.util.List;

public class ExistingAssessmentAdapter extends RecyclerView.Adapter<ExistingAssessmentAdapter.TermViewHolder> {
    List<Assessment> assessmentList;
    private ExistingAssessmentAdapter.OnAssessmentClickListener onAssessmentClickListener;

    public interface OnAssessmentClickListener {
        void onAssessmentClick(Assessment assessment);
    }

    public ExistingAssessmentAdapter(List<Assessment> assessmentList, ExistingAssessmentAdapter.OnAssessmentClickListener listener) {
        this.assessmentList = assessmentList;
        this.onAssessmentClickListener = listener;
    }


    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.assessment_list_item2, parent, false);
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
        private ExistingAssessmentAdapter adapter;
        private DatabaseHelper db = new DatabaseHelper(itemView.getContext());

        public TermViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            textViewAssessmentTitle = itemView.findViewById(R.id.textViewAssessmentTitle);
            textViewAssessmentStartDate = itemView.findViewById(R.id.textViewAssessmentStartDate);
            textViewAssessmentEndDate = itemView.findViewById(R.id.textViewAssessmentEndDate);
            itemView.setOnClickListener(v -> {
                onAssessmentClickListener.onAssessmentClick(assessmentList.get(getAdapterPosition()));
            });

        }

        public TermViewHolder linkAdapter(ExistingAssessmentAdapter adapter) {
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

