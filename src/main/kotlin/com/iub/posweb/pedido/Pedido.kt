package com.iub.posweb.pedido

import com.iub.posweb.cliente.Cliente
import com.iub.posweb.mesa.Mesa
import com.iub.posweb.usuario.Usuario
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "pedidos")
class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "mesa_id")
    var mesa: Mesa? = null

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    var usuario: Usuario? = null

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id")
    var cliente: Cliente? = null

    @Column(nullable = false, length = 20)
    var estado: String = "PENDIENTE"

    @Column(nullable = false, precision = 10, scale = 2)
    var total: BigDecimal = BigDecimal.ZERO

    var nota: String? = null

    @OneToMany(mappedBy = "pedido", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    var detalles: MutableList<DetallePedido> = mutableListOf()

    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime? = null

    @Column(name = "updated_at")
    var updatedAt: LocalDateTime? = null

    @PrePersist
    fun prePersist() {
        createdAt = LocalDateTime.now()
        updatedAt = LocalDateTime.now()
    }

    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }
}
