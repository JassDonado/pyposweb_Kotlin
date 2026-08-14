package com.iub.posweb.service

import com.iub.posweb.dto.MesaRequest
import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.Mesa
import com.iub.posweb.model.MesaEstado
import com.iub.posweb.repository.MesaRepository
import org.springframework.stereotype.Service

@Service
class MesaService(
    private val repository: MesaRepository
) {
    fun listar(): List<Mesa> = repository.findAll()

    fun listarPorEstado(estado: MesaEstado): List<Mesa> = repository.findByEstado(estado)

    fun obtenerPorId(id: Long): Mesa =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Mesa no encontrada con id: $id") }

    fun crear(request: MesaRequest): Mesa {
        val mesa = Mesa().apply {
            numero = request.numero
            capacidad = request.capacidad
            estado = request.estado
        }
        return repository.save(mesa)
    }

    fun actualizar(id: Long, request: MesaRequest): Mesa {
        val mesa = obtenerPorId(id)
        mesa.apply {
            numero = request.numero
            capacidad = request.capacidad
            estado = request.estado
        }
        return repository.save(mesa)
    }

    fun cambiarEstado(id: Long, estado: MesaEstado): Mesa {
        val mesa = obtenerPorId(id)
        val actual = mesa.estado

        // Reglas de negocio: reservar solo mesas libres, liberar reservadas u ocupadas.
        // Una mesa ocupada solo puede liberarse (nunca reservarse directamente).
        val transiciones = mapOf(
            MesaEstado.DISPONIBLE to setOf(MesaEstado.RESERVADA, MesaEstado.OCUPADA),
            MesaEstado.RESERVADA to setOf(MesaEstado.DISPONIBLE, MesaEstado.OCUPADA),
            MesaEstado.OCUPADA to setOf(MesaEstado.DISPONIBLE)
        )

        if (estado != actual && estado !in transiciones.getValue(actual)) {
            throw ConflictoNegocioException(
                "Transición no permitida: la mesa ${mesa.numero} está $actual y no puede pasar a $estado. " +
                    "Flujo válido: DISPONIBLE → RESERVADA/OCUPADA, RESERVADA → DISPONIBLE/OCUPADA, OCUPADA → DISPONIBLE."
            )
        }

        mesa.estado = estado
        return repository.save(mesa)
    }

    fun eliminar(id: Long) {
        val mesa = obtenerPorId(id)
        repository.delete(mesa)
    }
}
