package com.iub.posweb.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDateTime

data class ClienteRequest(
    @field:NotBlank(message = "Nombre es obligatorio")
    @field:Size(min = 2, max = 150)
    val nombre: String,

    @field:Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    val telefono: String? = null,

    @field:Email(message = "Email inválido")
    @field:Size(max = 100, message = "El email no puede superar 100 caracteres")
    val email: String? = null,

    @field:Size(max = 200, message = "La dirección no puede superar 200 caracteres")
    val direccion: String? = null
)

data class ClienteResponse(
    val id: Long?,
    val nombre: String,
    val telefono: String?,
    val email: String?,
    val direccion: String?
)

data class PedidoHistorialResponse(
    val id: Long?,
    val estado: String,
    val total: BigDecimal,
    val mesaNumero: String?,
    val fecha: LocalDateTime?
)

data class FacturaHistorialResponse(
    val id: Long?,
    val numero: String,
    val estado: String,
    val metodoPago: String,
    val total: BigDecimal,
    val fecha: LocalDateTime?
)

data class ClienteHistorialResponse(
    val cliente: ClienteResponse,
    val cantidadPedidos: Long,
    val totalComprado: BigDecimal,
    val ultimaVisita: LocalDateTime?,
    val pedidos: List<PedidoHistorialResponse>,
    val facturas: List<FacturaHistorialResponse>
)
