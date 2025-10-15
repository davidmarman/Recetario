package com.example.recetariodavid;

import java.util.List;

public class Receta {
    private String nombre;
    private String categoria;
    private String dificultad;
    private int tiempo;
    private List<String> ingredientes;

    public Receta(String nombre, String categoria, String dificultad, int tiempo, List<String> ingredientes) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.dificultad = dificultad;
        this.tiempo = tiempo;
        this.ingredientes = ingredientes;
    }

    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public String getDificultad() { return dificultad; }
    public int getTiempo() { return tiempo; }
    public List<String> getIngredientes() { return ingredientes; }
}
