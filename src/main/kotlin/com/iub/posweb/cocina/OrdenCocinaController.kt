package com.iub.posweb.cocina

import com.iub.posweb.pedido.PedidoResponse
import com.iub.posweb.producto.ProductoResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/cocina")
class OrdenCocinaController(
    private val service: OrdenCocinaService
) {
    @GetMapping("/ordenes")
    fun listar(@RequestParam(required = false) estado: String?): ResponseEntity<List<OrdenCocinaResponse>> {
        val ordenes = when (estado?.uppercase()) {
            "PENDIENTE" -> service.listarPorEstado("PENDIENTE")
            "EN_PREPARACION" -> service.listarPorEstado("EN_PREPARACION")
            "LISTO" -> service.listarPorEstado("LISTO")
            else -> service.listar()
        }
        return ResponseEntity.ok(ordenes.map { toResponse(it) })
    }

    @GetMapping("/ordenes/pendientes")
    fun pendientes(): ResponseEntity<List<OrdenCocinaResponse>> {
        val ordenes = service.listarPendientes()
        return ResponseEntity.ok(ordenes.map { toResponse(it) })
    }

    @GetMapping("/ordenes/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<OrdenCocinaResponse> {
        val orden = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(orden))
    }

    @PatchMapping("/ordenes/{id}/estado")
    fun cambiarEstado(@PathVariable id: Long, @RequestBody request: OrdenCocinaEstadoRequest): ResponseEntity<OrdenCocinaResponse> {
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
                estado = p.estado,
                total = p.total,
                nota = p.nota,
                detalles = p.detalles.map { d ->
                    com.iub.posweb.pedido.DetallePedidoResponse(
                        id = d.id,
                        producto = d.producto?.let { prod ->
                            ProductoResponse(
                                id = prod.id,
                                nombre = prod.nombre,
                                descripcion = prod.descripcion,
                                precio = prod.precio,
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
        estado = o.estado
    )
}
