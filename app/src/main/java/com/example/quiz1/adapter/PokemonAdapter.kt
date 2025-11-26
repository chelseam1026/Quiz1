package com.example.quiz1.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.quiz1.R
import com.example.quiz1.Pokemon

class PokemonAdapter(private val list: ArrayList<Pokemon>) :
    RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pokemon, parent, false)
        return PokemonViewHolder(view)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val p = list[position]

        holder.txtName.text = p.name.replaceFirstChar { it.uppercase() }
        holder.txtType.text = p.type ?: "???"
        holder.txtHp.text = "HP: ${p.hp ?: 0}"

        holder.hpBar.progress = p.hp ?: 0

        Glide.with(holder.imgPokemon.context)
            .load(p.imageUrl)
            .into(holder.imgPokemon)

        holder.txtType.setBackgroundColor(getTypeColor(p.type))
    }

    override fun getItemCount(): Int = list.size

    class PokemonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPokemon: ImageView = itemView.findViewById(R.id.imgPokemon)
        val txtName: TextView = itemView.findViewById(R.id.txtName)
        val txtType: TextView = itemView.findViewById(R.id.txtType)
        val txtHp: TextView = itemView.findViewById(R.id.txtHp)
        val hpBar: ProgressBar = itemView.findViewById(R.id.hpBar)
    }

    private fun getTypeColor(type: String?): Int {
        return when (type) {
            "fire" -> Color.parseColor("#F08030")
            "water" -> Color.parseColor("#6890F0")
            "grass" -> Color.parseColor("#78C850")
            "electric" -> Color.parseColor("#F8D030")
            "rock" -> Color.parseColor("#B8A038")
            "ground" -> Color.parseColor("#E0C068")
            "psychic" -> Color.parseColor("#F85888")
            "dark" -> Color.parseColor("#705848")
            "fairy" -> Color.parseColor("#EE99AC")
            "dragon" -> Color.parseColor("#7038F8")
            "ice" -> Color.parseColor("#98D8D8")
            "bug" -> Color.parseColor("#A8B820")
            "poison" -> Color.parseColor("#A040A0")
            "ghost" -> Color.parseColor("#705898")
            "normal" -> Color.parseColor("#A8A878")
            "steel" -> Color.parseColor("#B8B8D0")
            "fighting" -> Color.parseColor("#C03028")
            else -> Color.parseColor("#666666")
        }
    }
}
