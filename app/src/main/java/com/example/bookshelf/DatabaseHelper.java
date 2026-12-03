
package com.example.bookshelf;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_TABLE = "CREATE TABLE books (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "author TEXT NOT NULL, " +
                "year_published INTEGER NOT NULL, " +
                "available INTEGER NOT NULL)";

        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS books");
        onCreate(db);
    }

    public boolean addBook(String title, String author,
                           int year, boolean available) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("year_published", year);
        values.put("available", available ? 1 : 0);

        long result = db.insert("books", null, values);

        return result != -1;
    }

    public Cursor getAllBooks() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery("SELECT * FROM books", null);
    }

    public boolean updateBook(int id, String title,
                              String author, int year,
                              boolean available) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("year_published", year);
        values.put("available", available ? 1 : 0);

        int result = db.update(
                "books",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public boolean deleteBook(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "books",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public Cursor searchBooks(String searchTerm) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM books WHERE title LIKE ?",
                new String[]{"%" + searchTerm + "%"}
        );
    }

    public int getBookCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM books", null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

}

