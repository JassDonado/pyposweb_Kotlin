package com.iub.posweb.mesa

import org.springframework.data.jpa.repository.JpaRepository

interface MesaRepository : JpaRepository<Mesa, Long> {
    fun findByEstado(estado: String): List<Mesa>
}
