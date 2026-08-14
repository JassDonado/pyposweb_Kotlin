package com.iub.posweb.repository

import com.iub.posweb.model.Pedido
import com.iub.posweb.model.PedidoEstado
import org.springframework.data.jpa.repository.JpaRepository

interface PedidoRepository : JpaRepository<Pedido, Long> {
    fun findByEstado(estado: PedidoEstado): List<Pedido>
    fun findByMesaId(mesaId: Long): List<Pedido>
    fun findByClienteIdOrderByCreatedAtDesc(clienteId: Long): List<Pedido>
}
