package com.iub.posweb.config

import com.iub.posweb.model.MesaEstado
import com.iub.posweb.model.RolUsuario
import com.iub.posweb.model.Categoria
import com.iub.posweb.repository.CategoriaRepository
import com.iub.posweb.model.Mesa
import com.iub.posweb.repository.MesaRepository
import com.iub.posweb.model.Usuario
import com.iub.posweb.repository.UsuarioRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class DataInitializer(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoder: PasswordEncoder,
    private val categoriaRepository: CategoriaRepository,
    private val mesaRepository: MesaRepository
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        if (usuarioRepository.count() == 0L) {
            val admin = Usuario().apply {
                nombre = "Administrador"
                email = "admin@posweb.com"
                password = passwordEncoder.encode("admin123")
                rol = RolUsuario.ADMIN
            }
            usuarioRepository.save(admin)

            val cajero = Usuario().apply {
                nombre = "Cajero"
                email = "cajero@posweb.com"
                password = passwordEncoder.encode("cajero123")
                rol = RolUsuario.CAJERO
            }
            usuarioRepository.save(cajero)

            val mesero = Usuario().apply {
                nombre = "Mesero"
                email = "mesero@posweb.com"
                password = passwordEncoder.encode("mesero123")
                rol = RolUsuario.MESERO
            }
            usuarioRepository.save(mesero)
        }

        if (categoriaRepository.count() == 0L) {
            val comidas = Categoria().apply {
                nombre = "Comidas"
                descripcion = "Platos de comida"
            }
            categoriaRepository.save(comidas)

            val bebidas = Categoria().apply {
                nombre = "Bebidas"
                descripcion = "Bebidas y refrescos"
            }
            categoriaRepository.save(bebidas)

            val postres = Categoria().apply {
                nombre = "Postres"
                descripcion = "Postres y dulces"
            }
            categoriaRepository.save(postres)
        }

        if (mesaRepository.count() == 0L) {
            for (i in 1..10) {
                val mesa = Mesa().apply {
                    numero = i.toString()
                    capacidad = if (i <= 4) 2 else 4
                    estado = MesaEstado.DISPONIBLE
                }
                mesaRepository.save(mesa)
            }
        }
    }
}
