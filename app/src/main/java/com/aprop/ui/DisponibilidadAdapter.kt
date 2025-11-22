package com.aprop.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.network.dto.NetDisponibilidadItem

class DisponibilidadAdapter(
    private var items: List<NetDisponibilidadItem> = emptyList(),
    private val showActions: Boolean = true,
    private val onEdit: (NetDisponibilidadItem) -> Unit = {},
    private val onDelete: (NetDisponibilidadItem) -> Unit = {}
) : RecyclerView.Adapter<DisponibilidadAdapter.ViewHolder>() {

    fun submitList(newItems: List<NetDisponibilidadItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textDia: TextView = view.findViewById(R.id.textDia)
        val textHoras: TextView = view.findViewById(R.id.textHoras)
        val btnEditar: Button = view.findViewById(R.id.btnEditar)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_disponibilidad, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.textDia.text = item.dia ?: ""
        holder.textHoras.text = "${item.horaDesde ?: ""} - ${item.horaHasta ?: ""}"

        if (showActions) {
            holder.btnEditar.visibility = View.VISIBLE
            holder.btnEliminar.visibility = View.VISIBLE

            holder.btnEditar.setOnClickListener {
                onEdit(item)
            }
            holder.btnEliminar.setOnClickListener {
                onDelete(item)
            }
        } else {
            holder.btnEditar.visibility = View.GONE
            holder.btnEliminar.visibility = View.GONE
            holder.btnEditar.setOnClickListener(null)
            holder.btnEliminar.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int = items.size
}
