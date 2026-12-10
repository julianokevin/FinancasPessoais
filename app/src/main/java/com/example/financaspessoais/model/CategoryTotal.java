package com.example.financaspessoais.model;

/** Total gasto em uma categoria num período (usado no gráfico de pizza). */
public class CategoryTotal {

    private final String name;
    private final int color;
    private final long totalCents;

    public CategoryTotal(String name, int color, long totalCents) {
        this.name = name;
        this.color = color;
        this.totalCents = totalCents;
    }

    public String getName() { return name; }
    public int getColor() { return color; }
    public long getTotalCents() { return totalCents; }
}
