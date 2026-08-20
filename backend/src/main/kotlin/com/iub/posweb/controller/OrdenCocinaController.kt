package com.iub.posweb.controller

import com.iub.posweb.model.OrdenCocinaEstado
import com.iub.posweb.dto.PedidoResponse
import com.iub.posweb.dto.ProductoResponse
import com.iub.posweb.dto.DetallePedidoResponse
import com.iub.posweb.dto.OrdenCocinaEstadoRequest
import com.iub.posweb.dto.OrdenCocinaResponse
import com.iub.posweb.service.OrdenCocinaService
import com.iub.posweb.model.OrdenCocina
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/cocina")
class OrdenCocinaController(
    private val service: OrdenCocinaService
) {
    @GetMapping("/ordenes")
    fun listar(@RequestParam(required = false) estado: OrdenCocinaEstado?): ResponseEntity<List<OrdenCocinaResponse>> {
        val ordenes = if (estado != null) service.listarPorEstado(estado) else service.listar()
        return ResponseEntity.ok(ordenes.map { toResponse(it) })
    }

    @GetMapping("/ordenes/pendientes")
    fun pendientes(): ResponseEntity<List<OrdenCocinaResponse>> {
        val ordenes = service.listarPendientes()
        return ResponseEntity.ok(ordenes.map { toResponse(it) })
    }

    @GetMapping("/historial")
    fun historial(): ResponseEntity<List<OrdenCocinaResponse>> {
        val ordenes = service.listarHistorial()
        return ResponseEntity.ok(ordenes.map { toResponse(it) })
    }

    @GetMapping("/ordenes/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<OrdenCocinaResponse> {
        val orden = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(orden))
    }

    @PatchMapping("/ordenes/{id}/estado")
    fun cambiarEstado(@PathVariable id: Long, @Valid @RequestBody request: OrdenCocinaEstadoRequest): ResponseEntity<OrdenCocinaResponse> {
        val orden = service.cambiarEstado(id, request.estado)
        return ResponseEntity.ok(toResponse(orden))
    }

    private fun toResponse(o: OrdenCocina) = OrdenCocinaResponse(
        id = o.id,
        pedido = o.pedido?.let { p ->
            PedidoResponse(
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
        },
        estado = o.estado.name,
        createdAt = o.createdAt,
        updatedAt = o.updatedAt
    )
}
