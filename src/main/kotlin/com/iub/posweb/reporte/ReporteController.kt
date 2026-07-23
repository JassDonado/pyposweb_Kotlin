package com.iub.posweb.reporte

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
}
