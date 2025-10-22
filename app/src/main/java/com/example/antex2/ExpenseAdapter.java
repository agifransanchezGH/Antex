package com.example.antex2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private final List<Expense> expenseList;
    private final boolean summaryResume;

    public ExpenseAdapter(List<Expense> expenseList, boolean summaryResume) {
        this.expenseList = expenseList;
        this.summaryResume = summaryResume;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.bind(expense, summaryResume);
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final TextView textAmount;
        private final TextView textCategory;
        private final TextView textDescription;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            textAmount = itemView.findViewById(R.id.tv_amount);
            textCategory = itemView.findViewById(R.id.tv_category);
            textDescription = itemView.findViewById(R.id.tv_description); // si existe en layout
        }

        public void bind(Expense expense, boolean summaryResume) {
            textAmount.setText(String.format("$ %.2f", expense.getAmount()));
            textCategory.setText(expense.getCategory());

            if (textDescription != null) {
                textDescription.setVisibility(summaryResume ? View.GONE : View.VISIBLE);
                textDescription.setText(expense.getDescription());
            }
        }
    }
}