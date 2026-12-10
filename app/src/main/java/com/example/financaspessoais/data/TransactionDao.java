package com.example.financaspessoais.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.financaspessoais.model.CategoryTotal;
import com.example.financaspessoais.model.MonthTotal;
import com.example.financaspessoais.model.Transaction;
import com.example.financaspessoais.util.MonthRef;

import java.util.ArrayList;
import java.util.List;

/** Operações de CRUD e consultas de relatório da tabela de transações. */
public class TransactionDao {

    private static final String T = DatabaseHelper.TABLE_TRANSACTIONS;
    private static final String C = DatabaseHelper.TABLE_CATEGORIES;

    private static final String SELECT_BASE =
            "SELECT t.id, t.descricao, t.valor_centavos, t.tipo, t.categoria_id, t.data, t.observacao, "
                    + "c.nome AS categoria_nome, c.cor AS categoria_cor "
                    + "FROM " + T + " t INNER JOIN " + C + " c ON c.id = t.categoria_id ";

    private final DatabaseHelper helper;

    public TransactionDao(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    // ---------- CREATE ----------
    public long insert(Transaction t) {
        return helper.getWritableDatabase().insertOrThrow(T, null, toValues(t));
    }

    // ---------- READ ----------
    public Transaction getById(long id) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(SELECT_BASE + "WHERE t.id = ?",
                new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /**
     * Lista as transações de um mês.
     *
     * @param type   0 = todas, ou Transaction.TIPO_RECEITA / TIPO_DESPESA
     * @param search texto a procurar na descrição ou categoria (pode ser vazio)
     */
    public List<Transaction> list(MonthRef month, int type, String search) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE t.data BETWEEN ? AND ? ");
        List<String> args = new ArrayList<>();
        args.add(month.startDate());
        args.add(month.endDate());

        if (type != 0) {
            sql.append("AND t.tipo = ? ");
            args.add(String.valueOf(type));
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (t.descricao LIKE ? OR c.nome LIKE ?) ");
            String like = "%" + search.trim() + "%";
            args.add(like);
            args.add(like);
        }
        sql.append("ORDER BY t.data DESC, t.id DESC");

        List<Transaction> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    /** @return [0] = total de receitas, [1] = total de despesas do mês (em centavos) */
    public long[] getTotals(MonthRef month) {
        long[] totals = new long[2];
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT tipo, SUM(valor_centavos) FROM " + T + " WHERE data BETWEEN ? AND ? GROUP BY tipo",
                new String[]{month.startDate(), month.endDate()})) {
            while (c.moveToNext()) {
                if (c.getInt(0) == Transaction.TIPO_RECEITA) {
                    totals[0] = c.getLong(1);
                } else {
                    totals[1] = c.getLong(1);
                }
            }
        }
        return totals;
    }

    /** Saldo acumulado de todas as transações até o fim do mês informado. */
    public long getAccumulatedBalance(MonthRef month) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(CASE WHEN tipo = ? THEN valor_centavos ELSE -valor_centavos END), 0) "
                        + "FROM " + T + " WHERE data <= ?",
                new String[]{String.valueOf(Transaction.TIPO_RECEITA), month.endDate()})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        }
    }

    /** Despesas do mês agrupadas por categoria, da maior para a menor. */
    public List<CategoryTotal> getExpensesByCategory(MonthRef month) {
        List<CategoryTotal> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT c.nome, c.cor, SUM(t.valor_centavos) AS total "
                        + "FROM " + T + " t INNER JOIN " + C + " c ON c.id = t.categoria_id "
                        + "WHERE t.tipo = ? AND t.data BETWEEN ? AND ? "
                        + "GROUP BY c.id ORDER BY total DESC",
                new String[]{String.valueOf(Transaction.TIPO_DESPESA), month.startDate(), month.endDate()})) {
            while (c.moveToNext()) {
                list.add(new CategoryTotal(c.getString(0), c.getInt(1), c.getLong(2)));
            }
        }
        return list;
    }

    /** Totais dos últimos {@code count} meses, terminando em {@code end} (ordem cronológica). */
    public List<MonthTotal> getLastMonths(MonthRef end, int count) {
        List<MonthTotal> list = new ArrayList<>();
        for (int i = count - 1; i >= 0; i--) {
            MonthRef ref = end.minus(i);
            long[] totals = getTotals(ref);
            list.add(new MonthTotal(ref, totals[0], totals[1]));
        }
        return list;
    }

    // ---------- UPDATE ----------
    public int update(Transaction t) {
        return helper.getWritableDatabase().update(T, toValues(t), "id = ?",
                new String[]{String.valueOf(t.getId())});
    }

    // ---------- DELETE ----------
    public int delete(long id) {
        return helper.getWritableDatabase().delete(T, "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteAll() {
        return helper.getWritableDatabase().delete(T, null, null);
    }

    private ContentValues toValues(Transaction t) {
        ContentValues v = new ContentValues();
        v.put("descricao", t.getDescription());
        v.put("valor_centavos", t.getAmountCents());
        v.put("tipo", t.getType());
        v.put("categoria_id", t.getCategoryId());
        v.put("data", t.getDate());
        v.put("observacao", t.getNote());
        return v;
    }

    private Transaction fromCursor(Cursor c) {
        Transaction t = new Transaction();
        t.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        t.setDescription(c.getString(c.getColumnIndexOrThrow("descricao")));
        t.setAmountCents(c.getLong(c.getColumnIndexOrThrow("valor_centavos")));
        t.setType(c.getInt(c.getColumnIndexOrThrow("tipo")));
        t.setCategoryId(c.getLong(c.getColumnIndexOrThrow("categoria_id")));
        t.setDate(c.getString(c.getColumnIndexOrThrow("data")));
        t.setNote(c.getString(c.getColumnIndexOrThrow("observacao")));
        t.setCategoryName(c.getString(c.getColumnIndexOrThrow("categoria_nome")));
        t.setCategoryColor(c.getInt(c.getColumnIndexOrThrow("categoria_cor")));
        return t;
    }
}
