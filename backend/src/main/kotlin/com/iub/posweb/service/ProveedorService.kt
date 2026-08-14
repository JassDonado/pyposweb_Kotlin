package com.iub.posweb.service

import com.iub.posweb.dto.ProveedorRequest
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.Proveedor
import com.iub.posweb.repository.ProveedorRepository
import org.springframework.stereotype.Service

@Service
class ProveedorService(
    private val repository: ProveedorRepository
) {
    fun listar(): List<Proveedor> = repository.findAll()

    fun obtenerPorId(id: Long): Proveedor =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Proveedor no encontrado con id: $id") }

    fun crear(request: ProveedorRequest): Proveedor {
        val proveedor = Proveedor().apply {
            nombre = request.nombre
            contacto = request.contacto
            telefono = request.telefono
            email = request.email
            direccion = request.direccion
        }
        return repository.save(proveedor)
    }

    fun actualizar(id: Long, request: ProveedorRequest): Proveedor {
        val proveedor = obtenerPorId(id)
        proveedor.apply {
            nombre = request.nombre
            contacto = request.contacto
            telefono = request.telefono
            email = request.email
            direccion = request.direccion
        }
        return repository.save(proveedor)
    }

    fun eliminar(id: Long) {
        val proveedor = obtenerPorId(id)
        repository.delete(proveedor)
    }
}
