package com.example.financaspessoais.util;

import java.util.Calendar;
import java.util.Locale;

/**
 * Referência imutável a um mês/ano. Facilita a navegação entre meses
 * e a geração dos intervalos de datas usados nas consultas SQL.
 */
public final class MonthRef {

    private static final String[] NAMES = {
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };

    public final int year;
    public final int month; // 1 a 12

    public MonthRef(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Mês inválido: " + month);
        }
        this.year = year;
        this.month = month;
    }

    public static MonthRef current() {
        Calendar c = Calendar.getInstance();
        return new MonthRef(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1);
    }

    public MonthRef previous() {
        return month == 1 ? new MonthRef(year - 1, 12) : new MonthRef(year, month - 1);
    }

    public MonthRef next() {
        return month == 12 ? new MonthRef(year + 1, 1) : new MonthRef(year, month + 1);
    }

    public MonthRef minus(int months) {
        MonthRef ref = this;
        for (int i = 0; i < months; i++) {
            ref = ref.previous();
        }
        return ref;
    }

    public boolean isCurrent() {
        return equals(current());
    }

    /** Primeiro dia do mês, ex.: 2026-12-01 */
    public String startDate() {
        return String.format(Locale.US, "%04d-%02d-01", year, month);
    }

    /** Limite superior do mês (comparação de texto ISO funciona com "31"). */
    public String endDate() {
        return String.format(Locale.US, "%04d-%02d-31", year, month);
    }

    /** Ex.: "Dezembro de 2026" */
    public String label() {
        return NAMES[month - 1] + " de " + year;
    }

    /** Ex.: "Dez" */
    public String shortLabel() {
        return NAMES[month - 1].substring(0, 3);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MonthRef)) return false;
        MonthRef other = (MonthRef) o;
        return year == other.year && month == other.month;
    }

    @Override
    public int hashCode() {
        return year * 100 + month;
    }
}
