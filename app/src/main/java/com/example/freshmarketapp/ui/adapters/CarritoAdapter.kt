package com.example.freshmarketapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.freshmarketapp.R
import com.example.freshmarketapp.model.ItemCarrito
import com.example.freshmarketapp.ui.enEuros
import com.google.android.material.button.MaterialButton

class CarritoAdapter(
    private val onCambiarCantidad: (ItemCarrito, Int) -> Unit,
    private val onEliminar: (ItemCarrito) -> Unit,
    private val onLimiteStock: (ItemCarrito) -> Unit
) : RecyclerView.Adapter<CarritoAdapter.ViewHolder>() {

    private var items: List<ItemCarrito> = emptyList()

    fun actualizar(nuevos: List<ItemCarrito>) {
        items = nuevos
        notifyDataSetChanged()
    }

    fun itemEn(posicion: Int): ItemCarrito = items[posicion]

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val img: ImageView = v.findViewById(R.id.imgProducto)
        val tvNombre: TextView = v.findViewById(R.id.tvNombre)
        val tvPrecioUnidad: TextView = v.findViewById(R.id.tvPrecioUnidad)
        val tvSubtotal: TextView = v.findViewById(R.id.tvSubtotal)
        val tvCantidad: TextView = v.findViewById(R.id.tvCantidad)
        val btnMenos: MaterialButton = v.findViewById(R.id.btnMenos)
        val btnMas: MaterialButton = v.findViewById(R.id.btnMas)
        val btnEliminar: ImageButton = v.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_carrito, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context

        holder.tvNombre.text = item.nombre
        holder.tvPrecioUnidad.text = ctx.getString(R.string.precio_unidad, item.precio.enEuros())
        holder.tvSubtotal.text = ctx.getString(R.string.subtotal, (item.precio * item.cantidad).enEuros())
        holder.tvCantidad.text = item.cantidad.toString()
        Glide.with(ctx).load(item.imagenUrl).placeholder(R.drawable.ic_catalogo).into(holder.img)

        holder.btnMenos.setOnClickListener {
            if (item.cantidad > 1) onCambiarCantidad(item, item.cantidad - 1)
        }
        holder.btnMas.setOnClickListener {
            if (item.cantidad < item.stock) onCambiarCantidad(item, item.cantidad + 1)
            else onLimiteStock(item)   // no se puede pedir más de lo que hay en stock
        }
        holder.btnEliminar.setOnClickListener { onEliminar(item) }
    }
}