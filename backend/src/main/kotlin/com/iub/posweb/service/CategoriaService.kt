package com.iub.posweb.service

import com.iub.posweb.dto.CategoriaRequest
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.Categoria
import com.iub.posweb.repository.CategoriaRepository
import org.springframework.stereotype.Service

@Service
class CategoriaService(
    private val repository: CategoriaRepository
) {
    fun listar(): List<Categoria> = repository.findAll()

    fun obtenerPorId(id: Long): Categoria =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Categoría no encontrada con id: $id") }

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
