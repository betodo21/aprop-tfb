package com.aprop.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.data.Postulacion
import com.google.android.material.button.MaterialButton

class PostulacionAdapter(
    private var items: MutableList<Postulacion>,
    private val onEditar: (Postulacion) -> Unit,
    private val onEliminar: (Postulacion) -> Unit
) : RecyclerView.Adapter<PostulacionAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val textRubro: TextView = v.findViewById(R.id.textRubro)
        val textDescripcion: TextView = v.findViewById(R.id.textDescripcion)
        val btnEditar: MaterialButton = v.findViewById(R.id.btnEditar)
        val btnEliminar: MaterialButton = v.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_postulacion, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.textRubro.text = p.rubroNombre
        holder.textDescripcion.text = p.descripcion

        holder.btnEditar.setOnClickListener { onEditar(p) }
        holder.btnEliminar.setOnClickListener { onEliminar(p) }
    }

    override fun getItemCount(): Int = items.size

    fun setData(nuevos: List<Postulacion>) {
        items = nuevos.toMutableList()
        notifyDataSetChanged()
    }

    fun removeById(id: Int) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx >= 0) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }
}
