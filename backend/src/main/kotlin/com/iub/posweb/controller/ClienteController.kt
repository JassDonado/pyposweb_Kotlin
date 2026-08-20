package com.iub.posweb.controller

import com.iub.posweb.dto.ClienteHistorialResponse
import com.iub.posweb.dto.ClienteRequest
import com.iub.posweb.dto.ClienteResponse
import com.iub.posweb.service.ClienteService
import com.iub.posweb.model.Cliente
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/clientes")
class ClienteController(
    private val service: ClienteService
) {
    @GetMapping
    fun listar(@RequestParam(required = false) q: String?): ResponseEntity<List<ClienteResponse>> {
        val clientes = if (!q.isNullOrBlank()) {
            service.buscar(q).map { toResponse(it) }
        } else {
            service.listar().map { toResponse(it) }
        }
        return ResponseEntity.ok(clientes)
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<ClienteResponse> {
        val cliente = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(cliente))
    }

    @GetMapping("/{id}/historial")
    fun historial(@PathVariable id: Long): ResponseEntity<ClienteHistorialResponse> {
        return ResponseEntity.ok(service.historial(id))
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: ClienteRequest): ResponseEntity<ClienteResponse> {
        val cliente = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(cliente))
    }

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @Valid @RequestBody request: ClienteRequest): ResponseEntity<ClienteResponse> {
        val cliente = service.actualizar(id, request)
        return ResponseEntity.ok(toResponse(cliente))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    private fun toResponse(c: Cliente) = ClienteResponse(
        id = c.id,
        nombre = c.nombre,
        telefono = c.telefono,
        email = c.email,
        direccion = c.direccion
    )
}
