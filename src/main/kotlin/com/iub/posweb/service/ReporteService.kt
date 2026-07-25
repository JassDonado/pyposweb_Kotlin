package com.iub.posweb.service

import com.iub.posweb.dto.VentaDiariaResponse
import com.iub.posweb.dto.VentaPorMetodoPagoResponse
import com.iub.posweb.dto.ProductoMasVendidoResponse
import com.iub.posweb.model.MetodoPago
import com.iub.posweb.model.PedidoEstado
import com.iub.posweb.repository.FacturaRepository
import com.iub.posweb.repository.PedidoRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Service
class ReporteService(
    private val facturaRepository: FacturaRepository,
    private val pedidoRepository: PedidoRepository
) {
    fun ventasDiarias(): VentaDiariaResponse {
        val hoy = LocalDate.now()
        val inicio = hoy.atStartOfDay()
        val fin = hoy.atTime(LocalTime.MAX)
        val total = facturaRepository.sumTotalByCreatedAtBetween(inicio, fin)
        val cantidad = pedidoRepository.findByEstado(PedidoEstado.FACTURADO).filter {
            it.createdAt?.toLocalDate() == hoy
        }.size.toLong()
        return VentaDiariaResponse(hoy.toString(), total, cantidad)
    }

    fun ventasPorFecha(inicio: LocalDate, fin: LocalDate): List<VentaDiariaResponse> {
        val resultados = mutableListOf<VentaDiariaResponse>()
        var fecha = inicio
        while (!fecha.isAfter(fin)) {
            val inicioDia = fecha.atStartOfDay()
            val finDia = fecha.atTime(LocalTime.MAX)
            val total = facturaRepository.sumTotalByCreatedAtBetween(inicioDia, finDia)
            val cantidad = pedidoRepository.findByEstado(PedidoEstado.FACTURADO).filter {
                it.createdAt?.toLocalDate() == fecha
            }.size.toLong()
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

    fun productosMasVendidos(): List<ProductoMasVendidoResponse> {
        val pedidos = pedidoRepository.findByEstado(PedidoEstado.FACTURADO)
        val productoMap = mutableMapOf<Long, ProductoMasVendidoResponse>()

        pedidos.forEach { pedido ->
            pedido.detalles.forEach { detalle ->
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
}
