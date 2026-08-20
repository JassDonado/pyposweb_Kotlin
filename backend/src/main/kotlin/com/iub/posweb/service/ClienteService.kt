package com.iub.posweb.service

import com.iub.posweb.dto.ClienteHistorialResponse
import com.iub.posweb.dto.ClienteRequest
import com.iub.posweb.dto.ClienteResponse
import com.iub.posweb.dto.FacturaHistorialResponse
import com.iub.posweb.dto.PedidoHistorialResponse
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.Cliente
import com.iub.posweb.model.FacturaEstado
import com.iub.posweb.repository.ClienteRepository
import com.iub.posweb.repository.FacturaRepository
import com.iub.posweb.repository.PedidoRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class ClienteService(
    private val repository: ClienteRepository,
    private val pedidoRepository: PedidoRepository,
    private val facturaRepository: FacturaRepository
) {
    fun listar(): List<Cliente> = repository.findAll()

    fun buscar(q: String): List<Cliente> =
        repository.findByNombreContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q)

    fun obtenerPorId(id: Long): Cliente =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Cliente no encontrado con id: $id") }

    fun crear(request: ClienteRequest): Cliente {
        val cliente = Cliente().apply {
            nombre = request.nombre
            telefono = request.telefono
            email = request.email
            direccion = request.direccion
        }
        return repository.save(cliente)
    }

    fun actualizar(id: Long, request: ClienteRequest): Cliente {
        val cliente = obtenerPorId(id)
        cliente.apply {
            nombre = request.nombre
            telefono = request.telefono
            email = request.email
            direccion = request.direccion
        }
        return repository.save(cliente)
    }

    fun eliminar(id: Long) {
        val cliente = obtenerPorId(id)
        repository.delete(cliente)
    }

    fun historial(id: Long): ClienteHistorialResponse {
        val cliente = obtenerPorId(id)
        val pedidos = pedidoRepository.findByClienteIdOrderByCreatedAtDesc(id)
        val facturas = facturaRepository.findByPedidoClienteId(id)

        val totalComprado = facturas
            .filter { it.estado == FacturaEstado.PAGADA }
            .fold(BigDecimal.ZERO) { acumulado, factura -> acumulado.add(factura.total) }

        return ClienteHistorialResponse(
            cliente = ClienteResponse(
                id = cliente.id,
                nombre = cliente.nombre,
                telefono = cliente.telefono,
                email = cliente.email,
                direccion = cliente.direccion
            ),
            cantidadPedidos = pedidos.size.toLong(),
            totalComprado = totalComprado,
            ultimaVisita = pedidos.firstOrNull()?.createdAt,
            pedidos = pedidos.map { p ->
                PedidoHistorialResponse(
                    id = p.id,
                    estado = p.estado.name,
                    total = p.total,
                    mesaNumero = p.mesa?.numero,
                    fecha = p.createdAt
                )
            },
            facturas = facturas.map { f ->
                FacturaHistorialResponse(
                    id = f.id,
                    numero = f.id?.let { "FAC-%04d".format(it) } ?: "",
                    estado = f.estado.name,
                    metodoPago = f.metodoPago.name,
                    total = f.total,
                    fecha = f.createdAt
                )
            }
        )
    }
}
