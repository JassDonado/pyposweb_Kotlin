package com.iub.posweb.producto

import com.iub.posweb.menu.CategoriaRepository
import org.springframework.stereotype.Service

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
        val categoria = request.categoriaId?.let {
            categoriaRepository.findById(it).orElseThrow { RuntimeException("Categoría no encontrada") }
        }
        val producto = Producto().apply {
            nombre = request.nombre
            descripcion = request.descripcion
            precio = request.precio
            this.categoria = categoria
        }
        return repository.save(producto)
    }

    fun actualizar(id: Long, request: ProductoRequest): Producto {
        val producto = obtenerPorId(id)
        val categoria = request.categoriaId?.let {
            categoriaRepository.findById(it).orElseThrow { RuntimeException("Categoría no encontrada") }
        }
        producto.apply {
            nombre = request.nombre
            descripcion = request.descripcion
            precio = request.precio
            this.categoria = categoria
        }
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
