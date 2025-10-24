package com.example.antex2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adaptador para mostrar una lista de gastos en un RecyclerView.
 * Soporta dos modos de visualización: completo y resumido.
 * En modo resumido (summaryResume=true) oculta la descripción del gasto.
 *
 * @author Antex2
 * @version 1.0
 * @see Expense
 * @see RecyclerView.Adapter
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    /** Lista de gastos a mostrar */
    private final List<Expense> expenseList;
    /** True para modo resumido (sin descripción), false para modo completo */
    private final boolean summaryResume;

    /**
     * Constructor del adaptador.
     *
     * @param expenseList Lista de gastos a mostrar
     * @param summaryResume True para modo resumido (oculta descripción),
     *                     False para mostrar todos los detalles
     */
    public ExpenseAdapter(List<Expense> expenseList, boolean summaryResume) {
        this.expenseList = expenseList;
        this.summaryResume = summaryResume;
    }

    /**
     * Crea nuevas vistas (invocado por el layout manager).
     * Infla el layout de item_expense.xml para crear las vistas de los items.
     *
     * @param parent Grupo al que se añadirá la nueva vista
     * @param viewType Tipo de vista a crear
     * @return Un nuevo ViewHolder que contiene la vista del item
     */
    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    /**
     * Actualiza el contenido de una vista (invocado por el layout manager).
     * Vincula los datos del gasto en la posición especificada con la vista.
     *
     * @param holder ViewHolder a actualizar
     * @param position Posición del item en la lista de gastos
     */
    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.bind(expense, summaryResume);
    }

    /**
     * Devuelve el número total de items en el conjunto de datos.
     *
     * @return Número total de gastos en la lista
     */
    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    /**
     * ViewHolder que contiene la vista de un item de gasto.
     * Mantiene referencias a las vistas individuales dentro del item
     * para evitar búsquedas repetidas con findViewById.
     */
    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        /** TextView para mostrar el monto del gasto */
        private final TextView textAmount;
        /** TextView para mostrar la categoría del gasto */
        private final TextView textCategory;
        /** TextView para mostrar la descripción del gasto (opcional) */
        private final TextView textDescription;

        /**
         * Constructor del ViewHolder.
         * Inicializa las referencias a las vistas dentro del item.
         *
         * @param itemView Vista del item que contiene los elementos a mostrar
         */
        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            textAmount = itemView.findViewById(R.id.tv_amount);
            textCategory = itemView.findViewById(R.id.tv_category);
            textDescription = itemView.findViewById(R.id.tv_description); // si existe en layout
        }

        /**
         * Vincula los datos de un gasto con las vistas del ViewHolder.
         * Formatea y muestra el monto, categoría y descripción (si corresponde).
         *
         * @param expense Gasto cuyos datos se mostrarán
         * @param summaryResume True para ocultar la descripción, false para mostrarla
         */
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