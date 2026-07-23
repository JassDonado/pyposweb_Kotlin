package com.iub.posweb.mesa

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/mesas")
class MesaController(
    private val service: MesaService
) {
    @GetMapping
    fun listar(@RequestParam(required = false) estado: String?): ResponseEntity<List<MesaResponse>> {
        val mesas = if (estado != null) service.listarPorEstado(estado.uppercase()) else service.listar()
        return ResponseEntity.ok(mesas.map { toResponse(it) })
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<MesaResponse> {
        val mesa = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(mesa))
    }

    @PostMapping
    fun crear(@RequestBody request: MesaRequest): ResponseEntity<MesaResponse> {
        val mesa = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(mesa))
    }

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @RequestBody request: MesaRequest): ResponseEntity<MesaResponse> {
        val mesa = service.actualizar(id, request)
        return ResponseEntity.ok(toResponse(mesa))
    }

    @PatchMapping("/{id}/estado")
    fun cambiarEstado(@PathVariable id: Long, @RequestBody request: MesaEstadoRequest): ResponseEntity<MesaResponse> {
        val mesa = service.cambiarEstado(id, request.estado)
        return ResponseEntity.ok(toResponse(mesa))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    private fun toResponse(m: Mesa) = MesaResponse(
        id = m.id,
        numero = m.numero,
        capacidad = m.capacidad,
        estado = m.estado
    )
}
