package com.iub.posweb.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "ordenes_cocina")
class OrdenCocina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    var pedido: Pedido? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var estado: OrdenCocinaEstado = OrdenCocinaEstado.PENDIENTE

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
