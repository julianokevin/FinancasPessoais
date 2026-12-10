package com.example.financaspessoais.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Currency;
import java.util.Date;
import java.util.Locale;

/** Funções utilitárias de formatação e conversão (moeda, datas, valores digitados). */
public final class Formatters {

    public static final Locale PT_BR = new Locale("pt", "BR");

    private Formatters() {
    }

    /** 123456 centavos -> "R$ 1.234,56" */
    public static String money(long cents) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(cents / 100.0);
    }

    /** 5.4321 -> "R$ 5,43" */
    public static String money(double value) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(value);
    }

    /** Formato curto para eixos de gráfico: "R$ 4,5 mil" */
    public static String compactMoney(long cents) {
        double value = cents / 100.0;
        if (value >= 1_000_000) {
            return String.format(PT_BR, "R$ %.1f mi", value / 1_000_000);
        } else if (value >= 1_000) {
            return String.format(PT_BR, "R$ %.1f mil", value / 1_000);
        }
        return String.format(PT_BR, "R$ %.0f", value);
    }

    /** Valor em moeda estrangeira, ex.: "US$ 18,42" ou "₿ 0,00001234" */
    public static String foreign(double value, String code) {
        if ("BTC".equals(code)) {
            return String.format(PT_BR, "₿ %.8f", value);
        }
        try {
            NumberFormat nf = NumberFormat.getCurrencyInstance(PT_BR);
            nf.setCurrency(Currency.getInstance(code));
            return nf.format(value);
        } catch (IllegalArgumentException e) {
            return String.format(PT_BR, "%s %.2f", code, value);
        }
    }

    /** 12.5 -> "12,5%" */
    public static String percent(double value) {
        return String.format(PT_BR, "%.1f%%", value);
    }

    /** Centavos -> texto para edição: 123456 -> "1234,56" */
    public static String centsToInput(long cents) {
        return String.format(PT_BR, "%.2f", cents / 100.0);
    }

    /**
     * Converte o texto digitado pelo usuário em centavos.
     * Aceita "1234,56", "1.234,56", "1234.56" e "R$ 12".
     *
     * @return valor em centavos, ou -1 se o texto for inválido
     */
    public static long parseCents(String input) {
        if (input == null) return -1;
        String s = input.replace("R$", "").replace(" ", "").replace(" ", "").trim();
        if (s.isEmpty()) return -1;

        if (s.contains(",")) {
            // padrão brasileiro: ponto = milhar, vírgula = decimal
            s = s.replace(".", "").replace(",", ".");
        } else if (s.indexOf('.') != s.lastIndexOf('.')) {
            // vários pontos: são separadores de milhar
            s = s.replace(".", "");
        }
        try {
            BigDecimal value = new BigDecimal(s).setScale(2, RoundingMode.HALF_UP);
            if (value.signum() < 0) return -1;
            return value.movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            return -1;
        }
    }

    /** "2026-12-09" -> "09/12/2026" */
    public static String isoToBr(String iso) {
        if (iso == null || iso.length() < 10) return "";
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
    }

    /** Monta data ISO a partir de ano, mês (0-11) e dia. */
    public static String toIso(int year, int monthZeroBased, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day);
    }

    public static String todayIso() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
