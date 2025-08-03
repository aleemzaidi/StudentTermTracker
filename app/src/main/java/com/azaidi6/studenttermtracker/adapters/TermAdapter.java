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

import com.azaidi6.studenttermtracker.activities.AddEditTermActivity;
import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.Term;

import java.util.List;

public class TermAdapter extends RecyclerView.Adapter<TermAdapter.TermViewHolder> {
    List<Term> termList;
    private OnTermClickListener onTermClickListener;

    public interface OnTermClickListener {
        void onTermClick(Term term);
    }

    public TermAdapter(List<Term> termList, OnTermClickListener listener) {
        this.termList = termList;
        this.onTermClickListener = listener;
    }

    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.term_list_item, parent, false);
        return new TermViewHolder(view, parent.getContext()).linkAdapter(this);
    }

    @Override
    public void onBindViewHolder(@NonNull TermViewHolder holder, int position) {
        Term term = termList.get(position);
        holder.bind(term);

    }

    @Override
    public int getItemCount() {
        return termList.size();
    }

    public class TermViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewTermTitle;
        private TextView textViewTermDates;
        private TermAdapter adapter;
        private DatabaseHelper db = new DatabaseHelper(itemView.getContext());

        public TermViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            textViewTermTitle = itemView.findViewById(R.id.textViewTermTitle);
            textViewTermDates = itemView.findViewById(R.id.textViewTermDates);
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                onTermClickListener.onTermClick(termList.get(position));
            });

            ImageButton editButton = itemView.findViewById(R.id.editTermButton);
            editButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if(position != RecyclerView.NO_POSITION) {
                    Intent intent = new Intent(context, AddEditTermActivity.class);
                    intent.putExtra("termId", adapter.termList.get(position).getId());
                    context.startActivity(intent);
                    adapter.notifyItemChanged(position);
                }
            });

            ImageButton deleteButton = itemView.findViewById(R.id.deleteTermButton);
            deleteButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                List<Course> courses = db.getAllCourses(adapter.termList.get(position).getId());
                if(courses.isEmpty()) {
                    boolean result = db.deleteTerm(adapter.termList.get(getAdapterPosition()).getId());
                    adapter.termList.remove(getAdapterPosition());
                    adapter.notifyItemRemoved(getAdapterPosition());
                    if (result) {
                        Toast.makeText(context, "Term deleted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error deleting term", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Cannot delete term with associated courses", Toast.LENGTH_SHORT).show();
                }
            });
        }

        public TermViewHolder linkAdapter(TermAdapter adapter) {
            this.adapter = adapter;
            return this;
        }

        public void bind(Term term) {
            textViewTermTitle.setText(term.getTitle());
            textViewTermDates.setText(String.format("%s - %s", term.getStart(), term.getEnd()));
        }

    }
}

