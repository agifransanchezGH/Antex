package com.example.antex2;

/**
 * Clase inmutable que representa el resumen de gastos por categoría.
 * Contiene el nombre de la categoría y el monto total acumulado.
 * Provee métodos para obtener los valores y formatear el total.
 *
 * @author Antex2
 * @version 1.0
 */
public class CategorySummary {

    /** Nombre de la categoría */
    private final String category;
    /** Monto total acumulado en la categoría */
    private final double total;

    /**
     * Crea un nuevo resumen de categoría.
     *
     * @param category Nombre de la categoría
     * @param total Monto total acumulado
     */
    public CategorySummary(String category, double total) {
        this.category = category;
        this.total = total;
    }

    /**
     * Devuelve el nombre de la categoría.
     *
     * @return Nombre de la categoría
     */
    public String getCategory() {
        return category;
    }

    /**
     * Devuelve el monto total acumulado en la categoría.
     *
     * @return Monto total como valor numérico
     */
    public double getTotal() {
        return total;
    }

    /**
     * Devuelve el monto total formateado como cadena con símbolo de moneda.
     *
     * @return Monto total en formato "$ 0.00"
     */
    public String getFormattedTotal() {
        return String.format("$ %.2f", total);
    }

}