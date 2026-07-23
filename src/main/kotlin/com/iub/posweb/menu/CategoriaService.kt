package com.iub.posweb.menu

import org.springframework.stereotype.Service

@Service
class CategoriaService(
    private val repository: CategoriaRepository
) {
    fun listar(): List<Categoria> = repository.findAll()

    fun obtenerPorId(id: Long): Categoria =
        repository.findById(id).orElseThrow { RuntimeException("Categoría no encontrada con id: $id") }

    fun crear(request: CategoriaRequest): Categoria {
        val categoria = Categoria().apply {
            nombre = request.nombre
            descripcion = request.descripcion
        }
        return repository.save(categoria)
    }

    fun actualizar(id: Long, request: CategoriaRequest): Categoria {
        val categoria = obtenerPorId(id)
        categoria.apply {
            nombre = request.nombre
            descripcion = request.descripcion
        }
        return repository.save(categoria)
    }

    fun eliminar(id: Long) {
        val categoria = obtenerPorId(id)
        repository.delete(categoria)
    }
}
