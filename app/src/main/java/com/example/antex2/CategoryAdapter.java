package com.example.antex2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CategoryAdapter {

    public static class CategorySummaryAdapter extends RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder> {

        private final List<CategorySummary> resumen;

        public CategorySummaryAdapter(List<CategorySummary> resumen) {
            this.resumen = resumen;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_category_summary, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CategorySummary item = resumen.get(position);
            holder.bind(item);
        }

        @Override
        public int getItemCount() {
            return resumen.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            private final TextView tvName;
            private final TextView tvTotal;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_category_name);
                tvTotal = itemView.findViewById(R.id.tv_category_total);
            }

            public void bind(CategorySummary item) {
                tvName.setText(item.getCategory());
                tvTotal.setText(item.getFormattedTotal());
            }
        }
    }
}