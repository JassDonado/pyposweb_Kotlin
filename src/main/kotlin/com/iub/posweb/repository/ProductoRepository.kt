package com.iub.posweb.repository

import com.iub.posweb.model.Producto
import org.springframework.data.jpa.repository.JpaRepository

interface ProductoRepository : JpaRepository<Producto, Long> {
    fun findByCategoriaId(categoriaId: Long): List<Producto>
    fun findByActivoTrue(): List<Producto>
}
