package com.example.moodjournalapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MoodHistoryAdapter(
    private val moodList: MutableList<MoodEntry>,
    private val onDeleteClick: (MoodEntry, Int) -> Unit
) : RecyclerView.Adapter<MoodHistoryAdapter.MoodViewHolder>() {

    class MoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEmoji: TextView = view.findViewById(R.id.tvHistoryEmoji)
        val tvMood: TextView = view.findViewById(R.id.tvHistoryMood)
        val tvNote: TextView = view.findViewById(R.id.tvHistoryNote)
        val tvTimestamp: TextView = view.findViewById(R.id.tvHistoryTimestamp)
        val btnDelete: Button = view.findViewById(R.id.btnDeleteMood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.mood_history_item, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moodList[position]

        holder.tvEmoji.text = mood.emoji
        holder.tvMood.text = mood.mood
        holder.tvNote.text = mood.note

        // Format timestamp
        mood.timestamp?.let {
            val date = it.toDate()
            val formatter = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
            holder.tvTimestamp.text = formatter.format(date)
        } ?: run {
            holder.tvTimestamp.text = "Just now"
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(mood, holder.adapterPosition)
        }
    }

    override fun getItemCount() = moodList.size

    fun removeMood(position: Int) {
        if (position >= 0 && position < moodList.size) {
            moodList.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, moodList.size)
        }
    }
}