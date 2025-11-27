package com.example.thusa_final

import android.widget.ArrayAdapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnnouncementAdapter(private val list: List<Announcement>) :
    RecyclerView.Adapter<AnnouncementAdapter.AnnouncementViewHolder>() {

    inner class AnnouncementViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val spCategory: Spinner = view.findViewById(R.id.spCategory)
        val tvDetail: TextView = view.findViewById(R.id.tvDetail)
        val tvOrganiser: TextView = view.findViewById(R.id.tvOrganiser)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        AnnouncementViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_announcement, parent, false))

    override fun onBindViewHolder(holder: AnnouncementViewHolder, position: Int) {
        val a = list[position]

        // Get the adapter from the spinner
        val adapter = holder.spCategory.adapter as? ArrayAdapter<String>
        if (adapter != null) {
            // Find the position of the category in the adapter
            val spinnerPosition = adapter.getPosition(a.category)
            holder.spCategory.setSelection(spinnerPosition)
        }
        holder.tvDetail.text = a.detail
        holder.tvOrganiser.text = a.organiser
        holder.tvTime.text = "${a.username} • ${
            SimpleDateFormat(
                "MMM d, HH:mm",
                Locale.getDefault()
            ).format(Date(a.timestamp))}"
    }

    override fun getItemCount() = list.size
}
