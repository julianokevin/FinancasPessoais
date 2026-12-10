package com.example.financaspessoais.model;

import com.example.financaspessoais.util.MonthRef;

/** Totais de receitas e despesas de um mês (usado no gráfico de barras). */
public class MonthTotal {

    private final MonthRef month;
    private final long incomeCents;
    private final long expenseCents;

    public MonthTotal(MonthRef month, long incomeCents, long expenseCents) {
        this.month = month;
        this.incomeCents = incomeCents;
        this.expenseCents = expenseCents;
    }

    public MonthRef getMonth() { return month; }
    public long getIncomeCents() { return incomeCents; }
    public long getExpenseCents() { return expenseCents; }
}
