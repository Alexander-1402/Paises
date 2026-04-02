package org.example.paises;

public class Item {
    private int id;
    private String nombre;
    private int habitantes;
    private int equivalencia;
    private int posicion;

    public Item(int id, String nombre, int habitantes, int equivalencia, int posicion) {
        this.id = id;
        this.nombre = nombre;
        this.habitantes = habitantes;
        this.equivalencia = equivalencia;
        this.posicion = posicion;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public int getHabitantes() { return habitantes; }
    public int getEquivalencia() { return equivalencia; }
    public int getPosicion() { return posicion; }
}