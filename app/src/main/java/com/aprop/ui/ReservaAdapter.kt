package com.aprop.ui

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.network.dto.NetReserva
import com.aprop.utils.ReservaUtils

class ReservaAdapter(
    private val onCambiarEstado: (NetReserva, String) -> Unit
) : RecyclerView.Adapter<ReservaAdapter.ViewHolder>() {

    private val items = mutableListOf<NetReserva>()

    fun submit(lista: List<NetReserva>) {
        items.clear()
        items.addAll(lista)
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtFecha: TextView = view.findViewById(R.id.txtFechaHoraReservaProf)
        val txtEmail: TextView = view.findViewById(R.id.txtEmailCliente)
        val txtEstado: TextView = view.findViewById(R.id.txtEstadoReservaProf)
        val btnAceptar: Button = view.findViewById(R.id.btnAceptarReserva)
        val btnRechazar: Button = view.findViewById(R.id.btnRechazarReserva)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reserva_profesional, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val reserva = items[position]

        holder.txtFecha.text = reserva.fecha_hora ?: ""
        holder.txtEmail.text = reserva.user_email ?: ""

        // ⬇️ Usamos el helper para formatear el estado
        val estadoLegible = ReservaUtils.formatEstado(reserva.status)
        holder.txtEstado.text = "Estado: $estadoLegible"

        // Botones Aceptar / Rechazar
        holder.btnAceptar.setOnClickListener {
            if (reserva.status != "accepted") {
                onCambiarEstado(reserva, "accepted")
            }
        }

        holder.btnRechazar.setOnClickListener {
            if (reserva.status != "rejected") {
                onCambiarEstado(reserva, "rejected")
            }
        }

        // Click diálogo para contactar cliente
        holder.itemView.setOnClickListener { view ->
            val ctx = view.context
            val phone = reserva.user_phone

            val opciones = arrayOf("Llamar", "WhatsApp", "Cancelar")
            AlertDialog.Builder(ctx)
                .setTitle("Contactar cliente")
                .setItems(opciones) { dialog, which ->
                    when (which) {
                        0 -> { // Llamar
                            if (!phone.isNullOrBlank()) {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                ctx.startActivity(intent)
                            } else {
                                Toast.makeText(ctx, "Teléfono no disponible", Toast.LENGTH_SHORT).show()
                            }
                        }
                        1 -> { // WhatsApp
                            if (!phone.isNullOrBlank()) {
                                val url = "https://wa.me/$phone"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                ctx.startActivity(intent)
                            } else {
                                Toast.makeText(ctx, "Teléfono no disponible", Toast.LENGTH_SHORT).show()
                            }
                        }
                        else -> dialog.dismiss()
                    }
                }
                .show()
        }
    }

    override fun getItemCount(): Int = items.size
}
