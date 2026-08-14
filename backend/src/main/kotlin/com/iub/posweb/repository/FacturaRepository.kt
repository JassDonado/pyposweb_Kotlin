package com.iub.posweb.repository

import com.iub.posweb.model.Factura
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.math.BigDecimal
import java.time.LocalDateTime

interface FacturaRepository : JpaRepository<Factura, Long> {
    fun findByPedidoId(pedidoId: Long): Factura?
    fun findByPedidoClienteId(clienteId: Long): List<Factura>

    @Query("SELECT COALESCE(SUM(f.total), 0) FROM Factura f WHERE f.createdAt BETWEEN :inicio AND :fin")
    fun sumTotalByCreatedAtBetween(@Param("inicio") inicio: LocalDateTime, @Param("fin") fin: LocalDateTime): BigDecimal

    @Query("SELECT COALESCE(COUNT(f), 0) FROM Factura f WHERE f.createdAt BETWEEN :inicio AND :fin")
    fun countByCreatedAtBetween(@Param("inicio") inicio: LocalDateTime, @Param("fin") fin: LocalDateTime): Long

    @Query("SELECT f.metodoPago, SUM(f.total) FROM Factura f WHERE f.createdAt BETWEEN :inicio AND :fin GROUP BY f.metodoPago")
    fun totalPorMetodoPago(@Param("inicio") inicio: LocalDateTime, @Param("fin") fin: LocalDateTime): List<Array<Any>>

    @Query("SELECT f FROM Factura f WHERE f.createdAt BETWEEN :inicio AND :fin")
    fun findByCreatedAtBetween(@Param("inicio") inicio: LocalDateTime, @Param("fin") fin: LocalDateTime): List<Factura>
}
