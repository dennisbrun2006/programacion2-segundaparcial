package com.uninorte.clienteapp

import android.content.ContentValues
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogEnvio(
    val id: Long,
    val ci: String,
    val tipo: String,
    val cantidadArchivos: Int,
    val fechaHora: String,
    val estado: String,
    val detalle: String?
)

class LogRepository(context: Context) {

    private val dbHelper = LogDbHelper(context)

    fun insertarLog(
        ci: String,
        tipo: String,
        cantidadArchivos: Int,
        estado: String,
        detalle: String? = null
    ) {
        val db = dbHelper.writableDatabase

        val fechaHoraActual = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        val values = ContentValues().apply {
            put(LogDbHelper.COL_CI, ci)
            put(LogDbHelper.COL_TIPO, tipo)
            put(LogDbHelper.COL_CANTIDAD, cantidadArchivos)
            put(LogDbHelper.COL_FECHA, fechaHoraActual)
            put(LogDbHelper.COL_ESTADO, estado)
            put(LogDbHelper.COL_DETALLE, detalle)
        }

        db.insert(LogDbHelper.TABLE_LOGS, null, values)
        db.close()
    }

    fun listarLogs(): List<LogEnvio> {
        val db = dbHelper.readableDatabase
        val lista = mutableListOf<LogEnvio>()

        val cursor = db.query(
            LogDbHelper.TABLE_LOGS,
            null,
            null,
            null,
            null,
            null,
            "${LogDbHelper.COL_ID} DESC"     // más nuevos primero
        )

        cursor.use {
            while (it.moveToNext()) {
                val id = it.getLong(it.getColumnIndexOrThrow(LogDbHelper.COL_ID))
                val ci = it.getString(it.getColumnIndexOrThrow(LogDbHelper.COL_CI))
                val tipo = it.getString(it.getColumnIndexOrThrow(LogDbHelper.COL_TIPO))
                val cant = it.getInt(it.getColumnIndexOrThrow(LogDbHelper.COL_CANTIDAD))
                val fecha = it.getString(it.getColumnIndexOrThrow(LogDbHelper.COL_FECHA))
                val estado = it.getString(it.getColumnIndexOrThrow(LogDbHelper.COL_ESTADO))
                val detalle = it.getString(it.getColumnIndexOrThrow(LogDbHelper.COL_DETALLE))

                lista.add(
                    LogEnvio(
                        id = id,
                        ci = ci,
                        tipo = tipo,
                        cantidadArchivos = cant,
                        fechaHora = fecha,
                        estado = estado,
                        detalle = detalle
                    )
                )
            }
        }

        db.close()
        return lista
    }
    fun eliminarTodos() {
        val db = dbHelper.writableDatabase
        db.delete(LogDbHelper.TABLE_LOGS, null, null)
        db.close()
    }

}
