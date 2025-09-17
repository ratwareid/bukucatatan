package id.ratware.bukucatatan.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import id.ratware.bukucatatan.R
import id.ratware.bukucatatan.adapter.NoteAdapter
import id.ratware.bukucatatan.data.AppDatabase
import id.ratware.bukucatatan.model.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var database: AppDatabase
    private lateinit var createNoteButton: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        createNoteButton = findViewById(R.id.createNoteButton)

        // Inisialisasi database Room
        database = AppDatabase.getInstance(this)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        noteAdapter = NoteAdapter(
            this,
            mutableListOf(), // List catatan diinisialisasi kosong
            onDelete = { note ->
                deleteNote(note) // Callback untuk hapus catatan
            },
            onItemClick = { note ->
                openNoteDetail(note) // Callback untuk membuka detail catatan
            }
        )
        recyclerView.adapter = noteAdapter

        // Tombol untuk membuat catatan baru
        createNoteButton.setOnClickListener {
            createNewNote()
        }

        // Ambil data catatan dari database
        getNotes()
    }

    override fun onResume() {
        super.onResume()
        // Memanggil getNotes setiap kali MainActivity kembali ke latar depan
        getNotes()
    }

    private fun getNotes() {
        CoroutineScope(Dispatchers.IO).launch {
            val notes = database.noteDao().getAllNotes()
            launch(Dispatchers.Main) {
                noteAdapter.updateList(notes) // Panggil metode baru untuk memperbarui data
            }
        }
    }

    private fun createNewNote() {
        val newNote = Note(
            title = "New Note",
            description = "This is a new note",
            dateCreated = Date(),
            dateModified = Date()
        )

        CoroutineScope(Dispatchers.IO).launch {
            database.noteDao().insert(newNote)
            launch(Dispatchers.Main) {
                getNotes() // Refresh list after adding
            }
        }
    }

    private fun openNoteDetail(note: Note) {
        val intent = Intent(this, DetailActivity::class.java)
        intent.putExtra("note_id", note.id)
        startActivity(intent)
    }

    // Tambahkan fungsi untuk menghapus catatan
    private fun deleteNote(note: Note) {
        CoroutineScope(Dispatchers.IO).launch {
            database.noteDao().delete(note) // Hapus dari database
            launch(Dispatchers.Main) {
                noteAdapter.removeNote(note) // Hapus dari RecyclerView
            }
        }
    }
}
