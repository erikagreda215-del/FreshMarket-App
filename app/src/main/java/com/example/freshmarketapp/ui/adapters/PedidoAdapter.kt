package com.example.freshmarketapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.freshmarketapp.R
import com.example.freshmarketapp.model.Pedido
import com.example.freshmarketapp.ui.enEuros
import com.example.freshmarketapp.ui.formatearFecha

class PedidoAdapter(
    private val onClick: (Pedido) -> Unit
) : RecyclerView.Adapter<PedidoAdapter.ViewHolder>() {

    private var pedidos: List<Pedido> = emptyList()

    fun actualizar(nuevos: List<Pedido>) {
        pedidos = nuevos
        notifyDataSetChanged()
    }

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvNumero: TextView = v.findViewById(R.id.tvNumero)
        val tvTotal: TextView = v.findViewById(R.id.tvTotal)
        val tvFecha: TextView = v.findViewById(R.id.tvFecha)
        val tvCliente: TextView = v.findViewById(R.id.tvCliente)
        val tvArticulos: TextView = v.findViewById(R.id.tvArticulos)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_pedido, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount() = pedidos.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = pedidos[position]
        val ctx = holder.itemView.context
        holder.tvNumero.text = ctx.getString(R.string.pedido_numero, p.id)
        holder.tvTotal.text = p.total.enEuros()
        holder.tvFecha.text = formatearFecha(p.fecha)
        holder.tvCliente.text = p.clienteNombre
        holder.tvArticulos.text = ctx.getString(R.string.num_articulos, p.lineas.sumOf { it.cantidad })
        holder.itemView.setOnClickListener { onClick(p) }
    }
}