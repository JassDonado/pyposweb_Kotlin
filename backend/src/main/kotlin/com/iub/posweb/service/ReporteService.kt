package com.iub.posweb.service

import com.iub.posweb.dto.VentaDiariaResponse
import com.iub.posweb.dto.VentaPorMetodoPagoResponse
import com.iub.posweb.dto.ProductoMasVendidoResponse
import com.iub.posweb.dto.ClienteFrecuenteResponse
import com.iub.posweb.dto.IngresoMensualResponse
import com.iub.posweb.model.Factura
import com.iub.posweb.model.MetodoPago
import com.iub.posweb.repository.FacturaRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

@Service
class ReporteService(
    private val facturaRepository: FacturaRepository
) {
    fun ventasDiarias(): VentaDiariaResponse {
        val hoy = LocalDate.now()
        val inicio = hoy.atStartOfDay()
        val fin = hoy.atTime(LocalTime.MAX)
        val total = facturaRepository.sumTotalByCreatedAtBetween(inicio, fin)
        val cantidad = facturaRepository.countByCreatedAtBetween(inicio, fin)
        return VentaDiariaResponse(hoy.toString(), total, cantidad)
    }

    fun ventasPorFecha(inicio: LocalDate, fin: LocalDate): List<VentaDiariaResponse> {
        val resultados = mutableListOf<VentaDiariaResponse>()
        var fecha = inicio
        while (!fecha.isAfter(fin)) {
            val inicioDia = fecha.atStartOfDay()
            val finDia = fecha.atTime(LocalTime.MAX)
            val total = facturaRepository.sumTotalByCreatedAtBetween(inicioDia, finDia)
            val cantidad = facturaRepository.countByCreatedAtBetween(inicioDia, finDia)
            resultados.add(VentaDiariaResponse(fecha.toString(), total, cantidad))
            fecha = fecha.plusDays(1)
        }
        return resultados
    }

    fun ingresosPorMetodoPago(inicio: LocalDate?, fin: LocalDate?): List<VentaPorMetodoPagoResponse> {
        val inicioFecha = (inicio ?: LocalDate.now().minusDays(30)).atStartOfDay()
        val finFecha = (fin ?: LocalDate.now()).atTime(LocalTime.MAX)
        val resultados = facturaRepository.totalPorMetodoPago(inicioFecha, finFecha)
        return resultados.map { row ->
            VentaPorMetodoPagoResponse(
                metodoPago = (row[0] as MetodoPago).name,
                total = row[1] as BigDecimal
            )
        }
    }

    fun productosMasVendidos(): List<ProductoMasVendidoResponse> =
        agregarProductos(facturaRepository.findAll())

    fun productosPorFecha(inicio: LocalDate, fin: LocalDate): List<ProductoMasVendidoResponse> {
        val inicioFecha = inicio.atStartOfDay()
        val finFecha = fin.atTime(LocalTime.MAX)
        return agregarProductos(facturaRepository.findByCreatedAtBetween(inicioFecha, finFecha))
    }

    private fun agregarProductos(facturas: List<Factura>): List<ProductoMasVendidoResponse> {
        val productoMap = mutableMapOf<Long, ProductoMasVendidoResponse>()

        facturas.forEach { factura ->
            factura.pedido?.detalles?.forEach { detalle ->
                val producto = detalle.producto ?: return@forEach
                val id = producto.id ?: return@forEach
                val existente = productoMap.getOrPut(id) {
                    ProductoMasVendidoResponse(
                        productoId = id,
                        productoNombre = producto.nombre,
                        cantidadVendida = 0L,
                        totalIngresos = BigDecimal.ZERO
                    )
                }
                productoMap[id] = existente.copy(
                    cantidadVendida = existente.cantidadVendida + detalle.cantidad.toLong(),
                    totalIngresos = existente.totalIngresos.add(detalle.subtotal)
                )
            }
        }
        return productoMap.values.sortedByDescending { it.cantidadVendida }
    }

    fun clientesFrecuentes(): List<ClienteFrecuenteResponse> =
        facturaRepository.clientesFrecuentes().map { row ->
            ClienteFrecuenteResponse(
                clienteId = row[0] as Long?,
                nombre = row[1] as String?,
                email = row[2] as String?,
                cantidadPedidos = row[3] as Long,
                totalComprado = row[4] as BigDecimal
            )
        }

    fun ingresosMensuales(): List<IngresoMensualResponse> =
        facturaRepository.ingresosMensuales().map { row ->
            IngresoMensualResponse(
                anio = (row[0] as Number).toInt(),
                mes = (row[1] as Number).toInt(),
                total = row[2] as BigDecimal,
                cantidadPedidos = row[3] as Long
            )
        }
}
