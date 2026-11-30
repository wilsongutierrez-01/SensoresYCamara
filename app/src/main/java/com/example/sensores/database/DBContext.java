package com.example.sensores.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBContext extends SQLiteOpenHelper {
    private static final String DB_NAME = "foto.db";
    private static final int DB_VERSION = 1;
    private static DBContext instance;

    public static synchronized DBContext getInstance(Context context)
    {
        if(instance == null)
        {
            instance = new DBContext(context.getApplicationContext());
        }
        return instance;
    }

    private DBContext (Context context)
    {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String createTable =
                "CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "luz TEXT NOT NULL, " +
                "fecha TEXT NOT NULL," +
                "hora TEXT NOT NULL" +
                ")";
        sqLiteDatabase.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
