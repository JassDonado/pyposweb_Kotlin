package com.iub.posweb.service

import com.iub.posweb.dto.FacturaRequest
import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.Factura
import com.iub.posweb.model.FacturaEstado
import com.iub.posweb.model.MesaEstado
import com.iub.posweb.model.PedidoEstado
import com.iub.posweb.repository.FacturaRepository
import com.iub.posweb.repository.MesaRepository
import com.iub.posweb.repository.PedidoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class FacturaService(
    private val repository: FacturaRepository,
    private val pedidoRepository: PedidoRepository,
    private val mesaRepository: MesaRepository
) {
    fun listar(): List<Factura> = repository.findAll()

    fun obtenerPorId(id: Long): Factura =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Factura no encontrada con id: $id") }

    fun obtenerPorPedidoId(pedidoId: Long): Factura? =
        repository.findByPedidoId(pedidoId)

    @Transactional
    fun crear(request: FacturaRequest): Factura {
        val existente = repository.findByPedidoId(request.pedidoId)
        if (existente != null) {
            throw ConflictoNegocioException(
                "El pedido ${request.pedidoId} ya tiene una factura registrada. No se puede facturar dos veces."
            )
        }

        val pedido = pedidoRepository.findById(request.pedidoId)
            .orElseThrow { RecursoNoEncontradoException("Pedido no encontrado con id: ${request.pedidoId}") }

        if (pedido.estado == PedidoEstado.CANCELADO) {
            throw ConflictoNegocioException("No se puede facturar un pedido cancelado")
        }

        if (pedido.estado != PedidoEstado.LISTO) {
            throw ConflictoNegocioException(
                "Solo se pueden facturar pedidos en estado LISTO " +
                    "(el pedido ${request.pedidoId} está en ${pedido.estado})"
            )
        }

        val subtotal = pedido.total
        val impuesto = subtotal.multiply(BigDecimal("0.19")).setScale(2, RoundingMode.HALF_UP)
        val total = subtotal.add(impuesto)

        val factura = Factura().apply {
            this.pedido = pedido
            this.subtotal = subtotal
            this.impuesto = impuesto
            this.total = total
            this.metodoPago = request.metodoPago
            this.estado = FacturaEstado.PAGADA
        }

        // Sincronización Pedido <-> Factura: el pedido facturado pasa a FACTURADO
        // y la mesa se libera para el siguiente cliente.
        pedido.estado = PedidoEstado.FACTURADO
        pedidoRepository.save(pedido)

        pedido.mesa?.let { mesa ->
            mesa.estado = MesaEstado.DISPONIBLE
            mesaRepository.save(mesa)
        }

        return repository.save(factura)
    }

    @Transactional
    fun cambiarEstado(id: Long, estado: FacturaEstado): Factura {
        val factura = obtenerPorId(id)
        if (estado != factura.estado) {
            if (factura.estado == FacturaEstado.ANULADA) {
                throw ConflictoNegocioException("La factura ${factura.id} ya está anulada y no puede cambiar de estado")
            }
            factura.estado = estado
        }
        return repository.save(factura)
    }
}
