package id.ratware.bukucatatan.adapter

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import id.ratware.bukucatatan.R
import id.ratware.bukucatatan.model.Note
import kotlin.random.Random

class NoteAdapter(
    private val context: Context,
    private var notes: MutableList<Note>,
    private val onDelete: (Note) -> Unit, // Callback untuk menghapus catatan
    private val onItemClick: (Note) -> Unit // Callback untuk klik item
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    inner class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.titleTextView)
        val tvDate: TextView = view.findViewById(R.id.dateTextView)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.tvTitle.text = note.title
        holder.tvDate.text = note.dateModified.toString()

        // Klik pada item untuk membuka detail
        holder.itemView.setOnClickListener {
            onItemClick(note)
        }

        // Klik tombol hapus untuk mengonfirmasi penghapusan
        holder.btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Catatan")
                .setMessage("Apakah Anda yakin ingin menghapus catatan ini?")
                .setPositiveButton("Ya") { _, _ ->
                    onDelete(note) // Panggil callback untuk menghapus
                }
                .setNegativeButton("Tidak", null)
                .show()
        }
    }

    override fun getItemCount(): Int = notes.size

    fun removeNote(note: Note) {
        val position = notes.indexOf(note)
        if (position != -1) {
            notes.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun updateList(newNotes: List<Note>) {
        notes.clear()
        notes.addAll(newNotes)
        notifyDataSetChanged()
    }
}