# FreshMarket App

App Android (Kotlin) de supermercado: catálogo, carrito offline, pedidos e historial.
Autor: Erik Agreda (EA) · 2º DAM

**Stack:** RecyclerView + Fragments + BottomNavigationView · SQLite (carrito y favoritos) · Retrofit + Gson · API PHP 8 + MySQL (XAMPP).

## Estructura
```
app/src/main/java/com/example/freshmarketapp/
├── model/       Producto, ItemCarrito, Pedido...
├── network/     ApiService, ApiClient (Retrofit), FakeApiService (datos de prueba)
├── database/    FreshMarketDbHelper, CarritoDao, FavoritosDao (SQLite)
└── ui/          fragments/ (Catálogo, Carrito, Pedidos, Favoritos) y adapters/
backend_php/     freshmarket_db.sql + conexion.php, productos.php, crear_pedido.php, historial_pedidos.php
```

## Instalación
1. **XAMPP:** arranca **Apache** y **MySQL**.
2. **Base de datos:** phpMyAdmin → *Importar* → `backend_php/freshmarket_db.sql`.
3. **API:** copia los `.php` de `backend_php/` a `C:\xampp\htdocs\freshmarket_api\`.
   Prueba: <http://localhost/freshmarket_api/productos.php>
4. **App:** abre el proyecto en Android Studio, arranca el emulador y ejecuta en la terminal:
   ```
   adb reverse tcp:8080 tcp:80
   ```
   (repetir cada vez que se reinicie el emulador). Después pulsa **Run ▶**.

> Sin adb: cambia `BASE_URL` en `network/ApiClient.kt` a `http://10.0.2.2/freshmarket_api/` (emulador) o a la IP local del PC (móvil real).
> Sin servidor: pon `USAR_API_FALSA = true` en `ApiClient.kt` para usar datos de prueba.

## Endpoints
| Método | Endpoint | Descripción |
|---|---|---|
| GET | `productos.php?categoria=&q=` | Productos con stock (filtros opcionales) |
| POST | `crear_pedido.php` | Valida los datos, crea el pedido en una transacción y descuenta stock → `201 {pedido_id, base, iva, total}` |
| GET | `historial_pedidos.php` | Pedidos con sus líneas, del más reciente al más antiguo |

## Notas
- **IVA:** los precios del catálogo no incluyen IVA. Base imponible = suma de subtotales; IVA = 10 % de la base; total = base + IVA (redondeo a céntimos).
- **Casos límite:** `backend_php/datos_prueba_limite.sql` añade productos con stock 0 y 1, precio 0,01 € y 9999,99 € para las pruebas (bórralos después).

## Imágenes
Fotos de [Unsplash](https://unsplash.com) (licencia Unsplash).
