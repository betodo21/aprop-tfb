package com.aprop.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.network.dto.NetProfessional

class ProfessionalAdapter(
    private val onClick: (NetProfessional) -> Unit
) : RecyclerView.Adapter<ProfessionalAdapter.VH>() {

    private val items = mutableListOf<NetProfessional>()
    private val distanceMap = mutableMapOf<Int, Double>() //  distancia en km

    fun submit(list: List<NetProfessional>, distancesKm: Map<Int, Double>? = null) {
        items.clear()
        items.addAll(list)

        distanceMap.clear()
        if (distancesKm != null) {
            distanceMap.putAll(distancesKm)
        }

        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_profesional, parent, false)
        return VH(view, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val distance = distanceMap[item.id]
        holder.bind(item, distance)
    }

    override fun getItemCount(): Int = items.size

    class VH(
        itemView: View,
        private val onClick: (NetProfessional) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val name: TextView = itemView.findViewById(R.id.txtName)
        private val email: TextView = itemView.findViewById(R.id.txtEmail)
        private val phone: TextView = itemView.findViewById(R.id.txtPhone)
        private val distance: TextView = itemView.findViewById(R.id.txtDistance)

        private var current: NetProfessional? = null

        init {
            itemView.setOnClickListener { current?.let(onClick) }
        }

        fun bind(item: NetProfessional, distanceKm: Double?) {
            current = item
            name.text = item.name ?: "Profesional #${item.id}"
            email.text = item.email ?: "—"
            phone.text = item.phone ?: "—"

            distance.text = if (distanceKm != null) {
                String.format("A %.1f km de vos", distanceKm)
            } else {
                "Distancia no disponible"
            }
        }
    }
}
