package com.iub.posweb.service

import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.OrdenCocina
import com.iub.posweb.model.OrdenCocinaEstado
import com.iub.posweb.model.PedidoEstado
import com.iub.posweb.repository.OrdenCocinaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrdenCocinaService(
    private val repository: OrdenCocinaRepository,
    private val pedidoService: PedidoService
) {
    fun listar(): List<OrdenCocina> = repository.findAll()

    fun listarHistorial(): List<OrdenCocina> = repository.findAllByOrderByCreatedAtDesc()

    fun listarPorEstado(estado: OrdenCocinaEstado): List<OrdenCocina> = repository.findByEstado(estado)

    fun listarPendientes(): List<OrdenCocina> = repository.findByEstado(OrdenCocinaEstado.PENDIENTE)

    fun obtenerPorId(id: Long): OrdenCocina =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Orden de cocina no encontrada con id: $id") }

    @Transactional
    fun cambiarEstado(id: Long, estado: OrdenCocinaEstado): OrdenCocina {
        val orden = obtenerPorId(id)
        val actual = orden.estado

        val transiciones = mapOf(
            OrdenCocinaEstado.PENDIENTE to setOf(OrdenCocinaEstado.EN_PREPARACION, OrdenCocinaEstado.CANCELADO),
            OrdenCocinaEstado.EN_PREPARACION to setOf(OrdenCocinaEstado.LISTO, OrdenCocinaEstado.CANCELADO),
            OrdenCocinaEstado.LISTO to emptySet(),
            OrdenCocinaEstado.CANCELADO to emptySet()
        )

        if (estado != actual && estado !in transiciones.getValue(actual)) {
            throw ConflictoNegocioException(
                "Transición no permitida de $actual a $estado en la orden de cocina ${id}"
            )
        }

        // El Pedido es la única fuente de verdad del estado: toda transición de cocina
        // se aplica al pedido, y PedidoService mantiene sincronizada la orden de cocina.
        if (estado != actual) {
            val pedido = orden.pedido
                ?: throw RecursoNoEncontradoException("La orden de cocina ${id} no tiene pedido asociado")
            val pedidoEstado = when (estado) {
                OrdenCocinaEstado.EN_PREPARACION -> PedidoEstado.EN_PREPARACION
                OrdenCocinaEstado.LISTO -> PedidoEstado.LISTO
                OrdenCocinaEstado.CANCELADO -> PedidoEstado.CANCELADO
                OrdenCocinaEstado.PENDIENTE -> PedidoEstado.PENDIENTE
            }
            pedidoService.cambiarEstado(pedido.id!!, pedidoEstado)
        }

        return obtenerPorId(id)
    }
}
