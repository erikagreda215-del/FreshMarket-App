package com.example.freshmarketapp.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freshmarketapp.MainActivity
import com.example.freshmarketapp.R
import com.example.freshmarketapp.database.CarritoDao
import com.example.freshmarketapp.database.FavoritosDao
import com.example.freshmarketapp.model.ItemCarrito
import com.example.freshmarketapp.ui.adapters.ProductoAdapter
import com.google.android.material.snackbar.Snackbar

class FavoritosFragment : Fragment(R.layout.fragment_favoritos) {

    private lateinit var favoritosDao: FavoritosDao
    private lateinit var adapter: ProductoAdapter
    private lateinit var tvVacio: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        favoritosDao = FavoritosDao(requireContext())
        val carritoDao = CarritoDao(requireContext())
        tvVacio = view.findViewById(R.id.tvVacio)

        adapter = ProductoAdapter(
            esFavorito = { id -> favoritosDao.esFavorito(id) },
            onAnadir = { p, cantidad ->
                val completo = carritoDao.insertarOSumar(
                    ItemCarrito(p.id, p.nombre, p.precio, cantidad, p.imagenUrl, p.stock)
                )
                (activity as? MainActivity)?.actualizarBadge()
                val mensaje = if (completo) getString(R.string.anadido_carrito, cantidad, p.nombre)
                              else getString(R.string.stock_maximo, p.stock, p.nombre)
                Snackbar.make(view, mensaje, Snackbar.LENGTH_SHORT)
                    .setAnchorView(requireActivity().findViewById<View>(R.id.bottom_nav))
                    .show()
            },
            onFavorito = { p ->
                favoritosDao.eliminar(p.id) // aquí todos son favoritos: pulsar el corazón lo quita
                refrescar()
            }
        )

        val rv = view.findViewById<RecyclerView>(R.id.rvFavoritos)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        refrescar()
    }

    private fun refrescar() {
        val favoritos = favoritosDao.listar()
        adapter.actualizar(favoritos)
        tvVacio.visibility = if (favoritos.isEmpty()) View.VISIBLE else View.GONE
    }
}