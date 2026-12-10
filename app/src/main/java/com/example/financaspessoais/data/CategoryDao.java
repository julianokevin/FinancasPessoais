package com.example.financaspessoais.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.financaspessoais.model.Category;

import java.util.ArrayList;
import java.util.List;

/** Operações de CRUD da tabela de categorias. */
public class CategoryDao {

    private static final String SELECT_WITH_USAGE =
            "SELECT c.id, c.nome, c.tipo, c.cor, "
                    + "(SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " t WHERE t.categoria_id = c.id) AS uso "
                    + "FROM " + DatabaseHelper.TABLE_CATEGORIES + " c ";

    private final DatabaseHelper helper;

    public CategoryDao(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    // ---------- CREATE ----------
    public long insert(Category category) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insertOrThrow(DatabaseHelper.TABLE_CATEGORIES, null, toValues(category));
    }

    // ---------- READ ----------
    public List<Category> getByType(int type) {
        SQLiteDatabase db = helper.getReadableDatabase();
        List<Category> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(SELECT_WITH_USAGE + "WHERE c.tipo = ? ORDER BY c.nome COLLATE NOCASE",
                new String[]{String.valueOf(type)})) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    public Category getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(SELECT_WITH_USAGE + "WHERE c.id = ?",
                new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public Category findByName(String name, int type) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(SELECT_WITH_USAGE + "WHERE c.nome = ? COLLATE NOCASE AND c.tipo = ?",
                new String[]{name, String.valueOf(type)})) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /** Verifica se já existe categoria com o mesmo nome e tipo (ignorando a que está sendo editada). */
    public boolean nameExists(String name, int type, long excludeId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_CATEGORIES
                        + " WHERE nome = ? COLLATE NOCASE AND tipo = ? AND id <> ?",
                new String[]{name, String.valueOf(type), String.valueOf(excludeId)})) {
            return c.moveToFirst() && c.getInt(0) > 0;
        }
    }

    // ---------- UPDATE ----------
    public int update(Category category) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(DatabaseHelper.TABLE_CATEGORIES, toValues(category), "id = ?",
                new String[]{String.valueOf(category.getId())});
    }

    // ---------- DELETE ----------
    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_CATEGORIES, "id = ?", new String[]{String.valueOf(id)});
    }

    private ContentValues toValues(Category category) {
        ContentValues values = new ContentValues();
        values.put("nome", category.getName());
        values.put("tipo", category.getType());
        values.put("cor", category.getColor());
        return values;
    }

    private Category fromCursor(Cursor c) {
        Category category = new Category(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("nome")),
                c.getInt(c.getColumnIndexOrThrow("tipo")),
                c.getInt(c.getColumnIndexOrThrow("cor")));
        category.setUsageCount(c.getInt(c.getColumnIndexOrThrow("uso")));
        return category;
    }
}
