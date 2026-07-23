package com.iub.posweb.config

import com.iub.posweb.menu.Categoria
import com.iub.posweb.menu.CategoriaRepository
import com.iub.posweb.mesa.Mesa
import com.iub.posweb.mesa.MesaRepository
import com.iub.posweb.usuario.Usuario
import com.iub.posweb.usuario.UsuarioRepository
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
                rol = "ADMIN"
            }
            usuarioRepository.save(admin)

            val cajero = Usuario().apply {
                nombre = "Cajero"
                email = "cajero@posweb.com"
                password = passwordEncoder.encode("cajero123")
                rol = "CAJERO"
            }
            usuarioRepository.save(cajero)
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
                    capacidad =             if (i <= 4L) 2 else 4
                    estado = "DISPONIBLE"
                }
                mesaRepository.save(mesa)
            }
        }
    }
}
