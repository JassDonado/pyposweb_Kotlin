package com.iub.posweb.repository

import com.iub.posweb.model.DetallePedido
import org.springframework.data.jpa.repository.JpaRepository

interface DetallePedidoRepository : JpaRepository<DetallePedido, Long> {
    fun findByPedidoId(pedidoId: Long): List<DetallePedido>
}
