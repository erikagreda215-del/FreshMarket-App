package com.example.freshmarketapp.ui.fragments

import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freshmarketapp.MainActivity
import com.example.freshmarketapp.R
import com.example.freshmarketapp.database.CarritoDao
import com.example.freshmarketapp.model.ItemCarrito
import com.example.freshmarketapp.model.LineaPedido
import com.example.freshmarketapp.model.PedidoRequest
import com.example.freshmarketapp.network.ApiClient
import com.example.freshmarketapp.ui.adapters.CarritoAdapter
import com.example.freshmarketapp.ui.calcularResumen
import com.example.freshmarketapp.ui.enEuros
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CarritoFragment : Fragment(R.layout.fragment_carrito) {

    private lateinit var carritoDao: CarritoDao
    private lateinit var adapter: CarritoAdapter
    private lateinit var tvVacio: TextView
    private lateinit var cardResumen: MaterialCardView
    private lateinit var tvBase: TextView
    private lateinit var tvIva: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnConfirmar: MaterialButton
    private lateinit var progressBar: ProgressBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        carritoDao = CarritoDao(requireContext())

        tvVacio = view.findViewById(R.id.tvVacio)
        cardResumen = view.findViewById(R.id.cardResumen)
        tvBase = view.findViewById(R.id.tvBase)
        tvIva = view.findViewById(R.id.tvIva)
        tvTotal = view.findViewById(R.id.tvTotal)
        btnConfirmar = view.findViewById(R.id.btnConfirmar)
        progressBar = view.findViewById(R.id.progressBar)

        adapter = CarritoAdapter(
            onCambiarCantidad = { item, nueva ->
                carritoDao.actualizarCantidad(item.productoId, nueva)
                refrescar()
            },
            onEliminar = { item -> confirmarEliminar(item) },
            onLimiteStock = { item ->
                Snackbar.make(requireView(), getString(R.string.stock_maximo, item.stock, item.nombre),
                    Snackbar.LENGTH_SHORT).show()
            }
        )

        val rv = view.findViewById<RecyclerView>(R.id.rvCarrito)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        // Deslizar una fila a izquierda o derecha la elimina
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder,
                                target: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val pos = vh.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                confirmarEliminar(adapter.itemEn(pos))
            }
        }).attachToRecyclerView(rv)

        btnConfirmar.setOnClickListener { mostrarDialogoPedido() }
        refrescar()
    }

    // Lee el carrito, lo pinta y recalcula el resumen
    private fun refrescar() {
        val items = carritoDao.listar()
        adapter.actualizar(items)

        // Los precios no llevan IVA: base = suma de subtotales, IVA = 10 % de la base
        val resumen = calcularResumen(items.map { it.precio * it.cantidad })
        tvBase.text = resumen.base.enEuros()
        tvIva.text = resumen.iva.enEuros()
        tvTotal.text = resumen.total.enEuros()

        val vacio = items.isEmpty()
        tvVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        cardResumen.visibility = if (vacio) View.GONE else View.VISIBLE
        (activity as? MainActivity)?.actualizarBadge()
    }

    // Pide confirmación antes de quitar un producto del carrito
    private fun confirmarEliminar(item: ItemCarrito) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.titulo_eliminar)
            .setMessage(getString(R.string.mensaje_eliminar, item.nombre))
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.eliminar) { _, _ ->
                carritoDao.eliminar(item.productoId)
            }
            // Se cierre como se cierre (Eliminar, Cancelar o tocando fuera), se repinta la lista.
            // Así, si se canceló un deslizamiento, la fila vuelve a su sitio.
            .setOnDismissListener { refrescar() }
            .show()
    }

    private fun mostrarDialogoPedido() {
        if (carritoDao.listar().isEmpty()) {
            Snackbar.make(requireView(), R.string.carrito_vacio, Snackbar.LENGTH_SHORT).show()
            return
        }
        val vista = layoutInflater.inflate(R.layout.dialog_pedido, null)
        val tilNombre = vista.findViewById<TextInputLayout>(R.id.tilNombre)
        val tilDireccion = vista.findViewById<TextInputLayout>(R.id.tilDireccion)
        val etNombre = vista.findViewById<TextInputEditText>(R.id.etNombre)
        val etDireccion = vista.findViewById<TextInputEditText>(R.id.etDireccion)

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.titulo_pedido)
            .setView(vista)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.confirmar, null)
            .show()

        // Se sustituye el clic de "Confirmar" para que el diálogo NO se cierre si faltan datos
        dialogo.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            tilNombre.error = if (nombre.isEmpty()) getString(R.string.campo_obligatorio) else null
            tilDireccion.error = if (direccion.isEmpty()) getString(R.string.campo_obligatorio) else null
            if (nombre.isNotEmpty() && direccion.isNotEmpty()) {
                dialogo.dismiss()
                enviarPedido(nombre, direccion)
            }
        }
    }

    private fun enviarPedido(nombre: String, direccion: String) {
        val items = carritoDao.listar()
        val total = calcularResumen(items.map { it.precio * it.cantidad }).total // con IVA, como en pantalla
        val pedido = PedidoRequest(
            clienteNombre = nombre,
            direccion = direccion,
            total = total,
            lineas = items.map { LineaPedido(it.productoId, it.cantidad, it.precio) }
        )

        viewLifecycleOwner.lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            btnConfirmar.isEnabled = false
            try {
                val respuesta = ApiClient.api.crearPedido(pedido)
                carritoDao.vaciar()
                refrescar()
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.pedido_confirmado)
                    .setMessage(getString(R.string.pedido_creado, respuesta.pedidoId))
                    .setPositiveButton(R.string.aceptar, null)
                    .show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FreshMarket", "Error de red", e) // el detalle aparece en Logcat
                Snackbar.make(requireView(), R.string.error_pedido, Snackbar.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
                btnConfirmar.isEnabled = true
            }
        }
    }
}