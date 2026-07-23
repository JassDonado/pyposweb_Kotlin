package com.iub.posweb.inventario

import org.springframework.data.jpa.repository.JpaRepository

interface InventarioRepository : JpaRepository<Inventario, Long> {
    fun findByProductoId(productoId: Long): Inventario?
    fun findByCantidadLessThanEqual(cantidadMinima: java.math.BigDecimal): List<Inventario>
}
