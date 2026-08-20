-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 13-08-2026 a las 07:06:17
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `posweb`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categorias`
--

CREATE TABLE `categorias` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `nombre` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categorias`
--

INSERT INTO `categorias` (`id`, `created_at`, `descripcion`, `nombre`) VALUES
(1, '2026-08-09 21:41:50.000000', 'Hamburguesas artesanales y clásicas', 'Hamburguesas'),
(2, '2026-08-09 21:41:50.000000', 'Perros calientes tradicionales', 'Perros Calientes'),
(3, '2026-08-09 21:41:50.000000', 'Pizzas al horno', 'Pizzas'),
(4, '2026-08-09 21:41:50.000000', 'Combos familiares y personales', 'Combos'),
(5, '2026-08-09 21:41:50.000000', 'Entradas y acompañamientos', 'Entradas'),
(6, '2026-08-09 21:41:50.000000', 'Ensaladas frescas', 'Ensaladas'),
(7, '2026-08-09 21:41:50.000000', 'Gaseosas, jugos y café', 'Bebidas'),
(8, '2026-08-09 21:41:50.000000', 'Postres de la casa', 'Postres');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `clientes`
--

CREATE TABLE `clientes` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `nombre` varchar(150) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `clientes`
--

INSERT INTO `clientes` (`id`, `created_at`, `direccion`, `email`, `nombre`, `telefono`, `updated_at`) VALUES
(1, '2026-08-09 21:41:50.000000', 'Cra 15 #45-20, Bogotá', 'ana.lopez@gmail.com', 'Ana María López', '3105554433', '2026-08-09 21:41:50.000000'),
(2, '2026-08-09 21:41:50.000000', 'Av. Chile #20-11, Bogotá', 'pedro.perez@hotmail.com', 'Pedro Pérez', '3001112233', '2026-08-09 21:41:50.000000'),
(3, '2026-08-09 21:41:50.000000', 'Calle 92 #15-30, Bogotá', 'caro.gutierrez@gmail.com', 'Carolina Gutiérrez', '3152223344', '2026-08-09 21:41:50.000000'),
(4, '2026-08-09 21:41:50.000000', 'Cra 7 #26-45, Bogotá', 'jorge.ramirez@outlook.com', 'Jorge Ramírez', '3203334455', '2026-08-09 21:41:50.000000'),
(5, '2026-08-09 21:41:50.000000', 'Calle 100 #11-20, Bogotá', 'luisa.fernandez@gmail.com', 'Luisa Fernández', '3114445566', '2026-08-09 21:41:50.000000'),
(6, '2026-08-09 21:41:50.000000', 'Av. Boyacá #52-15, Bogotá', 'andres.torres@yahoo.com', 'Andrés Torres', '3135556677', '2026-08-09 21:41:50.000000'),
(7, '2026-08-09 21:41:50.000000', 'Cra 19 #70-25, Bogotá', 'maria.rodriguez@outlook.com', 'María Rodríguez', '3006667788', '2026-08-09 21:41:50.000000'),
(8, '2026-08-12 22:02:29.000000', NULL, NULL, 'Mateo Chamorro', NULL, '2026-08-12 22:02:29.000000');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `detalle_pedido`
--

CREATE TABLE `detalle_pedido` (
  `id` bigint(20) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `pedido_id` bigint(20) NOT NULL,
  `producto_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `detalle_pedido`
--

INSERT INTO `detalle_pedido` (`id`, `cantidad`, `precio_unitario`, `subtotal`, `pedido_id`, `producto_id`) VALUES
(1, 2, 16500.00, 33000.00, 1, 1),
(2, 1, 9000.00, 9000.00, 1, 22),
(3, 2, 3500.00, 7000.00, 1, 32),
(4, 1, 13500.00, 13500.00, 2, 9),
(5, 1, 5000.00, 5000.00, 2, 37),
(6, 1, 28000.00, 28000.00, 3, 13),
(7, 2, 6500.00, 13000.00, 3, 38),
(8, 1, 48000.00, 48000.00, 4, 19),
(9, 2, 8000.00, 16000.00, 4, 42),
(10, 1, 19500.00, 19500.00, 5, 3),
(11, 1, 9000.00, 9000.00, 5, 22),
(12, 1, 7000.00, 7000.00, 5, 36),
(13, 1, 16500.00, 16500.00, 6, 28),
(14, 1, 3000.00, 3000.00, 6, 34),
(15, 2, 22000.00, 44000.00, 7, 6),
(16, 1, 8500.00, 8500.00, 7, 40),
(17, 1, 4500.00, 4500.00, 7, 41),
(18, 1, 34000.00, 34000.00, 8, 15),
(19, 1, 15000.00, 15000.00, 8, 25),
(20, 1, 7500.00, 7500.00, 8, 33),
(21, 1, 85000.00, 85000.00, 9, 18),
(22, 1, 10500.00, 10500.00, 9, 43),
(23, 1, 14500.00, 14500.00, 10, 10),
(24, 1, 12000.00, 12000.00, 10, 24),
(25, 1, 5500.00, 5500.00, 10, 35),
(27, 2, 34000.00, 68000.00, 12, 15),
(28, 1, 7500.00, 7500.00, 12, 45),
(29, 1, 19500.00, 19500.00, 13, 3),
(30, 2, 8500.00, 17000.00, 13, 47),
(31, 1, 16500.00, 16500.00, 14, 1),
(32, 1, 16500.00, 16500.00, 15, 1),
(33, 4, 5000.00, 20000.00, 16, 37),
(34, 4, 13500.00, 54000.00, 16, 9),
(35, 1, 16500.00, 16500.00, 17, 1),
(36, 1, 9500.00, 9500.00, 17, 8),
(37, 1, 8500.00, 8500.00, 17, 40);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `facturas`
--

CREATE TABLE `facturas` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `impuesto` decimal(10,2) NOT NULL,
  `metodo_pago` enum('EFECTIVO','TARJETA','TRANSFERENCIA') DEFAULT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `pedido_id` bigint(20) NOT NULL,
  `estado` enum('PAGADA','ANULADA') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `facturas`
--

INSERT INTO `facturas` (`id`, `created_at`, `impuesto`, `metodo_pago`, `subtotal`, `total`, `pedido_id`, `estado`) VALUES
(1, '2026-08-09 18:51:50.000000', 9310.00, 'EFECTIVO', 49000.00, 58310.00, 1, 'PAGADA'),
(2, '2026-08-09 20:21:50.000000', 7790.00, 'TARJETA', 41000.00, 48790.00, 3, 'PAGADA'),
(3, '2026-08-09 20:51:50.000000', 12160.00, 'TRANSFERENCIA', 64000.00, 76160.00, 4, 'PAGADA'),
(4, '2026-08-08 17:41:50.000000', 10830.00, 'EFECTIVO', 57000.00, 67830.00, 7, 'PAGADA'),
(5, '2026-08-08 19:41:50.000000', 10735.00, 'TARJETA', 56500.00, 67235.00, 8, 'PAGADA'),
(6, '2026-08-07 21:41:50.000000', 18145.00, 'EFECTIVO', 95500.00, 113645.00, 9, 'ANULADA'),
(7, '2026-08-10 10:52:22.000000', 6080.00, 'EFECTIVO', 32000.00, 38080.00, 10, 'PAGADA'),
(9, '2026-08-12 20:37:41.000000', 3515.00, 'EFECTIVO', 18500.00, 22015.00, 2, 'PAGADA'),
(10, '2026-08-12 20:37:49.000000', 6745.00, 'TRANSFERENCIA', 35500.00, 42245.00, 5, 'PAGADA'),
(11, '2026-08-12 21:18:35.000000', 14345.00, 'EFECTIVO', 75500.00, 89845.00, 12, 'PAGADA'),
(12, '2026-08-12 21:20:14.000000', 3135.00, 'EFECTIVO', 16500.00, 19635.00, 14, 'ANULADA'),
(13, '2026-08-12 21:22:47.000000', 6935.00, 'TRANSFERENCIA', 36500.00, 43435.00, 13, 'PAGADA'),
(14, '2026-08-12 21:26:17.000000', 3135.00, 'EFECTIVO', 16500.00, 19635.00, 15, 'PAGADA'),
(15, '2026-08-12 21:30:50.000000', 14060.00, 'EFECTIVO', 74000.00, 88060.00, 16, 'PAGADA'),
(16, '2026-08-12 22:02:59.000000', 6555.00, 'TARJETA', 34500.00, 41055.00, 17, 'PAGADA');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `inventario`
--

CREATE TABLE `inventario` (
  `id` bigint(20) NOT NULL,
  `cantidad` decimal(10,2) NOT NULL,
  `cantidad_minima` decimal(10,2) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `producto_id` bigint(20) NOT NULL,
  `proveedor_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `inventario`
--

INSERT INTO `inventario` (`id`, `cantidad`, `cantidad_minima`, `created_at`, `updated_at`, `producto_id`, `proveedor_id`) VALUES
(1, 30.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 1, 1),
(2, 25.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 2, 1),
(3, 22.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 3, 1),
(4, 18.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 4, 1),
(5, 20.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 5, 1),
(6, 15.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 6, 1),
(7, 12.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 7, 1),
(8, 35.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 8, 1),
(9, 28.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 9, 1),
(10, 24.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 10, 1),
(11, 20.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 11, 1),
(12, 16.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 12, 5),
(13, 14.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 13, 5),
(14, 15.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 14, 5),
(15, 12.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 15, 5),
(16, 13.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 16, 5),
(17, 11.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 17, 5),
(18, 8.00, 5.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 18, 5),
(19, 10.00, 5.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 19, 5),
(20, 12.00, 5.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 20, 5),
(21, 9.00, 5.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 21, 5),
(22, 40.00, 15.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 22, 1),
(23, 30.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 23, 2),
(24, 4.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 24, 3),
(25, 3.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 25, 1),
(26, 25.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 26, 3),
(27, 30.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 27, 1),
(28, 18.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 28, 2),
(29, 5.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 29, 2),
(30, 20.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 30, 2),
(31, 14.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 31, 2),
(32, 60.00, 20.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 32, 4),
(33, 35.00, 15.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 33, 4),
(34, 50.00, 15.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 34, 4),
(35, 40.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 35, 2),
(36, 30.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 36, 4),
(37, 32.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 37, 4),
(38, 6.00, 12.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 38, 4),
(39, 45.00, 15.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 39, 4),
(40, 22.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 40, 4),
(41, 0.00, 10.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 41, 4),
(42, 25.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 42, 3),
(43, 18.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 43, 3),
(44, 16.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 44, 3),
(45, 20.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 45, 3),
(46, 30.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 46, 3),
(47, 15.00, 8.00, '2026-08-09 21:41:50.000000', '2026-08-09 21:41:50.000000', 47, 3);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `inventario_movimientos`
--

CREATE TABLE `inventario_movimientos` (
  `id` bigint(20) NOT NULL,
  `cantidad` decimal(10,2) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `motivo` varchar(255) DEFAULT NULL,
  `tipo` enum('ENTRADA','SALIDA','AJUSTE') NOT NULL,
  `inventario_id` bigint(20) NOT NULL,
  `usuario_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `mesas`
--

CREATE TABLE `mesas` (
  `id` bigint(20) NOT NULL,
  `capacidad` int(11) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `estado` enum('DISPONIBLE','OCUPADA','RESERVADA') NOT NULL,
  `numero` varchar(10) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `mesas`
--

INSERT INTO `mesas` (`id`, `capacidad`, `created_at`, `estado`, `numero`, `updated_at`) VALUES
(1, 2, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '1', '2026-08-12 21:22:47.000000'),
(2, 2, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '2', '2026-08-12 22:02:59.000000'),
(3, 2, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '3', '2026-08-09 21:41:50.000000'),
(4, 2, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '4', '2026-08-09 21:41:50.000000'),
(5, 4, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '5', '2026-08-12 20:37:49.000000'),
(6, 4, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '6', '2026-08-12 21:26:17.000000'),
(7, 4, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '7', '2026-08-09 21:41:50.000000'),
(8, 4, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '8', '2026-08-09 21:41:50.000000'),
(9, 4, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '9', '2026-08-09 21:41:50.000000'),
(10, 4, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '10', '2026-08-10 10:52:22.000000'),
(11, 6, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '11', '2026-08-12 21:21:21.000000'),
(12, 8, '2026-08-09 21:41:50.000000', 'DISPONIBLE', '12', '2026-08-12 21:30:50.000000');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `ordenes_cocina`
--

CREATE TABLE `ordenes_cocina` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `estado` enum('PENDIENTE','EN_PREPARACION','LISTO') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `pedido_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `ordenes_cocina`
--

INSERT INTO `ordenes_cocina` (`id`, `created_at`, `estado`, `updated_at`, `pedido_id`) VALUES
(1, '2026-08-09 18:41:50.000000', 'LISTO', '2026-08-09 18:41:50.000000', 1),
(2, '2026-08-09 19:41:50.000000', 'LISTO', '2026-08-12 21:19:29.000000', 2),
(3, '2026-08-09 20:11:50.000000', 'LISTO', '2026-08-09 20:11:50.000000', 3),
(4, '2026-08-09 20:41:50.000000', 'LISTO', '2026-08-09 20:41:50.000000', 4),
(5, '2026-08-09 20:56:50.000000', 'LISTO', '2026-08-10 10:52:03.000000', 5),
(6, '2026-08-08 16:41:50.000000', 'LISTO', '2026-08-08 16:41:50.000000', 7),
(7, '2026-08-08 18:41:50.000000', 'LISTO', '2026-08-08 18:41:50.000000', 8),
(8, '2026-08-07 21:41:50.000000', 'LISTO', '2026-08-07 21:41:50.000000', 9),
(9, '2026-08-09 21:26:50.000000', 'LISTO', '2026-08-10 10:52:04.000000', 10),
(12, '2026-08-12 20:08:40.000000', 'LISTO', '2026-08-12 20:09:17.000000', 12),
(13, '2026-08-12 21:18:26.000000', 'LISTO', '2026-08-12 21:21:30.000000', 13),
(14, '2026-08-12 21:19:07.000000', 'LISTO', '2026-08-12 21:20:03.000000', 14),
(15, '2026-08-12 21:24:19.000000', 'LISTO', '2026-08-12 21:24:22.000000', 15),
(16, '2026-08-12 21:30:46.000000', 'LISTO', '2026-08-12 21:30:48.000000', 16),
(17, '2026-08-12 22:02:29.000000', 'LISTO', '2026-08-12 22:02:43.000000', 17);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `pedidos`
--

CREATE TABLE `pedidos` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `estado` enum('PENDIENTE','EN_PREPARACION','LISTO','ENTREGADO','FACTURADO','CANCELADO') NOT NULL,
  `nota` varchar(255) DEFAULT NULL,
  `total` decimal(10,2) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `cliente_id` bigint(20) DEFAULT NULL,
  `mesa_id` bigint(20) DEFAULT NULL,
  `usuario_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `pedidos`
--

INSERT INTO `pedidos` (`id`, `created_at`, `estado`, `nota`, `total`, `updated_at`, `cliente_id`, `mesa_id`, `usuario_id`) VALUES
(1, '2026-08-09 18:41:50.000000', 'FACTURADO', 'Sin cebolla en las hamburguesas', 49000.00, '2026-08-09 18:41:50.000000', 1, 1, 3),
(2, '2026-08-09 19:41:50.000000', 'FACTURADO', 'Ketchup extra', 18500.00, '2026-08-12 20:37:41.000000', NULL, 2, 2),
(3, '2026-08-09 20:11:50.000000', 'FACTURADO', NULL, 41000.00, '2026-08-09 20:11:50.000000', 2, 3, 3),
(4, '2026-08-09 20:41:50.000000', 'FACTURADO', 'Mesa junto a la ventana', 64000.00, '2026-08-09 20:41:50.000000', 3, 4, 2),
(5, '2026-08-09 20:56:50.000000', 'FACTURADO', 'Sin mayonesa', 35500.00, '2026-08-12 20:37:49.000000', NULL, 5, 3),
(6, '2026-08-09 21:11:50.000000', 'CANCELADO', NULL, 19500.00, '2026-08-09 21:53:23.000000', 5, 6, 2),
(7, '2026-08-08 16:41:50.000000', 'FACTURADO', 'Bien cocinada', 57000.00, '2026-08-08 16:41:50.000000', 4, 7, 3),
(8, '2026-08-08 18:41:50.000000', 'FACTURADO', NULL, 56500.00, '2026-08-08 18:41:50.000000', 6, 8, 2),
(9, '2026-08-07 21:41:50.000000', 'FACTURADO', 'Cumpleaños: decorar el postre', 95500.00, '2026-08-07 21:41:50.000000', 7, 9, 3),
(10, '2026-08-09 21:26:50.000000', 'FACTURADO', NULL, 32000.00, '2026-08-10 10:52:04.000000', 2, 10, 2),
(12, '2026-08-12 20:08:40.000000', 'FACTURADO', NULL, 75500.00, '2026-08-12 21:18:35.000000', NULL, 1, 1),
(13, '2026-08-12 21:18:26.000000', 'FACTURADO', 'hamburguesa sin lechuga', 36500.00, '2026-08-12 21:22:47.000000', 7, 1, 2),
(14, '2026-08-12 21:19:07.000000', 'FACTURADO', NULL, 16500.00, '2026-08-12 21:20:14.000000', NULL, NULL, 2),
(15, '2026-08-12 21:24:19.000000', 'FACTURADO', NULL, 16500.00, '2026-08-12 21:26:17.000000', NULL, 6, 3),
(16, '2026-08-12 21:30:46.000000', 'FACTURADO', NULL, 74000.00, '2026-08-12 21:30:50.000000', 1, 12, 1),
(17, '2026-08-12 22:02:29.000000', 'FACTURADO', NULL, 34500.00, '2026-08-12 22:02:59.000000', 8, 2, 2);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
--

CREATE TABLE `productos` (
  `id` bigint(20) NOT NULL,
  `activo` bit(1) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `nombre` varchar(150) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `stock` int(11) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `categoria_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `productos`
--

INSERT INTO `productos` (`id`, `activo`, `created_at`, `descripcion`, `nombre`, `precio`, `stock`, `updated_at`, `categoria_id`) VALUES
(1, b'1', '2026-08-09 21:41:50.000000', 'Pan brioche, carne 150g, lechuga, tomate y salsa de la casa', 'Hamburguesa Clásica', 16500.00, 28, '2026-08-12 22:16:36.000000', 1),
(2, b'1', '2026-08-09 21:41:50.000000', 'Doble carne, doble cheddar y tocineta crocante', 'Hamburguesa Doble Queso', 21000.00, 25, '2026-08-09 21:41:50.000000', 1),
(3, b'1', '2026-08-09 21:41:50.000000', 'Carne a la parrilla, salsa BBQ ahumada y cebolla caramelizada', 'Hamburguesa BBQ', 19500.00, 21, '2026-08-12 21:18:26.000000', 1),
(4, b'1', '2026-08-09 21:41:50.000000', 'Piña asada, jamón, queso mozzarella y salsa teriyaki', 'Hamburguesa Hawaiana', 19000.00, 18, '2026-08-09 21:41:50.000000', 1),
(5, b'1', '2026-08-09 21:41:50.000000', 'Filete de pollo apanado, lechuga y mayonesa de chipotle', 'Hamburguesa Crispy Pollo', 17500.00, 20, '2026-08-09 21:41:50.000000', 1),
(6, b'1', '2026-08-09 21:41:50.000000', 'Carne, chorizo, huevo, aguacate y salsa ranchera', 'Hamburguesa Ranchera', 22000.00, 15, '2026-08-09 21:41:50.000000', 1),
(7, b'1', '2026-08-09 21:41:50.000000', 'Medallón de garbanzo, vegetales a la plancha y alioli', 'Hamburguesa Veggie', 18500.00, 12, '2026-08-09 21:41:50.000000', 1),
(8, b'1', '2026-08-09 21:41:50.000000', 'Salchicha americana, papitas, cebolla y salsas', 'Perro Clásico', 9500.00, 34, '2026-08-12 22:02:29.000000', 2),
(9, b'1', '2026-08-09 21:41:50.000000', 'Salchicha, queso fundido, tocineta y papa criolla', 'Perro Especial', 13500.00, 24, '2026-08-12 21:30:46.000000', 2),
(10, b'1', '2026-08-09 21:41:50.000000', 'Piña caramelizada, tocineta, queso y salsa de la casa', 'Perro Hawaiano', 14500.00, 24, '2026-08-09 21:41:50.000000', 2),
(11, b'1', '2026-08-09 21:41:50.000000', 'Chorizo, frijol, queso fundido, huevo y aguacate', 'Perro Ranchero', 15500.00, 20, '2026-08-09 21:41:50.000000', 2),
(12, b'1', '2026-08-09 21:41:50.000000', 'Salsa de tomate, mozzarella, albahaca y orégano', 'Pizza Margarita', 24500.00, 16, '2026-08-09 21:41:50.000000', 3),
(13, b'1', '2026-08-09 21:41:50.000000', 'Doble pepperoni y extra queso mozzarella', 'Pizza Pepperoni', 28000.00, 14, '2026-08-09 21:41:50.000000', 3),
(14, b'1', '2026-08-09 21:41:50.000000', 'Jamón, piña y queso mozzarella', 'Pizza Hawaiana', 27500.00, 15, '2026-08-09 21:41:50.000000', 3),
(15, b'1', '2026-08-09 21:41:50.000000', 'Pepperoni, jamón, tocineta, pollo y chorizo', 'Pizza Carnes', 34000.00, 10, '2026-08-12 20:08:40.000000', 3),
(16, b'1', '2026-08-09 21:41:50.000000', 'Pimentón, champiñones, cebolla, aceitunas y maíz', 'Pizza Vegetariana', 26500.00, 13, '2026-08-09 21:41:50.000000', 3),
(17, b'1', '2026-08-09 21:41:50.000000', 'Mozzarella, cheddar y parmesano', 'Pizza Quesos', 30000.00, 11, '2026-08-09 21:41:50.000000', 3),
(18, b'1', '2026-08-09 21:41:50.000000', '2 pizzas medianas, gaseosa 1.5L y papas a la francesa', 'Combo Familiar', 85000.00, 8, '2026-08-09 21:41:50.000000', 4),
(19, b'1', '2026-08-09 21:41:50.000000', '2 hamburguesas clásicas, papas grandes y 2 gaseosas', 'Combo Pareja', 48000.00, 10, '2026-08-09 21:41:50.000000', 4),
(20, b'1', '2026-08-09 21:41:50.000000', 'Mini hamburguesa, papas pequeñas y jugo', 'Combo Infantil', 18500.00, 12, '2026-08-09 21:41:50.000000', 4),
(21, b'1', '2026-08-09 21:41:50.000000', 'Hamburguesa, papas medianas, gaseosa y postre del día', 'Combo Ejecutivo', 32000.00, 9, '2026-08-09 21:41:50.000000', 4),
(22, b'1', '2026-08-09 21:41:50.000000', 'Papas crocantes con sal', 'Papas a la Francesa', 9000.00, 40, '2026-08-09 21:41:50.000000', 5),
(23, b'1', '2026-08-09 21:41:50.000000', 'Patacones con hogao casero', 'Patacones con Hogao', 11500.00, 30, '2026-08-09 21:41:50.000000', 5),
(24, b'1', '2026-08-09 21:41:50.000000', '8 unidades con salsa de tomate', 'Dedos de Queso', 12000.00, 4, '2026-08-09 21:41:50.000000', 5),
(25, b'1', '2026-08-09 21:41:50.000000', 'Alitas bañadas en salsa BBQ', 'Alitas BBQ (6 unidades)', 15000.00, 3, '2026-08-09 21:41:50.000000', 5),
(26, b'1', '2026-08-09 21:41:50.000000', 'Nachos con queso fundido y jalapeños', 'Nachos con Queso', 13500.00, 25, '2026-08-09 21:41:50.000000', 5),
(27, b'1', '2026-08-09 21:41:50.000000', 'Empanadas de carne con ají', 'Empanadas de Carne (3 unidades)', 8500.00, 30, '2026-08-09 21:41:50.000000', 5),
(28, b'1', '2026-08-09 21:41:50.000000', 'Lechuga, pollo, crotones, parmesano y aderezo césar', 'Ensalada César', 16500.00, 18, '2026-08-09 21:41:50.000000', 6),
(29, b'1', '2026-08-09 21:41:50.000000', 'Feta, aceitunas, tomate, pepino y orégano', 'Ensalada Griega', 18000.00, 5, '2026-08-09 21:41:50.000000', 6),
(30, b'1', '2026-08-09 21:41:50.000000', 'Vegetales frescos, queso y aderezo de la casa', 'Ensalada de la Casa', 15000.00, 20, '2026-08-09 21:41:50.000000', 6),
(31, b'1', '2026-08-09 21:41:50.000000', 'Piña, mango, plátano asado y vinagreta', 'Ensalada Tropical', 17000.00, 14, '2026-08-09 21:41:50.000000', 6),
(32, b'1', '2026-08-09 21:41:50.000000', 'Coca-Cola, Postobón o Pepsi', 'Gaseosa Personal', 3500.00, 60, '2026-08-09 21:41:50.000000', 7),
(33, b'1', '2026-08-09 21:41:50.000000', 'Gaseosa familiar', 'Gaseosa 1.5 Litros', 7500.00, 35, '2026-08-09 21:41:50.000000', 7),
(34, b'1', '2026-08-09 21:41:50.000000', 'Botella 500 ml', 'Agua sin Gas', 3000.00, 50, '2026-08-09 21:41:50.000000', 7),
(35, b'1', '2026-08-09 21:41:50.000000', 'Maracuyá, mango o lulo', 'Jugo Natural', 5500.00, 40, '2026-08-09 21:41:50.000000', 7),
(36, b'1', '2026-08-09 21:41:50.000000', 'Limonada con coco', 'Limonada de Coco', 7000.00, 30, '2026-08-09 21:41:50.000000', 7),
(37, b'1', '2026-08-09 21:41:50.000000', 'Limonada clásica', 'Limonada Natural', 5000.00, 28, '2026-08-12 21:30:46.000000', 7),
(38, b'1', '2026-08-09 21:41:50.000000', 'Cerveza fría 330 ml', 'Cerveza Nacional', 6500.00, 6, '2026-08-09 21:41:50.000000', 7),
(39, b'1', '2026-08-09 21:41:50.000000', 'Café de origen', 'Café Americano', 3200.00, 45, '2026-08-09 21:41:50.000000', 7),
(40, b'1', '2026-08-09 21:41:50.000000', 'Malteada cremosa', 'Malteada de Chocolate', 8500.00, 21, '2026-08-12 22:02:29.000000', 7),
(41, b'1', '2026-08-09 21:41:50.000000', 'Té helado de durazno', 'Té Frío', 4500.00, 0, '2026-08-09 21:41:50.000000', 7),
(42, b'1', '2026-08-09 21:41:50.000000', 'Brownie de chocolate con bola de helado', 'Brownie con Helado', 8000.00, 25, '2026-08-09 21:41:50.000000', 8),
(43, b'1', '2026-08-09 21:41:50.000000', 'Cheesecake con salsa de maracuyá', 'Cheesecake de Maracuyá', 10500.00, 18, '2026-08-09 21:41:50.000000', 8),
(44, b'1', '2026-08-09 21:41:50.000000', 'Porción de tiramisú italiano', 'Tiramisú', 9500.00, 16, '2026-08-09 21:41:50.000000', 8),
(45, b'1', '2026-08-09 21:41:50.000000', 'Flan casero con caramelo', 'Flan de Caramelo', 7500.00, 19, '2026-08-12 20:08:40.000000', 8),
(46, b'1', '2026-08-09 21:41:50.000000', 'Bola de helado artesanal', 'Helado Artesanal (bola)', 5000.00, 30, '2026-08-09 21:41:50.000000', 8),
(47, b'1', '2026-08-09 21:41:50.000000', 'Milhojas con arequipe', 'Milhojas', 8500.00, 13, '2026-08-12 21:18:26.000000', 8);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `proveedores`
--

CREATE TABLE `proveedores` (
  `id` bigint(20) NOT NULL,
  `contacto` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `nombre` varchar(150) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `proveedores`
--

INSERT INTO `proveedores` (`id`, `contacto`, `created_at`, `direccion`, `email`, `nombre`, `telefono`, `updated_at`) VALUES
(1, 'Carlos Mesa', '2026-08-09 21:41:50.000000', 'Cra 30 #12-45, Bogotá', 'carlos.mesa@la14carnes.com', 'Distribuidora de Carnes La 14', '3001112222', '2026-08-09 21:41:50.000000'),
(2, 'Diana Restrepo', '2026-08-09 21:41:50.000000', 'Calle 70 #8-20, Bogotá', 'pedidos@frutasvalle.com', 'Frutas y Verduras del Valle', '3012223333', '2026-08-09 21:41:50.000000'),
(3, 'Felipe Aguirre', '2026-08-09 21:41:50.000000', 'Autopista Norte #95-30, Bogotá', 'ventas@eltambo.com', 'Lácteos El Tambo', '3023334444', '2026-08-09 21:41:50.000000'),
(4, 'Roberto Díaz', '2026-08-09 21:41:50.000000', 'Av. Caracas #28-50, Bogotá', 'roberto.diaz@bebidasandinos.com', 'Bebidas y Licores Andinos', '3034445555', '2026-08-09 21:41:50.000000'),
(5, 'Patricia Ríos', '2026-08-09 21:41:50.000000', 'Calle 45 #20-10, Bogotá', 'patricia@horneados.com.co', 'Insumos Horneados S.A.', '3045556666', '2026-08-09 21:41:50.000000');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `compras`
--

CREATE TABLE `compras` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `estado` enum('PENDIENTE','RECIBIDA','CANCELADA') NOT NULL,
  `notas` varchar(255) DEFAULT NULL,
  `total` decimal(10,2) NOT NULL,
  `proveedor_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `detalles_compra`
--

CREATE TABLE `detalles_compra` (
  `id` bigint(20) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `compra_id` bigint(20) NOT NULL,
  `producto_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` bigint(20) NOT NULL,
  `activo` bit(1) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `rol` enum('ADMIN','CAJERO','MESERO') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `activo`, `created_at`, `email`, `nombre`, `password`, `rol`, `updated_at`) VALUES
(1, b'1', '2026-08-05 10:33:30.000000', 'admin@posweb.com', 'Administrador', '$2a$10$rUzcxom9XQMiFPIGQssnvOLvazEh5Juf6SMufiJxZqCOIC3IyAO2a', 'ADMIN', '2026-08-12 20:56:05.000000'),
(2, b'1', '2026-08-05 10:33:30.000000', 'cajero@posweb.com', 'Cajero', '$2a$10$HfeXgERHafecILT7NauXcu0G8rUuvp0UiMgomuS03o08M7Qsqr9Ia', 'CAJERO', '2026-08-12 21:06:11.000000'),
(3, b'1', '2026-08-09 21:39:46.000000', 'mesero@posweb.com', 'Mesero', '$2a$10$M4QhFXI3WFa0rLpWHSHbfeOY74EOQw7K4F/IrDQ2O713nlGcInuVy', 'MESERO', '2026-08-09 21:39:46.000000');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `categorias`
--
ALTER TABLE `categorias`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `clientes`
--
ALTER TABLE `clientes`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKg9h17fjynh9lgf1kbn0v9p4kf` (`pedido_id`),
  ADD KEY `FKdfdl21316mnac14d7f4oi4m84` (`producto_id`);

--
-- Indices de la tabla `facturas`
--
ALTER TABLE `facturas`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_76o9rfx6mrp85usj46tnll76u` (`pedido_id`);

--
-- Indices de la tabla `inventario`
--
ALTER TABLE `inventario`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_k6s7p1vvfeqoq5lc5f61ndoam` (`producto_id`),
  ADD KEY `FKskv8j3a6a55qtn7fw8mhm5u9y` (`proveedor_id`);

--
-- Indices de la tabla `inventario_movimientos`
--
ALTER TABLE `inventario_movimientos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKbxii85p8ml4evlnk4nhtnvjl2` (`inventario_id`),
  ADD KEY `FK1wu2n9vm2qyamo6l5j6crrmw4` (`usuario_id`);

--
-- Indices de la tabla `mesas`
--
ALTER TABLE `mesas`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_j0e0hutvqcecq56ogqll8feqw` (`numero`);

--
-- Indices de la tabla `ordenes_cocina`
--
ALTER TABLE `ordenes_cocina`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_mnuigek9mx33ghipbqdm71y8c` (`pedido_id`);

--
-- Indices de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKg7202lk0hwxn04bmdl2thth5b` (`cliente_id`),
  ADD KEY `FKjknq12ps8d4nqyk1xdytecupx` (`mesa_id`),
  ADD KEY `FK5g0es69v35nmkmpi8uewbphs2` (`usuario_id`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK2fwq10nwymfv7fumctxt9vpgb` (`categoria_id`);

--
-- Indices de la tabla `proveedores`
--
ALTER TABLE `proveedores`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_kfsp0s1tflm1cwlj8idhqsad0` (`email`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `categorias`
--
ALTER TABLE `categorias`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `clientes`
--
ALTER TABLE `clientes`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=38;

--
-- AUTO_INCREMENT de la tabla `facturas`
--
ALTER TABLE `facturas`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT de la tabla `inventario`
--
ALTER TABLE `inventario`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=48;

--
-- AUTO_INCREMENT de la tabla `inventario_movimientos`
--
ALTER TABLE `inventario_movimientos`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `mesas`
--
ALTER TABLE `mesas`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT de la tabla `ordenes_cocina`
--
ALTER TABLE `ordenes_cocina`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT de la tabla `productos`
--
ALTER TABLE `productos`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=48;

--
-- AUTO_INCREMENT de la tabla `proveedores`
--
ALTER TABLE `proveedores`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  ADD CONSTRAINT `FKdfdl21316mnac14d7f4oi4m84` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
  ADD CONSTRAINT `FKg9h17fjynh9lgf1kbn0v9p4kf` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`);

--
-- Filtros para la tabla `facturas`
--
ALTER TABLE `facturas`
  ADD CONSTRAINT `FK66aqtgi8w5t46g7cytr2259w4` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`);

--
-- Filtros para la tabla `inventario`
--
ALTER TABLE `inventario`
  ADD CONSTRAINT `FK8x46qgr3a08qk6y9e1vr6m26v` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
  ADD CONSTRAINT `FKskv8j3a6a55qtn7fw8mhm5u9y` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedores` (`id`);

--
-- Filtros para la tabla `inventario_movimientos`
--
ALTER TABLE `inventario_movimientos`
  ADD CONSTRAINT `FK1wu2n9vm2qyamo6l5j6crrmw4` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `FKbxii85p8ml4evlnk4nhtnvjl2` FOREIGN KEY (`inventario_id`) REFERENCES `inventario` (`id`);

--
-- Filtros para la tabla `ordenes_cocina`
--
ALTER TABLE `ordenes_cocina`
  ADD CONSTRAINT `FKcj71a5e5x1g88pscc90krsgbj` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`);

--
-- Filtros para la tabla `pedidos`
--
ALTER TABLE `pedidos`
  ADD CONSTRAINT `FK5g0es69v35nmkmpi8uewbphs2` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `FKg7202lk0hwxn04bmdl2thth5b` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  ADD CONSTRAINT `FKjknq12ps8d4nqyk1xdytecupx` FOREIGN KEY (`mesa_id`) REFERENCES `mesas` (`id`);

--
-- Filtros para la tabla `productos`
--
ALTER TABLE `productos`
  ADD CONSTRAINT `FK2fwq10nwymfv7fumctxt9vpgb` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`);

--
-- Indices de la tabla `compras`
--
ALTER TABLE `compras`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK_compras_proveedor` (`proveedor_id`);

--
-- Indices de la tabla `detalles_compra`
--
ALTER TABLE `detalles_compra`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK_dcompra_compra` (`compra_id`),
  ADD KEY `FK_dcompra_producto` (`producto_id`);

--
-- AUTO_INCREMENT de la tabla `compras`
--
ALTER TABLE `compras`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `detalles_compra`
--
ALTER TABLE `detalles_compra`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- Filtros para la tabla `compras`
--
ALTER TABLE `compras`
  ADD CONSTRAINT `FK_compras_proveedor` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedores` (`id`);

--
-- Filtros para la tabla `detalles_compra`
--
ALTER TABLE `detalles_compra`
  ADD CONSTRAINT `FK_dcompra_compra` FOREIGN KEY (`compra_id`) REFERENCES `compras` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `FK_dcompra_producto` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`);

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
