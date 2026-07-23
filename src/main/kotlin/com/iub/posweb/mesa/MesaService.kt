package com.iub.posweb.mesa

import org.springframework.stereotype.Service

@Service
class MesaService(
    private val repository: MesaRepository
) {
    fun listar(): List<Mesa> = repository.findAll()

    fun listarPorEstado(estado: String): List<Mesa> = repository.findByEstado(estado)

    fun obtenerPorId(id: Long): Mesa =
        repository.findById(id).orElseThrow { RuntimeException("Mesa no encontrada con id: $id") }

    fun crear(request: MesaRequest): Mesa {
        val mesa = Mesa().apply {
            numero = request.numero
            capacidad = request.capacidad
            estado = request.estado.uppercase()
        }
        return repository.save(mesa)
    }

    fun actualizar(id: Long, request: MesaRequest): Mesa {
        val mesa = obtenerPorId(id)
        mesa.apply {
            numero = request.numero
            capacidad = request.capacidad
            estado = request.estado.uppercase()
        }
        return repository.save(mesa)
    }

    fun cambiarEstado(id: Long, estado: String): Mesa {
        val mesa = obtenerPorId(id)
        mesa.estado = estado.uppercase()
        return repository.save(mesa)
    }

    fun eliminar(id: Long) {
        val mesa = obtenerPorId(id)
        repository.delete(mesa)
    }
}
