package com.iub.posweb.controller

import com.iub.posweb.dto.InventarioRequest
import com.iub.posweb.dto.InventarioResponse
import com.iub.posweb.dto.MovimientoInventarioRequest
import com.iub.posweb.service.InventarioService
import com.iub.posweb.model.Inventario
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/api/inventario")
class InventarioController(
    private val service: InventarioService
) {
    @GetMapping
    fun listar(): ResponseEntity<List<InventarioResponse>> {
        val items = service.listar().map { toResponse(it) }
        return ResponseEntity.ok(items)
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<InventarioResponse> {
        val item = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(item))
    }

    @GetMapping("/producto/{productoId}")
    fun obtenerPorProducto(@PathVariable productoId: Long): ResponseEntity<InventarioResponse> {
        val item = service.obtenerPorProductoId(productoId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(toResponse(item))
    }

    @GetMapping("/bajo-stock")
    fun bajoStock(): ResponseEntity<List<InventarioResponse>> {
        val items = service.listarBajoStock()
        return ResponseEntity.ok(items.map { toResponse(it) })
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: InventarioRequest): ResponseEntity<InventarioResponse> {
        val item = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(item))
    }

    @PutMapping("/{id}/stock")
    fun actualizarStock(@PathVariable id: Long, @RequestBody cantidad: BigDecimal): ResponseEntity<InventarioResponse> {
        val item = service.actualizarStock(id, cantidad)
        return ResponseEntity.ok(toResponse(item))
    }

    @PostMapping("/movimiento")
    fun registrarMovimiento(@Valid @RequestBody request: MovimientoInventarioRequest): ResponseEntity<MutableMap<String, Any?>> {
        val movimiento = service.registrarMovimiento(request)
        val response = mutableMapOf<String, Any?>(
            "id" to movimiento.id,
            "tipo" to movimiento.tipo.name,
            "cantidad" to movimiento.cantidad,
            "motivo" to movimiento.motivo,
            "inventarioId" to movimiento.inventario?.id,
            "productoNombre" to movimiento.inventario?.producto?.nombre
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    private fun toResponse(i: Inventario) = InventarioResponse(
        id = i.id,
        productoId = i.producto?.id,
        productoNombre = i.producto?.nombre,
        cantidad = i.cantidad,
        cantidadMinima = i.cantidadMinima,
        proveedorId = i.proveedor?.id,
        proveedorNombre = i.proveedor?.nombre
    )
}
