package com.iub.posweb.pedido

import org.springframework.data.jpa.repository.JpaRepository

interface DetallePedidoRepository : JpaRepository<DetallePedido, Long> {
    fun findByPedidoId(pedidoId: Long): List<DetallePedido>
}
