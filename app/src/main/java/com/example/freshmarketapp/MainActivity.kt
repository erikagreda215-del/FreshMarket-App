package com.example.freshmarketapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.freshmarketapp.database.CarritoDao
import com.example.freshmarketapp.ui.fragments.*
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, 0) // abajo ya lo gestiona el menú
            insets
        }

        bottomNav = findViewById(R.id.bottom_nav)
        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_catalogo -> CatalogoFragment()
                R.id.nav_carrito -> CarritoFragment()
                R.id.nav_pedidos -> PedidosFragment()
                R.id.nav_favoritos -> FavoritosFragment()
                else -> return@setOnItemSelectedListener false
            }
            mostrarFragment(fragment)
            true
        }

        // Solo la primera vez: si se gira la pantalla, Android ya recuerda el fragment
        if (savedInstanceState == null) mostrarFragment(CatalogoFragment())
        actualizarBadge()
    }

    private fun mostrarFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    // La llamarán Catálogo y Carrito cada vez que cambie el carrito
    fun actualizarBadge() {
        val unidades = CarritoDao(this).contarUnidades()
        val badge = bottomNav.getOrCreateBadge(R.id.nav_carrito)
        badge.isVisible = unidades > 0
        badge.number = unidades
    }
}