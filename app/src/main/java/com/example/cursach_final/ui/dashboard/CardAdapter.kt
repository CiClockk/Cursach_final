package com.example.cursach_final.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cursach_final.R
import java.io.File


class CardAdapter(
    private val items: List<CardItem>,
    private val onCardClick: (CardItem) -> Unit,
    private val onDeleteCardClick: (CardItem) -> Unit,
    private val onEditCardClick: (CardItem) -> Unit
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(items[position])
    }

    inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(card: CardItem) {
            itemView.findViewById<TextView>(R.id.card_title).text = card.title

            val imageView = itemView.findViewById<ImageView>(R.id.card_image)
            Glide.with(itemView.context)
                .load(card.imagePaths.firstOrNull()?.let { File(it) })
                .placeholder(R.drawable.plant_1)
                .into(imageView)

            itemView.setOnClickListener {
                onCardClick(card)
            }

            itemView.findViewById<ImageView>(R.id.delete_button)?.setOnClickListener {
                onDeleteCardClick(card)
            }

            itemView.findViewById<ImageView>(R.id.edit_button)?.setOnClickListener {
                onEditCardClick(card)
            }
        }
    }
}



