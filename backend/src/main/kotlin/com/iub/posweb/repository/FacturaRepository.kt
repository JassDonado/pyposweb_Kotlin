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

    @Query("SELECT f.pedido.cliente.id, f.pedido.cliente.nombre, f.pedido.cliente.email, COUNT(f), COALESCE(SUM(f.total), 0) FROM Factura f WHERE f.pedido.cliente IS NOT NULL GROUP BY f.pedido.cliente.id, f.pedido.cliente.nombre, f.pedido.cliente.email ORDER BY COUNT(f) DESC")
    fun clientesFrecuentes(): List<Array<Any>>

    @Query("SELECT FUNCTION('YEAR', f.createdAt), FUNCTION('MONTH', f.createdAt), COALESCE(SUM(f.total), 0), COUNT(f) FROM Factura f GROUP BY FUNCTION('YEAR', f.createdAt), FUNCTION('MONTH', f.createdAt) ORDER BY FUNCTION('YEAR', f.createdAt) DESC, FUNCTION('MONTH', f.createdAt) DESC")
    fun ingresosMensuales(): List<Array<Any>>
}
