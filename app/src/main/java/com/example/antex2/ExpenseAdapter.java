package com.example.antex2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {
    private List<Expense> expenseList;
    private boolean summaryResume;
    public ExpenseAdapter(List<Expense> expenseList, boolean summaryResume) {
        this.expenseList = expenseList;
        this.summaryResume = summaryResume;
    }

    @Override
    public ExpenseViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.textAmount.setText("$ " + expense.getAmount());
        holder.textCategory.setText(expense.getCategory());
    }


    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView textAmount, textCategory, textDescription;

        public ExpenseViewHolder(View itemView) {
            super(itemView);
            textAmount = itemView.findViewById(R.id.tv_amount);
            textCategory = itemView.findViewById(R.id.tv_category);

        }
    }
}