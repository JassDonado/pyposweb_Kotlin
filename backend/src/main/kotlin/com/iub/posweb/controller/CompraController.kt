package com.iub.posweb.controller

import com.iub.posweb.dto.CompraRequest
import com.iub.posweb.dto.CompraResponse
import com.iub.posweb.dto.CompraEstadoRequest
import com.iub.posweb.dto.DetalleCompraResponse
import com.iub.posweb.model.Compra
import com.iub.posweb.model.CompraEstado
import com.iub.posweb.service.CompraService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/api/compras")
class CompraController(
    private val service: CompraService
) {
    @GetMapping
    fun listar(@RequestParam(required = false) estado: CompraEstado?): ResponseEntity<List<CompraResponse>> {
        val compras = if (estado != null) service.listarPorEstado(estado) else service.listar()
        return ResponseEntity.ok(compras.map { toResponse(it) })
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<CompraResponse> {
        val compra = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(compra))
    }

    @GetMapping("/proveedor/{proveedorId}")
    fun listarPorProveedor(@PathVariable proveedorId: Long): ResponseEntity<List<CompraResponse>> {
        val compras = service.listarPorProveedor(proveedorId)
        return ResponseEntity.ok(compras.map { toResponse(it) })
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: CompraRequest): ResponseEntity<CompraResponse> {
        val compra = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(compra))
    }

    @PatchMapping("/{id}/estado")
    fun cambiarEstado(@PathVariable id: Long, @Valid @RequestBody request: CompraEstadoRequest): ResponseEntity<CompraResponse> {
        val compra = service.cambiarEstado(id, request)
        return ResponseEntity.ok(toResponse(compra))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    private fun toResponse(c: Compra) = CompraResponse(
        id = c.id,
        proveedorId = c.proveedor?.id,
        proveedorNombre = c.proveedor?.nombre,
        total = c.total,
        estado = c.estado.name,
        notas = c.notas,
        detalles = c.detalles.map { d ->
            DetalleCompraResponse(
                id = d.id,
                productoId = d.producto?.id,
                productoNombre = d.producto?.nombre,
                cantidad = d.cantidad,
                precioUnitario = d.precioUnitario,
                subtotal = d.subtotal
            )
        },
        createdAt = c.createdAt?.format(fmt),
        updatedAt = c.updatedAt?.format(fmt)
    )
}
