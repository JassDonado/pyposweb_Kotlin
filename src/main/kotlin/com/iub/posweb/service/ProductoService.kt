package com.iub.posweb.service

import com.iub.posweb.dto.ProductoRequest
import com.iub.posweb.model.Producto
import com.iub.posweb.repository.CategoriaRepository
import com.iub.posweb.repository.ProductoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class ProductoService(
    private val repository: ProductoRepository,
    private val categoriaRepository: CategoriaRepository
) {
    fun listar(): List<Producto> = repository.findAll()

    fun listarActivos(): List<Producto> = repository.findByActivoTrue()

    fun listarPorCategoria(categoriaId: Long): List<Producto> = repository.findByCategoriaId(categoriaId)

    fun obtenerPorId(id: Long): Producto =
        repository.findById(id).orElseThrow { RuntimeException("Producto no encontrado con id: $id") }

    fun crear(request: ProductoRequest): Producto {
        if (request.stock < 0) throw RuntimeException("El stock no puede ser negativo")
        if (request.precio < BigDecimal.ZERO) throw RuntimeException("El precio no puede ser negativo")
        val categoria = request.categoriaId?.let {
            categoriaRepository.findById(it).orElseThrow { RuntimeException("Categoría no encontrada") }
        }
        val producto = Producto().apply {
            nombre = request.nombre
            descripcion = request.descripcion
            precio = request.precio
            stock = request.stock
            this.categoria = categoria
        }
        return repository.save(producto)
    }

    fun actualizar(id: Long, request: ProductoRequest): Producto {
        if (request.stock < 0) throw RuntimeException("El stock no puede ser negativo")
        if (request.precio < BigDecimal.ZERO) throw RuntimeException("El precio no puede ser negativo")
        val producto = obtenerPorId(id)
        val categoria = request.categoriaId?.let {
            categoriaRepository.findById(it).orElseThrow { RuntimeException("Categoría no encontrada") }
        }
        producto.apply {
            nombre = request.nombre
            descripcion = request.descripcion
            precio = request.precio
            stock = request.stock
            this.categoria = categoria
        }
        return repository.save(producto)
    }

    @Transactional
    fun actualizarStock(id: Long, stock: Int): Producto {
        if (stock < 0) throw RuntimeException("El stock no puede ser negativo")
        val producto = obtenerPorId(id)
        producto.stock = stock
        return repository.save(producto)
    }

    fun eliminar(id: Long) {
        val producto = obtenerPorId(id)
        repository.delete(producto)
    }

    fun toggleActivo(id: Long): Producto {
        val producto = obtenerPorId(id)
        producto.activo = !producto.activo
        return repository.save(producto)
    }
}
