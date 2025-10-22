package com.example.antex2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CategoryAdapter {

    public static class CategorySummaryAdapter extends RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder> {
        private List<CategorySummary> resumen;

        public CategorySummaryAdapter(List<CategorySummary> resumen) {
            this.resumen = resumen;
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvTotal;

            public ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_category_name);
                tvTotal = itemView.findViewById(R.id.tv_category_total);
            }
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_category_summary, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            CategorySummary item = resumen.get(position);
            holder.tvName.setText(item.getCategory());
            holder.tvTotal.setText(String.format("$ %.2f", item.getTotal()));
        }

        @Override
        public int getItemCount() {
            return resumen.size();
        }
    }
}
