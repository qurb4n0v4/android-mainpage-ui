package com.example.presentation.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.presentation.R

class BannerAdapter : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    private val items = mutableListOf<Int>()

    fun submitList(list: List<Int>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner, parent, false)
        return BannerViewHolder(view)
    }

    override fun getItemCount(): Int {
        return if (items.isEmpty()) 0 else Int.MAX_VALUE
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        if (items.isEmpty()) return
        val actualPosition = position % items.size
        holder.bind(items[actualPosition])
    }

    inner class BannerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.bannerImageView)

        fun bind(imageRes: Int) {
            imageView.setImageResource(imageRes)
        }
    }
}