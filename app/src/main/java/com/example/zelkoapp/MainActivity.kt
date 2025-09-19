package com.example.zelkoapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {
    private val TAG = "MainActivity"

    private lateinit var editTextPeso: EditText
    private lateinit var editTextAltura: EditText
    private lateinit var buttonCalcular: Button
    private lateinit var textViewResultado: TextView
    private lateinit var buttonHistorial: Button
    private lateinit var buttonCerrarSesion: Button
    private lateinit var textViewUsuario: TextView

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var auth: FirebaseAuth
    private var nombreUsuario: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextPeso = findViewById(R.id.editTextPeso)
        editTextAltura = findViewById(R.id.editTextAltura)
        buttonCalcular = findViewById(R.id.buttonCalcular)
        textViewResultado = findViewById(R.id.textViewResultado)
        buttonHistorial = findViewById(R.id.buttonHistorial)
        buttonCerrarSesion = findViewById(R.id.buttonCambiarUsuario)
        textViewUsuario = findViewById(R.id.textViewUsuario)

        dbHelper = DatabaseHelper(this)
        auth = FirebaseAuth.getInstance()

        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        nombreUsuario = user.email
        textViewUsuario.text = getString(R.string.usuario_label, nombreUsuario)

        buttonCalcular.setOnClickListener {
            try {
                val peso = editTextPeso.text.toString().toDoubleOrNull()
                val altura = editTextAltura.text.toString().toDoubleOrNull()

                if (peso == null || altura == null || altura <= 0.0 || nombreUsuario.isNullOrEmpty()) {
                    Toast.makeText(
                        this,
                        getString(R.string.error_valores_invalidos),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val imc = peso / (altura * altura)
                val categoria = obtenerCategoriaIMC(imc)
                val resultadoTexto = "IMC: %.2f - %s".format(imc, categoria)
                textViewResultado.text = resultadoTexto

                // ✅ Guardar en la base de datos sin pasar la fecha
                dbHelper.insertarIMC(nombreUsuario!!, peso, altura, imc, categoria)

                Toast.makeText(
                    this,
                    getString(R.string.imc_guardado, nombreUsuario),
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Log.e(TAG, "Error calculando IMC", e)
                Toast.makeText(this, getString(R.string.error_interno), Toast.LENGTH_SHORT).show()
            }
        }

        buttonHistorial.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            intent.putExtra("nombreUsuario", nombreUsuario)
            startActivity(intent)
        }

        buttonCerrarSesion.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun obtenerCategoriaIMC(imc: Double): String {
        return when {
            imc < 18.5 -> "Delgado"
            imc < 25.0 -> "Normal"
            imc < 30.0 -> "Sobrepeso"
            else -> "Obesidad"
        }
    }
}
