package com.iub.posweb.repository

import com.iub.posweb.model.Cliente
import org.springframework.data.jpa.repository.JpaRepository

interface ClienteRepository : JpaRepository<Cliente, Long> {
    fun findByNombreIgnoreCase(nombre: String): Cliente?
    fun findByNombreContainingIgnoreCaseOrEmailContainingIgnoreCase(nombre: String, email: String): List<Cliente>
}
