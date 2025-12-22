package com.example.kvalik1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.nio.charset.Charset

class MainActivity : AppCompatActivity() {

    private val fileName = "notes.txt"
    private val charset: Charset = Charsets.UTF_8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editText = findViewById<EditText>(R.id.editText)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val textView = findViewById<TextView>(R.id.textView)

        val file = File(filesDir, fileName)

        // Чтение файла при запуске
        if (file.exists()) {
            textView.text = file.readText(charset)
        }

        btnAdd.setOnClickListener {
            val note = editText.text.toString()

            if (note.isNotBlank()) {
                // Запись в файл с UTF-8
                file.appendText(note + "\n", charset)

                // Обновляем TextView без повторного чтения всего файла
                textView.append(note + "\n")

                editText.text.clear()
            }
        }
    }
}
