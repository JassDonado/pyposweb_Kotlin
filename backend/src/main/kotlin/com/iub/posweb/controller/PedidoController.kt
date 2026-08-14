package com.iub.posweb.controller

import com.iub.posweb.model.PedidoEstado
import com.iub.posweb.dto.ProductoResponse
import com.iub.posweb.dto.PedidoRequest
import com.iub.posweb.dto.PedidoResponse
import com.iub.posweb.dto.PedidoEstadoRequest
import com.iub.posweb.dto.DetallePedidoRequest
import com.iub.posweb.dto.DetallePedidoResponse
import com.iub.posweb.service.PedidoService
import com.iub.posweb.model.Pedido
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/pedidos")
class PedidoController(
    private val service: PedidoService
) {
    @GetMapping
    fun listar(@RequestParam(required = false) estado: PedidoEstado?): ResponseEntity<List<PedidoResponse>> {
        val pedidos = if (estado != null) service.listarPorEstado(estado) else service.listar()
        return ResponseEntity.ok(pedidos.map { toResponse(it) })
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<PedidoResponse> {
        val pedido = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(pedido))
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: PedidoRequest): ResponseEntity<PedidoResponse> {
        val pedido = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(pedido))
    }

    @PatchMapping("/{id}/estado")
    fun cambiarEstado(@PathVariable id: Long, @Valid @RequestBody request: PedidoEstadoRequest): ResponseEntity<PedidoResponse> {
        val pedido = service.cambiarEstado(id, request.estado)
        return ResponseEntity.ok(toResponse(pedido))
    }

    @PostMapping("/{id}/detalle")
    fun agregarDetalle(@PathVariable id: Long, @Valid @RequestBody request: DetallePedidoRequest): ResponseEntity<PedidoResponse> {
        val pedido = service.agregarDetalle(id, request)
        return ResponseEntity.ok(toResponse(pedido))
    }

    @DeleteMapping("/{id}/detalle/{detalleId}")
    fun eliminarDetalle(@PathVariable id: Long, @PathVariable detalleId: Long): ResponseEntity<PedidoResponse> {
        val pedido = service.eliminarDetalle(id, detalleId)
        return ResponseEntity.ok(toResponse(pedido))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    private fun toResponse(p: Pedido) = PedidoResponse(
        id = p.id,
        mesaId = p.mesa?.id,
        mesaNumero = p.mesa?.numero,
        usuarioId = p.usuario?.id,
        usuarioNombre = p.usuario?.nombre,
        clienteId = p.cliente?.id,
        clienteNombre = p.cliente?.nombre,
        estado = p.estado.name,
        total = p.total,
        nota = p.nota,
        facturaId = p.id?.let { service.facturaIdDePedido(it) },
        detalles = p.detalles.map { d ->
            DetallePedidoResponse(
                id = d.id,
                producto = d.producto?.let { prod ->
                    ProductoResponse(
                        id = prod.id,
                        nombre = prod.nombre,
                        descripcion = prod.descripcion,
                        precio = prod.precio,
                        stock = prod.stock,
                        categoriaId = prod.categoria?.id,
                        categoriaNombre = prod.categoria?.nombre,
                        activo = prod.activo
                    )
                },
                cantidad = d.cantidad,
                precioUnitario = d.precioUnitario,
                subtotal = d.subtotal
            )
        }
    )
}
