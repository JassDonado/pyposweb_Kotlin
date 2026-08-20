package com.iub.posweb.repository

import com.iub.posweb.model.OrdenCocina
import com.iub.posweb.model.OrdenCocinaEstado
import org.springframework.data.jpa.repository.JpaRepository

interface OrdenCocinaRepository : JpaRepository<OrdenCocina, Long> {
    fun findByEstado(estado: OrdenCocinaEstado): List<OrdenCocina>
    fun findByPedidoId(pedidoId: Long): OrdenCocina?
    fun findAllByOrderByCreatedAtDesc(): List<OrdenCocina>
}
