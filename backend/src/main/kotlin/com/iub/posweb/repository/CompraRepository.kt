package com.iub.posweb.repository

import com.iub.posweb.model.Compra
import com.iub.posweb.model.CompraEstado
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface CompraRepository : JpaRepository<Compra, Long> {
    fun findByProveedorId(proveedorId: Long): List<Compra>
    fun findByEstado(estado: CompraEstado): List<Compra>

    @Query("SELECT COALESCE(SUM(c.total), 0) FROM Compra c WHERE c.proveedor.id = :proveedorId")
    fun sumTotalByProveedorId(@Param("proveedorId") proveedorId: Long): java.math.BigDecimal
}
