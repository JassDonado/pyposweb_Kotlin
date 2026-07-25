package com.iub.posweb.controller

import com.iub.posweb.dto.ProveedorRequest
import com.iub.posweb.dto.ProveedorResponse
import com.iub.posweb.service.ProveedorService
import com.iub.posweb.model.Proveedor
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/proveedores")
class ProveedorController(
    private val service: ProveedorService
) {
    @GetMapping
    fun listar(): ResponseEntity<List<ProveedorResponse>> {
        val proveedores = service.listar().map { toResponse(it) }
        return ResponseEntity.ok(proveedores)
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<ProveedorResponse> {
        val proveedor = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(proveedor))
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: ProveedorRequest): ResponseEntity<ProveedorResponse> {
        val proveedor = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(proveedor))
    }

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @Valid @RequestBody request: ProveedorRequest): ResponseEntity<ProveedorResponse> {
        val proveedor = service.actualizar(id, request)
        return ResponseEntity.ok(toResponse(proveedor))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    private fun toResponse(p: Proveedor) = ProveedorResponse(
        id = p.id,
        nombre = p.nombre,
        contacto = p.contacto,
        telefono = p.telefono,
        email = p.email,
        direccion = p.direccion
    )
}
