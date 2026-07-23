package com.iub.posweb.pedido

import org.springframework.data.jpa.repository.JpaRepository

interface PedidoRepository : JpaRepository<Pedido, Long> {
    fun findByEstado(estado: String): List<Pedido>
    fun findByMesaId(mesaId: Long): List<Pedido>
}
