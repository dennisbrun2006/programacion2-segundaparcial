package com.uninorte.clienteapp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LogDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        // tabla de logs
        db.execSQL(
            """
            CREATE TABLE $TABLE_LOGS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CI TEXT NOT NULL,
                $COL_TIPO TEXT NOT NULL,
                $COL_CANTIDAD INTEGER,
                $COL_FECHA TEXT NOT NULL,
                $COL_ESTADO TEXT NOT NULL,
                $COL_DETALLE TEXT
            );
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LOGS")
        onCreate(db)
    }

    companion object {
        const val DATABASE_NAME = "clienteapp.db"
        const val DATABASE_VERSION = 1

        const val TABLE_LOGS = "logs_envio"
        const val COL_ID = "id"
        const val COL_CI = "ci"
        const val COL_TIPO = "tipo_envio"         // "fotos" o "zip"
        const val COL_CANTIDAD = "cantidad_archivos"
        const val COL_FECHA = "fecha_hora"
        const val COL_ESTADO = "estado"           // "OK" o "ERROR"
        const val COL_DETALLE = "detalle"
    }
}
