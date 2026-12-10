package com.example.financaspessoais.model;

/**
 * Representa uma transação financeira (receita ou despesa).
 * O valor é guardado em centavos (long) para evitar erros de arredondamento com double.
 */
public class Transaction {

    public static final int TIPO_RECEITA = 1;
    public static final int TIPO_DESPESA = 2;

    private long id;
    private String description;
    private long amountCents;
    private int type;
    private long categoryId;
    private String categoryName;
    private int categoryColor;
    private String date; // formato ISO: yyyy-MM-dd
    private String note;

    public Transaction() {
    }

    public boolean isIncome() {
        return type == TIPO_RECEITA;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getAmountCents() { return amountCents; }
    public void setAmountCents(long amountCents) { this.amountCents = amountCents; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public int getCategoryColor() { return categoryColor; }
    public void setCategoryColor(int categoryColor) { this.categoryColor = categoryColor; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
