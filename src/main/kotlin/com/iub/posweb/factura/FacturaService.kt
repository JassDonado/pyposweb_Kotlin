package com.iub.posweb.factura

import com.iub.posweb.pedido.PedidoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class FacturaService(
    private val repository: FacturaRepository,
    private val pedidoRepository: PedidoRepository
) {
    fun listar(): List<Factura> = repository.findAll()

    fun obtenerPorId(id: Long): Factura =
        repository.findById(id).orElseThrow { RuntimeException("Factura no encontrada con id: $id") }

    fun obtenerPorPedidoId(pedidoId: Long): Factura? =
        repository.findByPedidoId(pedidoId)

    @Transactional
    fun crear(request: FacturaRequest): Factura {
        val existente = repository.findByPedidoId(request.pedidoId)
        if (existente != null) {
            throw RuntimeException("El pedido ${request.pedidoId} ya tiene una factura")
        }

        val pedido = pedidoRepository.findById(request.pedidoId)
            .orElseThrow { RuntimeException("Pedido no encontrado") }

        val subtotal = pedido.total
        val impuesto = subtotal.multiply(BigDecimal("0.16")).setScale(2, RoundingMode.HALF_UP)
        val total = subtotal.add(impuesto)

        val factura = Factura().apply {
            this.pedido = pedido
            this.subtotal = subtotal
            this.impuesto = impuesto
            this.total = total
            this.metodoPago = request.metodoPago.uppercase()
        }

        pedido.estado = "FACTURADO"
        pedidoRepository.save(pedido)

        return repository.save(factura)
    }
}
