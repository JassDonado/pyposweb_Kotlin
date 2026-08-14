package com.iub.posweb.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "mesas")
class Mesa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(nullable = false, unique = true, length = 10)
    var numero: String = ""

    @Column(nullable = false)
    var capacidad: Int = 4

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var estado: MesaEstado = MesaEstado.DISPONIBLE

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
