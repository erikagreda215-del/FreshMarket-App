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
import com.example.freshmarketapp.model.Producto
import com.example.freshmarketapp.ui.enEuros
import com.google.android.material.button.MaterialButton

class ProductoAdapter(
    private val esFavorito: (Int) -> Boolean,
    private val onAnadir: (Producto, Int) -> Unit,
    private val onFavorito: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ViewHolder>() {

    private var productos: List<Producto> = emptyList()
    private val cantidades = mutableMapOf<Int, Int>() // cantidad elegida por producto

    fun actualizar(nuevos: List<Producto>) {
        productos = nuevos
        notifyDataSetChanged()
    }

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val img: ImageView = v.findViewById(R.id.imgProducto)
        val btnFavorito: ImageButton = v.findViewById(R.id.btnFavorito)
        val tvNombre: TextView = v.findViewById(R.id.tvNombre)
        val tvCategoria: TextView = v.findViewById(R.id.tvCategoria)
        val tvPrecio: TextView = v.findViewById(R.id.tvPrecio)
        val tvStock: TextView = v.findViewById(R.id.tvStock)
        val tvCantidad: TextView = v.findViewById(R.id.tvCantidad)
        val btnMenos: MaterialButton = v.findViewById(R.id.btnMenos)
        val btnMas: MaterialButton = v.findViewById(R.id.btnMas)
        val btnAnadir: MaterialButton = v.findViewById(R.id.btnAnadir)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_producto, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount() = productos.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = productos[position]
        val ctx = holder.itemView.context

        holder.tvNombre.text = p.nombre
        holder.tvCategoria.text = p.categoria
        holder.tvPrecio.text = p.precio.enEuros()
        holder.tvStock.text = ctx.getString(R.string.stock_disponible, p.stock)
        Glide.with(ctx).load(p.imagenUrl).placeholder(R.drawable.ic_catalogo).into(holder.img)

        holder.tvCantidad.text = (cantidades[p.id] ?: 1).toString()
        holder.btnMenos.setOnClickListener {
            val c = cantidades[p.id] ?: 1
            if (c > 1) { cantidades[p.id] = c - 1; holder.tvCantidad.text = (c - 1).toString() }
        }
        holder.btnMas.setOnClickListener {
            val c = cantidades[p.id] ?: 1
            if (c < p.stock) { cantidades[p.id] = c + 1; holder.tvCantidad.text = (c + 1).toString() }
        }
        holder.btnAnadir.setOnClickListener {
            onAnadir(p, cantidades[p.id] ?: 1)
            cantidades.remove(p.id)          // vuelve a 1 tras añadir
            holder.tvCantidad.text = "1"
        }

        holder.btnFavorito.setImageResource(
            if (esFavorito(p.id)) R.drawable.ic_favoritos else R.drawable.ic_favorito_borde
        )
        holder.btnFavorito.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos) // repinta el corazón
            onFavorito(p) // va después: en Favoritos este aviso puede quitar la fila de la lista
        }
    }
}