package com.iub.posweb.controller

import com.iub.posweb.dto.VentaDiariaResponse
import com.iub.posweb.dto.VentaPorMetodoPagoResponse
import com.iub.posweb.dto.ProductoMasVendidoResponse
import com.iub.posweb.dto.ClienteFrecuenteResponse
import com.iub.posweb.dto.IngresoMensualResponse
import com.iub.posweb.service.ReporteService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/reportes")
class ReporteController(
    private val service: ReporteService
) {
    @GetMapping("/ventas-diarias")
    fun ventasDiarias(): ResponseEntity<VentaDiariaResponse> {
        return ResponseEntity.ok(service.ventasDiarias())
    }

    @GetMapping("/ventas-por-fecha")
    fun ventasPorFecha(
        @RequestParam inicio: String,
        @RequestParam fin: String
    ): ResponseEntity<List<VentaDiariaResponse>> {
        val inicioDate = LocalDate.parse(inicio)
        val finDate = LocalDate.parse(fin)
        return ResponseEntity.ok(service.ventasPorFecha(inicioDate, finDate))
    }

    @GetMapping("/ingresos-por-metodo-pago")
    fun ingresosPorMetodoPago(
        @RequestParam(required = false) inicio: String?,
        @RequestParam(required = false) fin: String?
    ): ResponseEntity<List<VentaPorMetodoPagoResponse>> {
        val inicioDate = inicio?.let { LocalDate.parse(it) }
        val finDate = fin?.let { LocalDate.parse(it) }
        return ResponseEntity.ok(service.ingresosPorMetodoPago(inicioDate, finDate))
    }

    @GetMapping("/productos-mas-vendidos")
    fun productosMasVendidos(): ResponseEntity<List<ProductoMasVendidoResponse>> {
        return ResponseEntity.ok(service.productosMasVendidos())
    }

    @GetMapping("/productos-por-fecha")
    fun productosPorFecha(
        @RequestParam inicio: String,
        @RequestParam fin: String
    ): ResponseEntity<List<ProductoMasVendidoResponse>> {
        val inicioDate = LocalDate.parse(inicio)
        val finDate = LocalDate.parse(fin)
        return ResponseEntity.ok(service.productosPorFecha(inicioDate, finDate))
    }

    @GetMapping("/clientes-frecuentes")
    fun clientesFrecuentes(): ResponseEntity<List<ClienteFrecuenteResponse>> {
        return ResponseEntity.ok(service.clientesFrecuentes())
    }

    @GetMapping("/ingresos-mensuales")
    fun ingresosMensuales(): ResponseEntity<List<IngresoMensualResponse>> {
        return ResponseEntity.ok(service.ingresosMensuales())
    }
}
