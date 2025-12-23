package com.example.kvalik1

import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kvalik1.databinding.ActivityMainBinding
import com.example.kvalik1.databinding.DialogEditNoteBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NotesAdapter

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                saveBackgroundUri(it.toString())
                loadBackground(it.toString())
            } catch (e: Exception) {
                saveBackgroundUri(it.toString())
                loadBackground(it.toString())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupRecyclerView()
            setupListeners()
            observeViewModel()
            loadSavedBackground()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка запуска: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView() {
        adapter = NotesAdapter(
            onNoteClick = { note -> showEditDialog(note) },
            onNoteLongClick = { note -> showDeleteConfirmation(note) }
        )
        binding.rvNotes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupListeners() {
        binding.fabAdd.setOnClickListener {
            showEditDialog(null)
        }
    }

    private fun observeViewModel() {
        viewModel.allNotes.observe(this) { notes ->
            adapter.submitList(notes)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_change_bg -> {
                pickImageLauncher.launch("image/*")
                true
            }
            R.id.action_reset_bg -> {
                saveBackgroundUri(null)
                loadBackground(null)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveBackgroundUri(uriString: String?) {
        getSharedPreferences("prefs", MODE_PRIVATE).edit()
            .putString("bg_uri", uriString)
            .apply()
    }

    private fun loadSavedBackground() {
        val uriString = getSharedPreferences("prefs", MODE_PRIVATE).getString("bg_uri", null)
        loadBackground(uriString)
    }

    private fun isDarkMode(): Boolean {
        val nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }

    private fun loadBackground(uriString: String?) {
        val isDark = isDarkMode()
        
        if (uriString == null) {
            binding.ivBackground.visibility = View.GONE
            binding.defaultBackground.visibility = View.VISIBLE
            binding.dimOverlay.visibility = View.GONE
            
            if (isDark) {
                binding.titleContainer.visibility = View.VISIBLE
                binding.toolbarDefault.visibility = View.GONE
                setSupportActionBar(binding.toolbar)
            } else {
                binding.titleContainer.visibility = View.GONE
                binding.toolbarDefault.visibility = View.VISIBLE
                setSupportActionBar(binding.toolbarDefault)
            }
        } else {
            try {
                binding.ivBackground.setImageURI(Uri.parse(uriString))
                binding.ivBackground.visibility = View.VISIBLE
                binding.defaultBackground.visibility = View.GONE
                binding.dimOverlay.visibility = View.VISIBLE
                
                binding.titleContainer.visibility = View.VISIBLE
                binding.toolbarDefault.visibility = View.GONE
                setSupportActionBar(binding.toolbar)
            } catch (e: Exception) {
                loadBackground(null)
            }
        }
    }

    private fun showEditDialog(note: Note?) {
        val dialogBinding = DialogEditNoteBinding.inflate(LayoutInflater.from(this))
        val isEdit = note != null

        if (isEdit) {
            dialogBinding.etTitle.setText(note.title)
            dialogBinding.etContent.setText(note.content)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (isEdit) "Редактировать заметку" else "Новая заметка")
            .setView(dialogBinding.root)
            .setPositiveButton("Сохранить") { _, _ ->
                val title = dialogBinding.etTitle.text.toString()
                val content = dialogBinding.etContent.text.toString()

                if (title.isNotBlank() || content.isNotBlank()) {
                    if (isEdit) {
                        viewModel.update(note!!.copy(title = title, content = content, timestamp = System.currentTimeMillis()))
                    } else {
                        viewModel.insert(Note(title = title, content = content))
                    }
                } else {
                    Toast.makeText(this, "Заметка не может быть пустой", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteConfirmation(note: Note) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Удалить заметку?")
            .setMessage("Вы уверены, что хотите удалить эту заметку?")
            .setPositiveButton("Удалить") { _, _ ->
                viewModel.delete(note)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
