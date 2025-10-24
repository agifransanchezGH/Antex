package com.example.antex2;

/**
 *  Representa un gasto individual en la aplicación.
 *  Cada gasto tiene una categoría, monto, descripción y marca de tiempo.
 *  Esta clase se utiliza para persistencia con Gson, por lo que incluye un constructor sin argumentos.
 *  @author Antex2
 *  @version 1.0
 */
public class Expense {
    /** Categoría del gasto (ej: "Comida", "Transporte", etc.) */
    private String category;

    /** Monto del gasto en la moneda predeterminada */
    private double amount;

    /** Descripción opcional del gasto */
    private String description;

    /** Marca de tiempo Unix (milliseconds) cuando se creó el gasto */
    private long timestamp;

    // Constructor requerido por Gson (sin argumentos)
    public Expense() {}

    /**
    * Constructor principal de la clase Expense(Gasto)
    * @param category - tipo String con la categoría del gasto
    * @param amount - tipo double con la cantidad(precio) del gasto
    * @param description - tipo String con la descripcion del gasto
    */
    public Expense(String category, double amount, String description) {
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.timestamp = System.currentTimeMillis();
    }

    /**
    * Método para obtener la categoría
    * @return String - categoría del gasto 
    */
    public String getCategory() {
        return category;
    }

    /**
    * Método para obtener la categoría
    * @return double - cantidad(precio) almacenado 
    */
    public double getAmount() {
        return amount;
    }

    /**
    * Método para obtener la categoría
    * @return String - descripcion alamcenada
    */
    public String getDescription() {
        return description;
    }

    /**
    * Método para obtener la categoría
    * @return long - medida de segundos almacenada en el momento de guardar el gasto
    */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Método para establecer la categoría
     * @param String - categoría nueva
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Método para establecer la cantidad(precio)
     * @param double - cantidad nueva
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /**
     * Método para establecer la descripción
     * @param String - descripción nueva
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Método para establecer la cantidad de segundos
     * @param String - cantidda de segundos nueva
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}