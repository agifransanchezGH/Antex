package com.example.antex2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Contenedor para adaptadores relacionados con categorías.
 * Actualmente contiene el adaptador para mostrar resúmenes de categorías.
 *
 * @author Antex2
 * @version 1.0
 */
public class CategoryAdapter {

    /**
     * Adaptador para mostrar resúmenes de gastos por categoría en un RecyclerView.
     * Muestra el nombre de la categoría y su monto total acumulado.
     */
    public static class CategorySummaryAdapter extends RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder> {

       /** Lista de resúmenes de gastos por categoría */
        private final List<CategorySummary> resumen;

        /**
         * Crea un nuevo adaptador con la lista de resúmenes.
         *
         * @param resumen Lista de objetos {@link CategorySummary}
         */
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

        /**
         * ViewHolder que representa cada ítem de resumen de categoría.
         * Contiene referencias a los TextViews que muestran el nombre y el total.
         */
        public static class ViewHolder extends RecyclerView.ViewHolder {
            private final TextView tvName;
            private final TextView tvTotal;

            /**
             * Inicializa las vistas del ítem.
             *
             * @param itemView Vista raíz del ítem
             */
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_category_name);
                tvTotal = itemView.findViewById(R.id.tv_category_total);
            }

            /**
             * Asocia los datos del resumen con las vistas.
             *
             * @param item Objeto {@link CategorySummary} con los datos a mostrar
             */
            public void bind(CategorySummary item) {
                tvName.setText(item.getCategory());
                tvTotal.setText(item.getFormattedTotal());
            }
        }
    }
}
