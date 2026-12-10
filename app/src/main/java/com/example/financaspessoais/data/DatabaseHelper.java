package com.example.financaspessoais.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;

import com.example.financaspessoais.model.Transaction;

/**
 * Cria e gerencia o banco de dados SQLite local do aplicativo.
 * Tabelas: categorias e transacoes (relacionadas por chave estrangeira).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "financas.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_CATEGORIES = "categorias";
    public static final String TABLE_TRANSACTIONS = "transacoes";

    private static DatabaseHelper instance;

    /** Singleton: uma única conexão compartilhada por todo o app. */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Garante a integridade referencial (não permite excluir categoria em uso)
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "tipo INTEGER NOT NULL, "
                + "cor INTEGER NOT NULL, "
                + "UNIQUE(nome, tipo))");

        db.execSQL("CREATE TABLE " + TABLE_TRANSACTIONS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "descricao TEXT NOT NULL, "
                + "valor_centavos INTEGER NOT NULL CHECK (valor_centavos > 0), "
                + "tipo INTEGER NOT NULL, "
                + "categoria_id INTEGER NOT NULL REFERENCES " + TABLE_CATEGORIES + "(id) ON DELETE RESTRICT, "
                + "data TEXT NOT NULL, "
                + "observacao TEXT)");

        db.execSQL("CREATE INDEX idx_transacoes_data ON " + TABLE_TRANSACTIONS + "(data)");

        seedCategories(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        onCreate(db);
    }

    /** Categorias padrão criadas na primeira execução. */
    private void seedCategories(SQLiteDatabase db) {
        int r = Transaction.TIPO_RECEITA;
        int d = Transaction.TIPO_DESPESA;

        insertCategory(db, "Salário", r, "#2E7D32");
        insertCategory(db, "Freelance", r, "#00897B");
        insertCategory(db, "Investimentos", r, "#1565C0");
        insertCategory(db, "Outras receitas", r, "#6D4C41");

        insertCategory(db, "Alimentação", d, "#E53935");
        insertCategory(db, "Moradia", d, "#8E24AA");
        insertCategory(db, "Transporte", d, "#FB8C00");
        insertCategory(db, "Saúde", d, "#D81B60");
        insertCategory(db, "Lazer", d, "#3949AB");
        insertCategory(db, "Educação", d, "#00ACC1");
        insertCategory(db, "Contas", d, "#F4511E");
        insertCategory(db, "Outras despesas", d, "#757575");
    }

    private void insertCategory(SQLiteDatabase db, String name, int type, String color) {
        ContentValues values = new ContentValues();
        values.put("nome", name);
        values.put("tipo", type);
        values.put("cor", Color.parseColor(color));
        db.insert(TABLE_CATEGORIES, null, values);
    }
}
