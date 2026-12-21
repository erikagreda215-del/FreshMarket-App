package com.example.freshmarketapp.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freshmarketapp.MainActivity
import com.example.freshmarketapp.R
import com.example.freshmarketapp.database.CarritoDao
import com.example.freshmarketapp.database.FavoritosDao
import com.example.freshmarketapp.model.ItemCarrito
import com.example.freshmarketapp.model.Producto
import com.example.freshmarketapp.network.ApiClient
import com.example.freshmarketapp.ui.adapters.ProductoAdapter
import com.example.freshmarketapp.ui.normalizado
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CatalogoFragment : Fragment(R.layout.fragment_catalogo) {

    private lateinit var adapter: ProductoAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMensaje: TextView
    private lateinit var btnReintentar: MaterialButton

    private var todos: List<Producto> = emptyList()
    private var textoBusqueda = ""
    private var categoria: String? = null
    private var cargado = false   // true cuando la API ha respondido bien

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val carritoDao = CarritoDao(requireContext())
        val favoritosDao = FavoritosDao(requireContext())

        progressBar = view.findViewById(R.id.progressBar)
        tvMensaje = view.findViewById(R.id.tvMensaje)
        btnReintentar = view.findViewById(R.id.btnReintentar)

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
                if (favoritosDao.esFavorito(p.id)) favoritosDao.eliminar(p.id) else favoritosDao.agregar(p)
            }
        )

        val rv = view.findViewById<RecyclerView>(R.id.rvProductos)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        view.findViewById<SearchView>(R.id.searchView)
            .setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?) = false
                override fun onQueryTextChange(newText: String?): Boolean {
                    textoBusqueda = newText.orEmpty()
                    aplicarFiltros()
                    return true
                }
            })

        view.findViewById<ChipGroup>(R.id.chipGroup).setOnCheckedStateChangeListener { group, ids ->
            categoria = if (ids.isEmpty()) null else group.findViewById<Chip>(ids[0]).text.toString()
            aplicarFiltros()
        }

        btnReintentar.setOnClickListener { cargarProductos() }
        cargarProductos()
    }

    private fun cargarProductos() {
        viewLifecycleOwner.lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            tvMensaje.visibility = View.GONE
            btnReintentar.visibility = View.GONE
            try {
                todos = ApiClient.api.getProductos().productos
                cargado = true
                aplicarFiltros()
            } catch (e: CancellationException) {
                throw e // el usuario cambió de pestaña: no es un error de red
            } catch (e: Exception) {
                Log.e("FreshMarket", "Error de red", e) // el detalle aparece en Logcat
                adapter.actualizar(emptyList())
                tvMensaje.text = getString(R.string.error_conexion)
                tvMensaje.visibility = View.VISIBLE
                btnReintentar.visibility = View.VISIBLE
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun aplicarFiltros() {
        if (!cargado) return
        val busqueda = textoBusqueda.trim().normalizado()
        val filtrados = todos.filter {
            (categoria == null || it.categoria == categoria) &&
                    it.nombre.normalizado().contains(busqueda)
        }
        adapter.actualizar(filtrados)
        when {
            todos.isEmpty() -> mostrarMensaje(getString(R.string.sin_productos))      // BD sin productos
            filtrados.isEmpty() -> mostrarMensaje(getString(R.string.sin_resultados)) // filtro sin resultados
            else -> tvMensaje.visibility = View.GONE
        }
    }

    private fun mostrarMensaje(texto: String) {
        tvMensaje.text = texto
        tvMensaje.visibility = View.VISIBLE
    }
}
