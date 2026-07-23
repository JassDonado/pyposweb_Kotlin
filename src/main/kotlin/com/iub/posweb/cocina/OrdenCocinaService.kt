package com.iub.posweb.cocina

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrdenCocinaService(
    private val repository: OrdenCocinaRepository
) {
    fun listar(): List<OrdenCocina> = repository.findAll()

    fun listarPorEstado(estado: String): List<OrdenCocina> = repository.findByEstado(estado)

    fun listarPendientes(): List<OrdenCocina> = repository.findByEstado("PENDIENTE")

    fun obtenerPorId(id: Long): OrdenCocina =
        repository.findById(id).orElseThrow { RuntimeException("Orden de cocina no encontrada con id: $id") }

    @Transactional
    fun cambiarEstado(id: Long, estado: String): OrdenCocina {
        val orden = obtenerPorId(id)
        orden.estado = estado.uppercase()
        return repository.save(orden)
    }
}
