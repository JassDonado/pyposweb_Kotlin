# POSWEB - Documentación Técnica del Backend

---

## 1. Arquitectura del Proyecto (Capas)

El proyecto está estructurado en **6 capas principales**, siguiendo el patrón **Arquitectura en Capas (Layered Architecture)**:

```
┌─────────────────────────────────────────────────┐
│           CAPA DE PRESENTACIÓN                  │
│          (Controllers / REST API)               │
├─────────────────────────────────────────────────┤
│           CAPA DE TRANSFERENCIA                 │
│              (DTOs)                             │
├─────────────────────────────────────────────────┤
│           CAPA DE NEGOCIO                       │
│             (Services)                          │
├─────────────────────────────────────────────────┤
│           CAPA DE ACCESO A DATOS                │
│           (Repositories / JPA)                  │
├─────────────────────────────────────────────────┤
│           CAPA DE MODELO                        │
│            (Entities / Tablas)                  │
├─────────────────────────────────────────────────┤
│           CAPAS TRANSVERSALES                   │
│   (Security / Exception / Config / Util)        │
└─────────────────────────────────────────────────┘
```

### Detalle de cada capa:

#### Capa 1: Modelo (Entities)
**Ubicación:** `src/main/kotlin/com/iub/posweb/{modulo}/*.kt`
**Propósito:** Representa las tablas de la base de datos como objetos Java/Kotlin.
**Tecnología:** JPA (Java Persistence API) con Hibernate.
**Ejemplo:**
```kotlin
@Entity
@Table(name = "usuarios")
class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(nullable = false, length = 100)
    var nombre: String = ""
}
```
**Archivos:** `Usuario.kt`, `Cliente.kt`, `Mesa.kt`, `Categoria.kt`, `Producto.kt`, `Pedido.kt`, `DetallePedido.kt`, `OrdenCocina.kt`, `Factura.kt`, `Inventario.kt`, `MovimientoInventario.kt`, `Proveedor.kt`

#### Capa 2: Repositorios (Acceso a Datos / DAO)
**Ubicación:** `src/main/kotlin/com/iub/posweb/{modulo}/*Repository.kt`
**Propósito:** Proporciona métodos para acceder y manipular la base de datos (CRUD).
**Tecnología:** Spring Data JPA.
**Ejemplo:**
```kotlin
interface UsuarioRepository : JpaRepository<Usuario, Long> {
    fun findByEmail(email: String): Optional<Usuario>
    fun existsByEmail(email: String): Boolean
}
```
Spring Data JPA implementa automáticamente los métodos como `findAll()`, `findById()`, `save()`, `delete()` sin necesidad de escribir SQL.

#### Capa 3: Servicios (Negocio)
**Ubicación:** `src/main/kotlin/com/iub/posweb/{modulo}/*Service.kt`
**Propósito:** Contiene la lógica de negocio de la aplicación. Orquesta las operaciones entre repositorios y aplica reglas de negocio.
**Ejemplo de regla de negocio:**
```kotlin
// Al crear un pedido, calcular total y crear orden de cocina automáticamente
@Transactional
fun crear(request: PedidoRequest): Pedido {
    // validar existencia de usuario, mesa, cliente
    // calcular total = suma(productos × cantidades)
    // crear detalles del pedido
    // guardar pedido
    // crear orden de cocina automaticamente con estado "PENDIENTE"
    return repository.save(pedido)
}
```

#### Capa 4: Controladores (Presentación / API)
**Ubicación:** `src/main/kotlin/com/iub/posweb/{modulo}/*Controller.kt`
**Propósito:** Expone los endpoints REST. Recibe peticiones HTTP y devuelve respuestas JSON.
**Ejemplo:**
```kotlin
@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(private val service: UsuarioService) {

    @GetMapping
    fun listar(): ResponseEntity<List<UsuarioResponse>> {
        val usuarios = service.listar().map { toResponse(it) }
        return ResponseEntity.ok(usuarios)
    }

    @PostMapping
    fun crear(@RequestBody request: UsuarioRequest): ResponseEntity<UsuarioResponse> {
        val usuario = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(usuario))
    }
}
```

#### Capa 5: DTOs (Transferencia)
**Ubicación:** `src/main/kotlin/com/iub/posweb/{modulo}/*DTO.kt`
**Propósito:** Define los objetos que viajan entre el cliente y el servidor.
**Explicación detallada:** Ver sección 3.

#### Capa 6: Capas Transversales
- **Security:** Autenticación JWT + Spring Security
- **Exception:** Manejo global de errores
- **Config:** Configuraciones (CORS, datos iniciales)

---

## 2. ¿Qué es una Tabla?

### Concepto general
Una **tabla** es la estructura fundamental de una base de datos relacional. Está compuesta por:
- **Filas (registros):** Cada fila representa un elemento (ej: un usuario, un producto).
- **Columnas (campos):** Cada columna representa un atributo (ej: nombre, email, precio).

### En nuestro proyecto
Cada **entidad JPA** (`@Entity`) se mapea a una tabla en la base de datos SQLite. Ejemplo:

```
TABLA: usuarios
┌─────┬──────────────────┬──────────────────────┬──────────┬────────┐
│ id  │ nombre           │ email                │ rol      │ activo │
├─────┼──────────────────┼──────────────────────┼──────────┼────────┤
│ 1   │ Administrador    │ admin@posweb.com     │ ADMIN    │ true   │
│ 2   │ Cajero           │ cajero@posweb.com    │ CAJERO   │ true   │
└─────┴──────────────────┴──────────────────────┴──────────┴────────┘
```

### Relaciones entre tablas

Nuestro proyecto usa **4 tipos de relaciones**:

| Relación | Descripción | Ejemplo |
|----------|-------------|---------|
| `@OneToMany` | Una categoría tiene muchos productos | Categoria 1→* Producto |
| `@ManyToOne` | Muchos productos pertenecen a una categoría | Producto *→1 Categoria |
| `@OneToOne` | Un pedido tiene una orden de cocina | Pedido 1→1 OrdenCocina |
| `@ManyToMany` | (No usado en este proyecto) | |

**Ejemplo en código:**
```kotlin
// Un pedido tiene MUCHOS detalles
@OneToMany(mappedBy = "pedido", cascade = [CascadeType.ALL])
var detalles: MutableList<DetallePedido> = mutableListOf()

// MUCHOS detalles pertenecen a UN pedido
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "pedido_id", nullable = false)
var pedido: Pedido? = null
```

### Llaves
- **Primary Key (PK):** `@Id` — Identificador único de cada fila (ej: `id` en todas las tablas).
- **Foreign Key (FK):** `@JoinColumn` — Referencia a la PK de otra tabla (ej: `categoria_id` en productos → `id` en categorias).

### Cardinalidad del proyecto

```
categorias ──1──→N── productos
usuarios   ──1──→N── pedidos
mesas      ──1──→N── pedidos
clientes   ──1──→N── pedidos
pedidos    ──1──→N── detalle_pedido
productos  ──1──→N── detalle_pedido
pedidos    ──1──→1── ordenes_cocina
pedidos    ──1──→1── facturas
productos  ──1──→1── inventario
inventario ──1──→N── inventario_movimientos
```

---

## 3. ¿Qué es un DTO?

### Definición
**DTO** (Data Transfer Object) es un objeto que se utiliza para **transferir datos** entre el cliente (Postman/navegador) y el servidor, sin exponer la estructura interna de la base de datos.

### ¿Por qué se usan DTOs?

1. **Seguridad:** No se envía la contraseña del usuario en las respuestas.
2. **Control:** Se envía solo la información necesaria, no toda la entidad.
3. **Desacoplamiento:** Los cambios en la base de datos no afectan al cliente.
4. **Validación:** Se pueden agregar reglas de validación en los DTO de entrada.

### Ejemplo en el proyecto

**Entidad (lo que guarda la BD):**
```kotlin
class Usuario {
    var id: Long? = null
    var nombre: String = ""
    var email: String = ""
    var password: String = ""   // ← No debe enviarse al frontend
    var rol: String = "CAJERO"
    var activo: Boolean = true
    var createdAt: LocalDateTime? = null
    var updatedAt: LocalDateTime? = null
}
```

**DTO Request (lo que recibe el servidor):**
```kotlin
data class UsuarioRequest(
    val nombre: String,
    val email: String,
    val password: String,     // ← Solo para crear/actualizar
    val rol: String = "CAJERO"
)
```

**DTO Response (lo que devuelve el servidor):**
```kotlin
data class UsuarioResponse(
    val id: Long?,
    val nombre: String,
    val email: String,
    val rol: String,
    val activo: Boolean        // ← Sin password, sin fechas internas
)
```

### Tipos de DTOs en el proyecto

Cada módulo tiene dos tipos de DTO:

| Tipo | Propósito | Ejemplo |
|------|-----------|---------|
| `XxxRequest` | Datos de entrada (POST/PUT) | `PedidoRequest` contiene `items`, `usuarioId`, `mesaId` |
| `XxxResponse` | Datos de salida (GET/POST) | `PedidoResponse` contiene `detalles`, `total`, `estado` |

### Diferencia entre Entity y DTO

| Característica | Entity | DTO |
|----------------|--------|-----|
| Anotaciones JPA | Sí (`@Entity`, `@Table`, `@Column`) | No |
| Relaciones | Sí (`@OneToMany`, `@ManyToOne`) | No, solo IDs referenciados |
| Ciclo de vida | Gestionado por Hibernate | Objeto plano (data class) |
| Mutabilidad | Mutable (var) | Inmutable (val en data class) |
| Persistencia | Se guarda en BD | Solo viaja en la red |

---

## 4. ¿Cómo funciona Exception.kt (GlobalExceptionHandler)?

### Ubicación
`src/main/kotlin/com/iub/posweb/exception/GlobalExceptionHandler.kt`

### Propósito
Centralizar el manejo de errores para que **todos los controladores** devuelvan respuestas consistentes cuando ocurre un error, en lugar de mostrar errores técnicos (stack traces) al cliente.

### ¿Cómo funciona?

```kotlin
@RestControllerAdvice   // ← Intercepta TODAS las excepciones de TODOS los controladores
class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException::class)  // ← Captura RuntimeException
    fun handleRuntimeException(ex: RuntimeException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            mensaje = ex.message ?: "Error interno",
            timestamp = LocalDateTime.now()
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error)  // → 400
    }

    @ExceptionHandler(Exception::class)  // ← Captura cualquier otra excepción
    fun handleException(ex: Exception): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            mensaje = "Error interno del servidor",
            timestamp = LocalDateTime.now()
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error)  // → 500
    }
}
```

### Flujo de un error

```
Cliente (Postman)                        Servidor
      │                                      │
      │  GET /api/usuarios/999               │
      │─────────────────────────────────────>│
      │                                      │
      │                     UsuarioController │
      │                        │              │
      │                   UsuarioService      │
      │                        │              │
      │              repository.findById(999) │
      │                        │              │
      │              No encuentra → throw     │
      │         RuntimeException("Usuario no  │
      │           encontrado con id: 999")    │
      │                        │              │
      │         GlobalExceptionHandler        │
      │         Captura la excepción          │
      │         Crea ErrorResponse            │
      │                        │              │
      │  HTTP 400                             │
      │  {                                    │
      │    "mensaje": "Usuario no encontrado  │
      │                 con id: 999",         │
      │    "timestamp": "2026-07-22T..."      │
      │  }                                    │
      │<─────────────────────────────────────│
```

### Ventajas
- **Respuestas uniformes:** Todos los errores tienen el mismo formato JSON.
- **Código más limpio:** Los servicios solo lanzan excepciones con `throw`, no manejan respuestas HTTP.
- **Separación de responsabilidades:** Los controladores se enfocan en rutas, no en errores.

---

## 5. ¿Qué es un Bearer Token?

### Definición
Un **Bearer Token** es un mecanismo de autenticación donde el cliente envía un token en el header `Authorization` para acceder a recursos protegidos.

### Formato
```
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJh...
```

### ¿Cómo funciona en nuestro proyecto?

#### 1. Login (obtener el token)
```
POST /api/auth/login
Body: {"email": "admin@posweb.com", "password": "admin123"}

Respuesta:
{
  "token": "eyJhbGciOiJIUzUxMiJ...",
  "tipo": "Bearer",
  "usuarioId": 1,
  "nombre": "Administrador",
  "email": "admin@posweb.com",
  "rol": "ADMIN"
}
```

#### 2. Usar el token en peticiones protegidas
```
GET /api/pedidos
Authorization: Bearer eyJhbGciOiJIUzUxMiJ...
```

### Componentes del JWT (JSON Web Token)

Un JWT tiene **3 partes** separadas por puntos (`.`):

```
TOKEN:  eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbiI... .gPlC5niurI...

PARTE 1: HEADER (algoritmo)
  {"alg": "HS512"}

PARTE 2: PAYLOAD (datos del usuario)
  {
    "sub": "admin@posweb.com",
    "usuarioId": 1,
    "rol": "ADMIN",
    "iat": 1784737080,   // emitido en
    "exp": 1784823480    // expira en (24 horas)
  }

PARTE 3: SIGNATURE (firma)
  Firma criptográfica que verifica que el token no fue modificado.
```

### Flujo completo de seguridad

```
                  ┌─────────────────────────────────┐
                  │    JwtUtil (utilería JWT)       │
                  │  - generateToken() → crea token │
                  │  - extractClaims() → lee token  │
                  │  - isTokenValid() → valida      │
                  └──────────┬──────────────────────┘
                             │
┌──────────┐    ┌───────────┴──────────────┐    ┌──────────┐
│  Cliente │───>│   JwtAuthFilter (Filtro) │───>│ Servidor │
│(Postman) │    │                          │    │          │
│          │    │ 1. Extrae token del      │    │          │
│  Envía   │    │    header Authorization  │    │          │
│  Token   │    │ 2. Valida con JwtUtil    │    │          │
│          │    │ 3. Extrae email y rol    │    │          │
│          │    │ 4. Busca usuario en BD   │    │          │
│          │    │ 5. Crea autenticación    │    │          │
│          │    │ 6. Permite/deniega       │    │          │
└──────────┘    └──────────────────────────┘    └──────────┘
```

### SecurityConfig (Configuración de seguridad)

```kotlin
@Configuration
@EnableWebSecurity
class SecurityConfig(private val jwtAuthFilter: JwtAuthFilter) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }               // Deshabilitar CSRF (API REST)
            .cors { }                             // Habilitar CORS
            .sessionManagement {
                it.sessionCreationPolicy(         // Sin sesiones (stateless)
                    SessionCreationPolicy.STATELESS
                )
            }
            .authorizeHttpRequests {
                it
                    // Rutas públicas (sin token)
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/mesas/**").permitAll()
                    // Todo lo demás requiere autenticación
                    .anyRequest().authenticated()
            }
            .addFilterBefore(jwtAuthFilter,
                UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }
}
```

### ¿Por qué Bearer Token y no sesiones?

| Característica | Sesión tradicional | Bearer Token (JWT) |
|----------------|-------------------|-------------------|
| Estado | Stateful (el servidor guarda la sesión) | Stateless (el token contiene todo) |
| Escalabilidad | Difícil (hay que compartir sesiones) | Fácil (cualquier servidor puede validar) |
| Almacenamiento | Memoria del servidor | El cliente guarda el token |
| Expiración | Cuando termina la sesión | Tiempo definido en el token (24h) |
| Uso típico | Aplicaciones web con HTML | APIs REST / Microservicios |

### Endpoints públicos vs protegidos

| Público (sin token) | Protegido (requiere token) |
|---------------------|---------------------------|
| `POST /api/auth/login` | `GET/POST/PUT/DELETE /api/usuarios` |
| `GET /api/productos` | `GET/POST /api/pedidos` |
| `GET /api/categorias` | `POST /api/facturas` |
| `GET /api/mesas` | `GET /api/cocina/ordenes` |
| | `GET /api/reportes/*` |
| | `POST /api/inventario/movimiento` |

---

## Resumen de tecnologías usadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Kotlin | 2.0.0 | Lenguaje de programación |
| Spring Boot | 3.2.5 | Framework principal |
| Spring Data JPA | (Boot) | Acceso a base de datos (ORM) |
| Spring Security | (Boot) | Autenticación y autorización |
| Hibernate | 6.4.4 | Mapeo objeto-relacional |
| SQLite | 3.45.3 | Base de datos embebida |
| JWT (jjwt) | 0.12.5 | Tokens de autenticación |
| BCrypt | (Spring) | Encriptación de contraseñas |

---

## Glosario rápido

| Término | Significado |
|---------|-------------|
| **API REST** | Interfaz que usa HTTP (GET, POST, PUT, DELETE) para comunicarse |
| **Endpoint** | URL específica que expone una funcionalidad |
| **Status HTTP** | Código de respuesta: 200 (OK), 201 (Creado), 204 (Sin contenido), 400 (Error), 500 (Error servidor) |
| **JSON** | Formato de datos ligero para intercambio cliente-servidor |
| **JPA** | Java Persistence API - estándar para mapear objetos a tablas |
| **ORM** | Object-Relational Mapping - técnica para convertir datos entre BD y objetos |
| **CRUD** | Create, Read, Update, Delete - operaciones básicas de persistencia |
| **Bean** | Objeto gestionado por Spring (inyección de dependencias) |
| **Inyección de dependencias** | Spring crea y pasa automáticamente los objetos necesarios a cada clase |
| **@Transactional** | Garantiza que todas las operaciones de BD se completen juntas (rollback si falla) |
| **Lazy/Eager** | Estrategias de carga: Lazy (bajo demanda), Eager (inmediata) |