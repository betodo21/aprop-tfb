package com.aprop.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.network.dto.NetRubro

class RubroAdapter(
    private val onClick: (NetRubro) -> Unit
) : RecyclerView.Adapter<RubroAdapter.VH>() {

    private val items = mutableListOf<NetRubro>()

    fun submit(list: List<NetRubro>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_rubro, parent, false)
        return VH(v, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class VH(itemView: View, private val onClick: (NetRubro) -> Unit) :
        RecyclerView.ViewHolder(itemView) {
        private val txt: TextView = itemView.findViewById(R.id.txtName)
        private var current: NetRubro? = null

        init {
            itemView.setOnClickListener { current?.let(onClick) }
        }

        fun bind(item: NetRubro) {
            current = item
            txt.text = item.name
        }
    }
}
