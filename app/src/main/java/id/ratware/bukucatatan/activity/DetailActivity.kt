package id.ratware.bukucatatan.activity

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import id.ratware.bukucatatan.R
import id.ratware.bukucatatan.data.AppDatabase
import id.ratware.bukucatatan.model.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class DetailActivity : AppCompatActivity() {

    private lateinit var titleEditText: TextInputEditText
    private lateinit var descriptionEditText: TextInputEditText
    private lateinit var saveButton: MaterialButton
    private lateinit var backButton: MaterialButton
    private lateinit var database: AppDatabase
    private var noteId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        titleEditText = findViewById(R.id.titleEditText)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        saveButton = findViewById(R.id.saveButton)
        backButton = findViewById(R.id.backButton)

        database = AppDatabase.getInstance(this)

        // Ambil ID catatan yang dikirim dari MainActivity
        noteId = intent.getLongExtra("note_id", 0)

        // Ambil catatan dari database
        getNote()

        // Tombol kembali ke MainActivity
        backButton.setOnClickListener {
            finish()
        }

        // Tombol simpan catatan yang sudah diedit
        saveButton.setOnClickListener {
            saveNote()
        }
    }

    private fun getNote() {
        CoroutineScope(Dispatchers.IO).launch {
            val note = database.noteDao().getNoteById(noteId)
            note?.let {
                launch(Dispatchers.Main) {
                    titleEditText.setText(it.title)
                    descriptionEditText.setText(it.description)
                }
            }
        }
    }

    private fun saveNote() {
        val updatedNote = Note(
            id = noteId,
            title = titleEditText.text.toString(),
            description = descriptionEditText.text.toString(),
            dateCreated = Date(), // Update the date
            dateModified = Date()
        )

        CoroutineScope(Dispatchers.IO).launch {
            database.noteDao().update(updatedNote)
            launch(Dispatchers.Main) {
                finish()
            }
        }
    }
}
