package com.iub.posweb.util

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

@Component
class JwtUtil(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration}") private val expiration: Long
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

    fun generateToken(usuarioId: Long, email: String, rol: String): String {
        return Jwts.builder()
            .subject(email)
            .claim("usuarioId", usuarioId)
            .claim("rol", rol)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + expiration))
            .signWith(key)
            .compact()
    }

    fun extractClaims(token: String): Claims {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
    }

    fun isTokenValid(token: String): Boolean {
        return try {
            extractClaims(token)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun extractEmail(token: String): String = extractClaims(token).subject

    fun extractRol(token: String): String = extractClaims(token).get("rol", String::class.java)

    fun extractUsuarioId(token: String): Long {
        val claim = extractClaims(token).get("usuarioId")
        return when (claim) {
            is Long -> claim
            is Int -> claim.toLong()
            else -> throw IllegalArgumentException("Claim 'usuarioId' inválido en el token")
        }
    }
}
