package com.example.financaspessoais.model;

/**
 * Categoria de uma transação (ex.: Alimentação, Salário).
 * Cada categoria pertence a um tipo: receita ou despesa.
 */
public class Category {

    private long id;
    private String name;
    private int type;
    private int color;
    private int usageCount; // quantidade de transações que usam esta categoria

    public Category() {
    }

    public Category(long id, String name, int type, int color) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.color = color;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }

    public int getUsageCount() { return usageCount; }
    public void setUsageCount(int usageCount) { this.usageCount = usageCount; }

    /** Usado pelo ArrayAdapter do campo de seleção de categoria. */
    @Override
    public String toString() {
        return name;
    }
}
