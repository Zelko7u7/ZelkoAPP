package com.example.zelkoapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val et1: EditText = findViewById(R.id.et1)
        val et2: EditText = findViewById(R.id.et2)
        val btn1: Button = findViewById(R.id.btn1)
        val tv1: TextView = findViewById(R.id.tv1)

        btn1.setOnClickListener {
            val pesoStr = et1.text.toString()
            val alturaStr = et2.text.toString()

            if (pesoStr.isNotEmpty() && alturaStr.isNotEmpty()) {
                val peso = pesoStr.toFloatOrNull()
                val altura = alturaStr.toFloatOrNull()

                if (peso != null && altura != null && altura > 0) {
                    val imc = peso / (altura * altura)

                    val resultado = when {
                        imc < 18.5 -> "IMC: %.2f (Bajo peso)".format(imc)
                        imc < 25   -> "IMC: %.2f (Normal)".format(imc)
                        imc < 30   -> "IMC: %.2f (Sobrepeso)".format(imc)
                        imc < 35   -> "IMC: %.2f (Obesidad I)".format(imc)
                        imc < 40   -> "IMC: %.2f (Obesidad II)".format(imc)
                        else       -> "IMC: %.2f (Obesidad III)".format(imc)
                    }

                    tv1.text = resultado
                } else {
                    tv1.text = "Ingrese valores válidos (altura > 0)"
                }
            } else {
                tv1.text = "Ingrese peso y altura"
            }
        }
    }
}
