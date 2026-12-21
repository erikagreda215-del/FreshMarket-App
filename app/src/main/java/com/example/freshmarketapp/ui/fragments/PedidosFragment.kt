package com.example.freshmarketapp.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freshmarketapp.R
import com.example.freshmarketapp.model.Pedido
import com.example.freshmarketapp.network.ApiClient
import com.example.freshmarketapp.ui.adapters.PedidoAdapter
import com.example.freshmarketapp.ui.enEuros
import com.example.freshmarketapp.ui.formatearFecha
import com.example.freshmarketapp.ui.redondear
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PedidosFragment : Fragment(R.layout.fragment_pedidos) {

    private lateinit var adapter: PedidoAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMensaje: TextView
    private lateinit var btnReintentar: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progressBar = view.findViewById(R.id.progressBar)
        tvMensaje = view.findViewById(R.id.tvMensaje)
        btnReintentar = view.findViewById(R.id.btnReintentar)

        adapter = PedidoAdapter { pedido -> mostrarDetalle(pedido) }
        val rv = view.findViewById<RecyclerView>(R.id.rvPedidos)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        btnReintentar.setOnClickListener { cargarPedidos() }
        cargarPedidos()
    }

    private fun cargarPedidos() {
        viewLifecycleOwner.lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            tvMensaje.visibility = View.GONE
            btnReintentar.visibility = View.GONE
            try {
                val pedidos = ApiClient.api.getHistorial().pedidos
                adapter.actualizar(pedidos)
                if (pedidos.isEmpty()) {
                    tvMensaje.text = getString(R.string.sin_pedidos)
                    tvMensaje.visibility = View.VISIBLE
                }
            } catch (e: CancellationException) {
                throw e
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

    private fun mostrarDetalle(pedido: Pedido) {
        val dialogo = BottomSheetDialog(requireContext())
        val vista = layoutInflater.inflate(R.layout.bottom_sheet_pedido, null)

        vista.findViewById<TextView>(R.id.tvTitulo).text = getString(R.string.pedido_numero, pedido.id)
        vista.findViewById<TextView>(R.id.tvInfo).text =
            getString(R.string.cliente_direccion, pedido.clienteNombre, pedido.direccion)
        vista.findViewById<TextView>(R.id.tvFecha).text = formatearFecha(pedido.fecha)
        vista.findViewById<TextView>(R.id.tvTotal).text = pedido.total.enEuros()
        val base = redondear(pedido.lineas.sumOf { it.precioUnitario * it.cantidad })
        vista.findViewById<TextView>(R.id.tvBaseDetalle).text = base.enEuros()
        vista.findViewById<TextView>(R.id.tvIvaDetalle).text = redondear(pedido.total - base).enEuros()

        // Una fila por cada producto del pedido
        val contenedor = vista.findViewById<LinearLayout>(R.id.contenedorLineas)
        for (linea in pedido.lineas) {
            val fila = layoutInflater.inflate(R.layout.item_linea_pedido, contenedor, false)
            val nombre = linea.nombre ?: getString(R.string.producto_generico, linea.productoId)
            fila.findViewById<TextView>(R.id.tvDescripcion).text =
                getString(R.string.linea_detalle, linea.cantidad, nombre)
            fila.findViewById<TextView>(R.id.tvImporte).text =
                (linea.precioUnitario * linea.cantidad).enEuros()
            contenedor.addView(fila)
        }

        dialogo.setContentView(vista)
        dialogo.show()
    }
}