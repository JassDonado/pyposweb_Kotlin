package com.iub.posweb.service

import com.iub.posweb.model.OrdenCocina
import com.iub.posweb.model.OrdenCocinaEstado
import com.iub.posweb.repository.OrdenCocinaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrdenCocinaService(
    private val repository: OrdenCocinaRepository
) {
    fun listar(): List<OrdenCocina> = repository.findAll()

    fun listarPorEstado(estado: OrdenCocinaEstado): List<OrdenCocina> = repository.findByEstado(estado)

    fun listarPendientes(): List<OrdenCocina> = repository.findByEstado(OrdenCocinaEstado.PENDIENTE)

    fun obtenerPorId(id: Long): OrdenCocina =
        repository.findById(id).orElseThrow { RuntimeException("Orden de cocina no encontrada con id: $id") }

    @Transactional
    fun cambiarEstado(id: Long, estado: OrdenCocinaEstado): OrdenCocina {
        val orden = obtenerPorId(id)
        orden.estado = estado
        return repository.save(orden)
    }
}
