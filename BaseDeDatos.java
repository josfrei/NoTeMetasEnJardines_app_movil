package com.example.appmelocomoto;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class BaseDeDatos extends SQLiteOpenHelper {

    public BaseDeDatos(@Nullable Context context) {
        super(context, "backupDatos.db", null,1);
    }


    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String creaTablaDatos = "CREATE TABLE  datos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fecha TEXT, humedad TEXT,temperatura TEXT,calor TEXT,agua TEXT, grifo TEXT, email TEXT UNIQUE)";
        sqLiteDatabase.execSQL(creaTablaDatos);

        String creaTablaDatosPersonales = "CREATE TABLE  datosPersonales (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT,apellidos TEXT,dni TEXT,telefono TEXT, email TEXT UNIQUE)";
        sqLiteDatabase.execSQL(creaTablaDatosPersonales);

        String creaTablaRangos = "CREATE TABLE  rangos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, rangoHumedad TEXT,rangoTemperatura TEXT,rangoCalor TEXT,rangoAgua TEXT, rangoGrifo TEXT, email TEXT UNIQUE)";
        sqLiteDatabase.execSQL(creaTablaRangos);
    }
    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        // Sentencia de actualización
    }
}
