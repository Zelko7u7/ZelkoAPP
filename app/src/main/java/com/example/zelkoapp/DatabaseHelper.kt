package com.example.zelkoapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "imc_app.db"
        private const val DATABASE_VERSION = 3

        // Tabla usuarios
        private const val TABLE_USUARIOS = "usuarios"
        private const val COL_USER_ID = "id"
        private const val COL_USER_NOMBRE = "nombre"

        // Tabla historial
        private const val TABLE_HISTORIAL = "historial"
        private const val COL_HIST_ID = "id"
        private const val COL_HIST_USER = "usuario_id"
        private const val COL_HIST_FECHA = "fecha"
        private const val COL_HIST_PESO = "peso"
        private const val COL_HIST_ALTURA = "altura"
        private const val COL_HIST_IMC = "imc"
        private const val COL_HIST_CATEGORIA = "categoria"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsuarios = """
            CREATE TABLE $TABLE_USUARIOS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_NOMBRE TEXT UNIQUE
            )
        """.trimIndent()

        val createHistorial = """
            CREATE TABLE $TABLE_HISTORIAL (
                $COL_HIST_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HIST_USER INTEGER,
                $COL_HIST_FECHA TEXT,
                $COL_HIST_PESO REAL,
                $COL_HIST_ALTURA REAL,
                $COL_HIST_IMC REAL,
                $COL_HIST_CATEGORIA TEXT,
                FOREIGN KEY($COL_HIST_USER) REFERENCES $TABLE_USUARIOS($COL_USER_ID)
            )
        """.trimIndent()

        db.execSQL(createUsuarios)
        db.execSQL(createHistorial)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORIAL")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        onCreate(db)
    }

    fun insertarUsuario(nombre: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_NOMBRE, nombre)
        }
        val id = db.insertWithOnConflict(
            TABLE_USUARIOS, null, values,
            SQLiteDatabase.CONFLICT_IGNORE
        )
        db.close()
        return id
    }

    fun obtenerUsuarioId(nombre: String): Int? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USUARIOS,
            arrayOf(COL_USER_ID),
            "$COL_USER_NOMBRE = ?",
            arrayOf(nombre),
            null, null, null
        )
        var id: Int? = null
        if (cursor.moveToFirst()) {
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))
        }
        cursor.close()
        db.close()
        return id
    }

    fun insertarIMC(
        nombreUsuario: String,
        peso: Double,
        altura: Double,
        imc: Double,
        categoria: String
    ) {
        val userId = obtenerUsuarioId(nombreUsuario) ?: insertarUsuario(nombreUsuario).toInt()
        val db = writableDatabase

        // Fecha actual dinámica
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val fecha = sdf.format(Date())

        val values = ContentValues().apply {
            put(COL_HIST_USER, userId)
            put(COL_HIST_FECHA, fecha)
            put(COL_HIST_PESO, peso)
            put(COL_HIST_ALTURA, altura)
            put(COL_HIST_IMC, imc)
            put(COL_HIST_CATEGORIA, categoria)
        }
        db.insert(TABLE_HISTORIAL, null, values)
        db.close()
    }

    fun obtenerHistorial(nombreUsuario: String): List<String> {
        val lista = mutableListOf<String>()
        val userId = obtenerUsuarioId(nombreUsuario) ?: return lista

        val db = readableDatabase
        val cursor = db.query(
            TABLE_HISTORIAL,
            arrayOf(COL_HIST_FECHA, COL_HIST_PESO, COL_HIST_ALTURA, COL_HIST_IMC, COL_HIST_CATEGORIA),
            "$COL_HIST_USER = ?",
            arrayOf(userId.toString()),
            null, null,
            "$COL_HIST_FECHA DESC"
        )

        while (cursor.moveToNext()) {
            val fecha = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_FECHA))
            val peso = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HIST_PESO))
            val altura = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HIST_ALTURA))
            val imc = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HIST_IMC))
            val categoria = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_CATEGORIA))

            // Formatear fecha a dd/MM/yyyy HH:mm
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val fechaFormateada = try {
                outputFormat.format(inputFormat.parse(fecha)!!)
            } catch (e: Exception) {
                fecha
            }

            lista.add("$fechaFormateada | Peso: %.1f kg | Altura: %.2f m | IMC: %.2f ($categoria)"
                .format(peso, altura, imc, categoria))
        }

        cursor.close()
        db.close()
        return lista
    }
}
