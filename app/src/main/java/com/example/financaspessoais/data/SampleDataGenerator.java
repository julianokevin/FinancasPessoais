package com.example.financaspessoais.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.financaspessoais.model.Category;
import com.example.financaspessoais.model.Transaction;
import com.example.financaspessoais.util.MonthRef;

import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

/**
 * Gera transações de exemplo dos últimos 6 meses.
 * Útil para demonstrar os relatórios e gráficos na apresentação.
 */
public final class SampleDataGenerator {

    private SampleDataGenerator() {
    }

    /** @return quantidade de transações criadas */
    public static int generate(Context context) {
        CategoryDao categoryDao = new CategoryDao(context);
        TransactionDao transactionDao = new TransactionDao(context);
        SQLiteDatabase db = DatabaseHelper.getInstance(context).getWritableDatabase();
        Random random = new Random();
        MonthRef current = MonthRef.current();
        int today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);

        int r = Transaction.TIPO_RECEITA;
        int d = Transaction.TIPO_DESPESA;
        int count = 0;

        db.beginTransaction();
        try {
            for (int i = 5; i >= 0; i--) {
                MonthRef m = current.minus(i);
                int maxDay = m.equals(current) ? today : 28;

                count += add(transactionDao, categoryDao, m, 5, maxDay, "Salário", r, "Salário", 450000);
                if (random.nextBoolean()) {
                    count += add(transactionDao, categoryDao, m, 18, maxDay, "Projeto de site", r, "Freelance",
                            80000 + random.nextInt(70000));
                }
                count += add(transactionDao, categoryDao, m, 25, maxDay, "Rendimento poupança", r, "Investimentos",
                        3000 + random.nextInt(4000));

                count += add(transactionDao, categoryDao, m, 10, maxDay, "Aluguel", d, "Moradia", 140000);
                count += add(transactionDao, categoryDao, m, 7, maxDay, "Supermercado", d, "Alimentação",
                        35000 + random.nextInt(25000));
                count += add(transactionDao, categoryDao, m, 21, maxDay, "Supermercado", d, "Alimentação",
                        20000 + random.nextInt(20000));
                count += add(transactionDao, categoryDao, m, 14, maxDay, "Restaurante", d, "Alimentação",
                        6000 + random.nextInt(8000));
                count += add(transactionDao, categoryDao, m, 15, maxDay, "Conta de luz", d, "Contas",
                        14000 + random.nextInt(9000));
                count += add(transactionDao, categoryDao, m, 12, maxDay, "Internet", d, "Contas", 9990);
                count += add(transactionDao, categoryDao, m, 3, maxDay, "Combustível", d, "Transporte",
                        18000 + random.nextInt(12000));
                count += add(transactionDao, categoryDao, m, 20, maxDay, "Cinema", d, "Lazer",
                        5000 + random.nextInt(10000));
                count += add(transactionDao, categoryDao, m, 8, maxDay, "Curso online", d, "Educação", 4990);
                if (random.nextBoolean()) {
                    count += add(transactionDao, categoryDao, m, 17, maxDay, "Farmácia", d, "Saúde",
                            3000 + random.nextInt(9000));
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return count;
    }

    private static int add(TransactionDao dao, CategoryDao categoryDao, MonthRef month, int day, int maxDay,
                           String description, int type, String categoryName, long cents) {
        Category category = categoryDao.findByName(categoryName, type);
        if (category == null) {
            return 0; // categoria pode ter sido renomeada/excluída pelo usuário
        }
        int safeDay = Math.max(1, Math.min(day, maxDay));
        Transaction t = new Transaction();
        t.setDescription(description);
        t.setAmountCents(cents);
        t.setType(type);
        t.setCategoryId(category.getId());
        t.setDate(String.format(Locale.US, "%04d-%02d-%02d", month.year, month.month, safeDay));
        dao.insert(t);
        return 1;
    }
}
