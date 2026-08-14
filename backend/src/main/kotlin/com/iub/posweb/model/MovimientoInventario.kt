package com.iub.posweb.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "inventario_movimientos")
class MovimientoInventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventario_id", nullable = false)
    var inventario: Inventario? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var tipo: TipoMovimiento = TipoMovimiento.ENTRADA

    @Column(nullable = false, precision = 10, scale = 2)
    var cantidad: BigDecimal = BigDecimal.ZERO

    var motivo: String? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    var usuario: Usuario? = null

    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime? = null

    @PrePersist
    fun prePersist() {
        createdAt = LocalDateTime.now()
    }
}
