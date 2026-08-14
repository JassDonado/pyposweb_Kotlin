package com.iub.posweb.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "categorias")
class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(nullable = false, length = 100)
    var nombre: String = ""

    var descripcion: String? = null

    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime? = null

    @PrePersist
    fun prePersist() {
        createdAt = LocalDateTime.now()
    }
}
