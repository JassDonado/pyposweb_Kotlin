package com.iub.posweb.repository

import com.iub.posweb.model.Inventario
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface InventarioRepository : JpaRepository<Inventario, Long> {
    fun findByProductoId(productoId: Long): Inventario?

    @Query("SELECT i FROM Inventario i WHERE i.cantidad <= i.cantidadMinima")
    fun listarBajoStock(): List<Inventario>

    @Query("SELECT i.producto FROM Inventario i WHERE i.proveedor.id = :proveedorId AND i.producto.activo = true")
    fun productosPorProveedor(proveedorId: Long): List<com.iub.posweb.model.Producto>
}
