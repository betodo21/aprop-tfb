package com.aprop.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.network.dto.NetReserva

class ReservaUsuarioAdapter(
    private val onPuntuarClick: (NetReserva) -> Unit
) : RecyclerView.Adapter<ReservaUsuarioAdapter.VH>() {

    private val items = mutableListOf<NetReserva>()

    fun submit(list: List<NetReserva>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reserva_usuario, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val title: TextView = itemView.findViewById(R.id.txtReservaUsuTitulo)
        private val detail1: TextView = itemView.findViewById(R.id.txtReservaUsuDetalle1)
        private val detail2: TextView = itemView.findViewById(R.id.txtReservaUsuDetalle2)
        private val btnPuntuar: Button = itemView.findViewById(R.id.btnPuntuarReserva)

        fun bind(item: NetReserva) {
            val fechaHora = item.fecha_hora ?: ""
            val (fecha, hora) = if (fechaHora.contains(" ")) {
                val parts = fechaHora.split(" ")
                Pair(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "")
            } else {
                Pair(fechaHora, "")
            }

            val profesionalEmail = item.professional_email ?: "-"
            val status = item.status?.ifBlank { "pendiente" } ?: "pendiente"

            title.text = "Reserva #${item.id ?: 0} - $status"
            detail1.text = "Profesional: $profesionalEmail"
            detail2.text = "Fecha: $fecha  Hora: $hora"


            btnPuntuar.visibility = View.VISIBLE
            btnPuntuar.setOnClickListener {
                onPuntuarClick(item)
            }
        }
    }
}
