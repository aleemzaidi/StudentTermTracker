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
import com.azaidi6.studenttermtracker.activities.AddEditInstructorActivity;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Instructor;

import java.util.List;

public class ExistingInstructorAdapter extends RecyclerView.Adapter<ExistingInstructorAdapter.TermViewHolder> {
    List<Instructor> instructorList;
    private OnInstructorClickListener onInstructorClickListener;

    public interface OnInstructorClickListener {
        void onInstructorClick(Instructor instructor);
    }

    public ExistingInstructorAdapter(List<Instructor> instructorList, OnInstructorClickListener listener) {
        this.instructorList = instructorList;
        this.onInstructorClickListener = listener;
    }

    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.instructor_list_item2, parent, false);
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
        private ExistingInstructorAdapter adapter;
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

        }

        public TermViewHolder linkAdapter(ExistingInstructorAdapter adapter) {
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

