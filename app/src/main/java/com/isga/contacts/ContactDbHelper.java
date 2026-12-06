package com.isga.contacts;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class ContactDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "contacts.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "contacts";
    private static final String COL_ID = "id";
    private static final String COL_NOM = "nom";
    private static final String COL_PRENOM = "prenom";
    private static final String COL_TEL = "telephone";

    public ContactDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOM + " TEXT NOT NULL, "
                + COL_PRENOM + " TEXT NOT NULL, "
                + COL_TEL + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // ---------- CREATE ----------
    public long insert(Contact c) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE, null, toValues(c));
    }

    // ---------- READ (liste) ----------
    public List<Contact> getAll() {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cur = db.query(TABLE, null, null, null, null, null,
                COL_NOM + " COLLATE NOCASE ASC, " + COL_PRENOM + " COLLATE NOCASE ASC");
        try {
            while (cur.moveToNext()) {
                list.add(fromCursor(cur));
            }
        } finally {
            cur.close();
        }
        return list;
    }

    // ---------- SEARCH (nom, prénom ou téléphone) ----------
    public List<Contact> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAll();
        }
        String q = query.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        String like = "%" + q + "%";

        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cur = db.query(TABLE, null,
                COL_NOM + " LIKE ? ESCAPE '\\' OR "
                        + COL_PRENOM + " LIKE ? ESCAPE '\\' OR "
                        + COL_TEL + " LIKE ? ESCAPE '\\'",
                new String[]{like, like, like}, null, null,
                COL_NOM + " COLLATE NOCASE ASC, " + COL_PRENOM + " COLLATE NOCASE ASC");
        try {
            while (cur.moveToNext()) {
                list.add(fromCursor(cur));
            }
        } finally {
            cur.close();
        }
        return list;
    }

    // ---------- READ (un seul) ----------
    public Contact getById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cur = db.query(TABLE, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (cur.moveToFirst()) {
                return fromCursor(cur);
            }
        } finally {
            cur.close();
        }
        return null;
    }

    // ---------- UPDATE ----------
    public int update(Contact c) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE, toValues(c), COL_ID + "=?",
                new String[]{String.valueOf(c.getId())});
    }

    // ---------- DELETE ----------
    public int delete(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ---------- utilitaires ----------
    private ContentValues toValues(Contact c) {
        ContentValues v = new ContentValues();
        v.put(COL_NOM, c.getNom());
        v.put(COL_PRENOM, c.getPrenom());
        v.put(COL_TEL, c.getTelephone());
        return v;
    }

    private Contact fromCursor(Cursor cur) {
        return new Contact(
                cur.getLong(cur.getColumnIndexOrThrow(COL_ID)),
                cur.getString(cur.getColumnIndexOrThrow(COL_NOM)),
                cur.getString(cur.getColumnIndexOrThrow(COL_PRENOM)),
                cur.getString(cur.getColumnIndexOrThrow(COL_TEL)));
    }
}
