package com.student.smartexpense.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** SQLite storage. Every query is filtered by user so accounts stay separate. */
public class ExpenseDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "expenses.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "expenses";

    public ExpenseDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id TEXT NOT NULL,"
                + "title TEXT NOT NULL,"
                + "amount_minor INTEGER NOT NULL CHECK (amount_minor > 0),"
                + "category TEXT NOT NULL,"
                + "date INTEGER NOT NULL,"
                + "note TEXT,"
                + "receipt_path TEXT)");
        db.execSQL("CREATE INDEX idx_user_date ON " + TABLE + " (user_id, date)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the first schema. Add ALTER TABLE migrations here later.
    }

    /** Inserts when id is 0, otherwise updates. */
    public void save(String userId, Expense e) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("title", e.title);
        v.put("amount_minor", e.amountMinor);
        v.put("category", e.category);
        v.put("date", e.date);
        v.put("note", e.note);
        v.put("receipt_path", e.receiptPath);
        SQLiteDatabase db = getWritableDatabase();
        if (e.id == 0) {
            e.id = db.insertOrThrow(TABLE, null, v);
        } else {
            db.update(TABLE, v, "id = ? AND user_id = ?",
                    new String[]{String.valueOf(e.id), userId});
        }
    }

    public void delete(String userId, long id) {
        getWritableDatabase().delete(TABLE, "id = ? AND user_id = ?",
                new String[]{String.valueOf(id), userId});
    }

    public Expense find(String userId, long id) {
        List<Expense> list = query("user_id = ? AND id = ?",
                new String[]{userId, String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Expense> all(String userId) {
        return query("user_id = ?", new String[]{userId});
    }

    /** Total spent in [from, to). */
    public long total(String userId, long from, long to) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount_minor), 0) FROM " + TABLE
                        + " WHERE user_id = ? AND date >= ? AND date < ?",
                new String[]{userId, String.valueOf(from), String.valueOf(to)})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        }
    }

    /** Category totals in [from, to), biggest first. */
    public Map<String, Long> totalsByCategory(String userId, long from, long to) {
        Map<String, Long> result = new LinkedHashMap<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT category, SUM(amount_minor) AS total FROM " + TABLE
                        + " WHERE user_id = ? AND date >= ? AND date < ?"
                        + " GROUP BY category ORDER BY total DESC",
                new String[]{userId, String.valueOf(from), String.valueOf(to)})) {
            while (c.moveToNext()) {
                result.put(c.getString(0), c.getLong(1));
            }
        }
        return result;
    }

    private List<Expense> query(String where, String[] args) {
        List<Expense> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, where, args,
                null, null, "date DESC, id DESC")) {
            while (c.moveToNext()) {
                Expense e = new Expense();
                e.id = c.getLong(c.getColumnIndexOrThrow("id"));
                e.title = c.getString(c.getColumnIndexOrThrow("title"));
                e.amountMinor = c.getLong(c.getColumnIndexOrThrow("amount_minor"));
                e.category = c.getString(c.getColumnIndexOrThrow("category"));
                e.date = c.getLong(c.getColumnIndexOrThrow("date"));
                e.note = c.getString(c.getColumnIndexOrThrow("note"));
                e.receiptPath = c.getString(c.getColumnIndexOrThrow("receipt_path"));
                list.add(e);
            }
        }
        return list;
    }
}
