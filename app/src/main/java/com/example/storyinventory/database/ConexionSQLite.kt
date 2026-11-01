package com.example.storyinventory.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ConexionSQLite(
    context: Context?,
    name: String = "storyinventory.db",
    factory: SQLiteDatabase.CursorFactory? = null,
    version: Int = 1
) : SQLiteOpenHelper(context, name, factory, version) {

    override fun onCreate(db: SQLiteDatabase?) {
        // creacion de la tabla usuarios
        db?.execSQL("CREATE TABLE usuarios(nombre_usuario TEXT PRIMARY KEY, contrasena TEXT)")

        // usuario por defecto para pruebas
        db?.execSQL("INSERT INTO usuarios VALUES('admin', '1234')")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }
}