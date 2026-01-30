package com.example.presentation.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.presentation.R

class ItemAdapter : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    private val items = mutableListOf<String>()
    private var avatarRes: Int? = null

    fun submitList(list: List<String>, avatar: Int?) {
        items.clear()
        items.addAll(list)
        avatarRes = avatar
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_avatar, parent, false)
        return ItemViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(items[position], avatarRes)
    }

    inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val avatar: ImageView = itemView.findViewById(R.id.avatarImageView)
        private val title: TextView = itemView.findViewById(R.id.itemTitleTextView)
        private val subtitle: TextView = itemView.findViewById(R.id.itemSubtitleTextView)

        fun bind(item: String, avatarRes: Int?) {
            title.text = item
            subtitle.text = "Subtitle for $item"
            if (avatarRes != null) {
                avatar.setImageResource(avatarRes)
            } else {
                avatar.setImageDrawable(null)
            }
        }
    }
}
