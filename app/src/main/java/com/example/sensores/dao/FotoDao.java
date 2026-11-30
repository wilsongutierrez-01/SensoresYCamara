package com.example.sensores.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.sensores.database.DBContext;
import com.example.sensores.model.Foto;

public class FotoDao {
    private final DBContext ctx;

    public FotoDao(Context context)
    {
        this.ctx = DBContext.getInstance(context);
        SQLiteDatabase db = ctx.getWritableDatabase();
        Log.d("DATABASE", "Ruta: " + db.getPath());
    }


    public void Insert(Foto foto)
    {
        SQLiteDatabase db = ctx.getReadableDatabase();
        ContentValues values = buildContentValues(foto);
        db.insertOrThrow("users", null, values);
    }

    private ContentValues buildContentValues(Foto foto) {
        ContentValues values = new ContentValues();
        values.put("nombre", foto.getNombre());
        values.put("fecha", foto.getFecha());
        values.put("hora", foto.getHora());
        values.put("luz", foto.getLuz());
        return values;
    }
}
