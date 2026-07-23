package com.iub.posweb.producto

import org.springframework.data.jpa.repository.JpaRepository

interface ProductoRepository : JpaRepository<Producto, Long> {
    fun findByCategoriaId(categoriaId: Long): List<Producto>
    fun findByActivoTrue(): List<Producto>
}
