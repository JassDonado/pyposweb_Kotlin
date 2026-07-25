package com.iub.posweb.repository

import com.iub.posweb.model.Inventario
import org.springframework.data.jpa.repository.JpaRepository
import java.math.BigDecimal

interface InventarioRepository : JpaRepository<Inventario, Long> {
    fun findByProductoId(productoId: Long): Inventario?
    fun findByCantidadLessThanEqual(cantidadMinima: BigDecimal): List<Inventario>
}
