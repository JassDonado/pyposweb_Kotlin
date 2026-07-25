package com.iub.posweb.service

import com.iub.posweb.dto.ClienteRequest
import com.iub.posweb.model.Cliente
import com.iub.posweb.repository.ClienteRepository
import org.springframework.stereotype.Service

@Service
class ClienteService(
    private val repository: ClienteRepository
) {
    fun listar(): List<Cliente> = repository.findAll()

    fun obtenerPorId(id: Long): Cliente =
        repository.findById(id).orElseThrow { RuntimeException("Cliente no encontrado con id: $id") }

    fun crear(request: ClienteRequest): Cliente {
        val cliente = Cliente().apply {
            nombre = request.nombre
            telefono = request.telefono
            email = request.email
            direccion = request.direccion
        }
        return repository.save(cliente)
    }

    fun actualizar(id: Long, request: ClienteRequest): Cliente {
        val cliente = obtenerPorId(id)
        cliente.apply {
            nombre = request.nombre
            telefono = request.telefono
            email = request.email
            direccion = request.direccion
        }
        return repository.save(cliente)
    }

    fun eliminar(id: Long) {
        val cliente = obtenerPorId(id)
        repository.delete(cliente)
    }
}
