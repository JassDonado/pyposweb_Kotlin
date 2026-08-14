package com.iub.posweb.controller

import com.iub.posweb.dto.FacturaRequest
import com.iub.posweb.dto.FacturaResponse
import com.iub.posweb.dto.FacturaDetalleResponse
import com.iub.posweb.dto.FacturaEstadoRequest
import com.iub.posweb.service.FacturaService
import com.iub.posweb.model.Factura
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/facturas")
class FacturaController(
    private val service: FacturaService
) {
    @GetMapping
    fun listar(): ResponseEntity<List<FacturaResponse>> {
        val facturas = service.listar().map { toResponse(it) }
        return ResponseEntity.ok(facturas)
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<FacturaResponse> {
        val factura = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(factura))
    }

    @GetMapping("/pedido/{pedidoId}")
    fun obtenerPorPedido(@PathVariable pedidoId: Long): ResponseEntity<FacturaResponse> {
        val factura = service.obtenerPorPedidoId(pedidoId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(toResponse(factura))
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: FacturaRequest): ResponseEntity<FacturaResponse> {
        val factura = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(factura))
    }

    @PatchMapping("/{id}/estado")
    fun cambiarEstado(@PathVariable id: Long, @Valid @RequestBody request: FacturaEstadoRequest): ResponseEntity<FacturaResponse> {
        val factura = service.cambiarEstado(id, request.estado)
        return ResponseEntity.ok(toResponse(factura))
    }

    private fun toResponse(f: Factura) = FacturaResponse(
        id = f.id,
        numero = f.id?.let { "FAC-%04d".format(it) } ?: "",
        pedidoId = f.pedido?.id,
        mesaNumero = f.pedido?.mesa?.numero,
        clienteNombre = f.pedido?.cliente?.nombre,
        subtotal = f.subtotal,
        impuesto = f.impuesto,
        total = f.total,
        metodoPago = f.metodoPago.name,
        estado = f.estado.name,
        fecha = f.createdAt,
        detalles = f.pedido?.detalles?.map { d ->
            FacturaDetalleResponse(
                productoId = d.producto?.id,
                productoNombre = d.producto?.nombre,
                cantidad = d.cantidad,
                precioUnitario = d.precioUnitario,
                subtotal = d.subtotal
            )
        } ?: emptyList()
    )
}
