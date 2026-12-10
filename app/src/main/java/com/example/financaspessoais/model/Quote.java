package com.example.financaspessoais.model;

/** Cotação de uma moeda em relação ao Real, obtida da API externa. */
public class Quote {

    private final String code;
    private final String name;
    private final double bid;
    private final double pctChange;
    private final double high;
    private final double low;
    private final String createDate;

    public Quote(String code, String name, double bid, double pctChange,
                 double high, double low, String createDate) {
        this.code = code;
        this.name = name;
        this.bid = bid;
        this.pctChange = pctChange;
        this.high = high;
        this.low = low;
        this.createDate = createDate;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public double getBid() { return bid; }
    public double getPctChange() { return pctChange; }
    public double getHigh() { return high; }
    public double getLow() { return low; }
    public String getCreateDate() { return createDate; }

    /** "Dólar Americano/Real Brasileiro" -> "Dólar Americano" */
    public String getShortName() {
        if (name == null) return code;
        int slash = name.indexOf('/');
        return slash > 0 ? name.substring(0, slash) : name;
    }
}
