package com.iub.posweb.repository

import com.iub.posweb.model.Mesa
import com.iub.posweb.model.MesaEstado
import org.springframework.data.jpa.repository.JpaRepository

interface MesaRepository : JpaRepository<Mesa, Long> {
    fun findByEstado(estado: MesaEstado): List<Mesa>
}
