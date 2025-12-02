-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 02-12-2025 a las 07:02:51
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `tecnohogar`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `administrador`
--

CREATE TABLE `administrador` (
  `id` int(11) NOT NULL,
  `nombres` varchar(100) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `password` varchar(255) NOT NULL,
  `creado_en` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `administrador`
--

INSERT INTO `administrador` (`id`, `nombres`, `apellidos`, `email`, `password`, `creado_en`) VALUES
(1, 'Alvaro', 'Quispe Huamani', 'nando2001@gmail.com', '123456', '2025-11-17 01:44:50');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cliente`
--

CREATE TABLE `cliente` (
  `id` int(11) NOT NULL,
  `nombres` varchar(100) NOT NULL,
  `apellidos` varchar(100) DEFAULT NULL,
  `email` varchar(150) NOT NULL,
  `password` varchar(255) NOT NULL,
  `creado_en` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `cliente`
--

INSERT INTO `cliente` (`id`, `nombres`, `apellidos`, `email`, `password`, `creado_en`) VALUES
(1, 'Yeni', 'Mamani', 'yeni@gmail.com', '123456', '2025-11-17 02:38:16');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `producto`
--

CREATE TABLE `producto` (
  `id` int(11) NOT NULL,
  `codigo` varchar(50) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `precio` decimal(10,2) NOT NULL CHECK (`precio` >= 0),
  `stock` int(11) NOT NULL CHECK (`stock` >= 0),
  `imagen_ruta` varchar(255) DEFAULT NULL,
  `creado_en` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `producto`
--

INSERT INTO `producto` (`id`, `codigo`, `nombre`, `descripcion`, `precio`, `stock`, `imagen_ruta`, `creado_en`) VALUES
(9, 'P001', 'LG Lavadora 13 kg Smart Inverter TurboDrum WT13WPBK', 'Esta lavadora de la reconocida marca LG ofrece 13 kg de capacidad, ideal para quienes viven solos o con una o dos personas. Su sistema “TurboDrum” lava eficientemente incluso ropa un poco sucia o pesada. Tiene 8 programas de lavado, varios niveles de temperatura, tambor de acero inoxidable y eficiencia energética “A”. Es una excelente inversión si buscas comodidad, ahorro de agua/energía y durabilidad: lavar ropa sin complicaciones, con un solo botón.', 1080.00, 8, 'uploads/P001_1764364745612.png', '2025-11-28 21:19:05'),
(10, 'P002', 'Oster Microondas 25 L POGGM3902G', 'Este microondas de la marca Oster tiene una capacidad de 25 L, suficiente para calentar platos, preparar comidas rápidas o descongelar alimentos. Es ideal si tienes poco tiempo en la mañana o vuelves de clases/trabajo y quieres algo práctico sin usar cocina tradicional. Su tamaño compacto encaja bien en cocinas pequeñas, y facilita muchísimo la rutina diaria — perfecto para estudiantes o primeras viviendas.', 499.00, 14, 'uploads/P002_1764364849822.png', '2025-11-28 21:20:49'),
(11, 'P003', 'Oster Licuadora 1.5 L BLSTPEG‑CRT', 'Para prepararte jugos, batidos, salsas o purés en casa, esta licuadora Oster es muy útil. Con su vaso de 1.5 L puedes preparar porciones para varias personas o guardar algo extra. Es compacta, fácil de limpiar, y ideal si buscas rapidez y practicidad en la cocina sin gastar demasiado.', 279.90, 14, 'uploads/P003_1764544773400.png', '2025-11-30 23:19:33'),
(12, 'P004', 'refrigeradora Samsung 250L', 'Tener una buena refrigeradora es clave: permite conservar alimentos frescos por varios días, congelar alimentos, reducir desperdicios y planificar comidas. Si cocinas con frecuencia o compras para varios días, un refrigerador de buena capacidad te ahorra tiempo y dinero. Además, evita que tengas que depender de hieleras o neveras pequeñas, lo que mejora mucho la comodidad diaria en casa.', 2799.00, 13, 'uploads/P004_1764545070335.png', '2025-11-30 23:24:30'),
(13, 'P005', 'Cocina a Gas 24\" Midea 4 Quemadores Negra MGS24FS2LFABBC', 'Una cocina a gas te permite preparar todo tipo de comidas desde lo más simple hasta algo más elaborado, con buen control de temperatura. Es indispensable si planeas cocinar de forma regular (desayunos, almuerzos, cenas), rentable a largo plazo en comparación con comer fuera, y muy versátil: sartenes, ollas grandes, guisos, hervidos, etc. Si vives solo o con alguien, te da la libertad de cocinar cuando quieras.', 519.00, 19, 'uploads/P005_1764548292580.png', '2025-12-01 00:18:12'),
(14, 'P006', 'Aspiradora Mano Recargable Portátil 3 en 1', 'Mantén tu carro y hogar relucientes con la Aspiradora de Mano Portátil 2 en 1 Inalámbrica. Este práctico dispositivo combina la potencia de aspirado con la versatilidad de un soplador, brindándote una solución integral para mantener tus espacios limpios y ordenados.  Con la Aspiradora de Mano Portátil 2 en 1 Inalámbrica, puedes enfrentar diversas tareas de limpieza con facilidad y eficiencia. Disfruta de la comodidad de un dispositivo recargable y libérate de los cables mientras mantienes tus espacios impecables.', 35.00, 16, 'uploads/P006_1764548432890.jpeg', '2025-12-01 00:20:32'),
(15, 'P007', 'Imaco Horno Eléctrico Con Rosticero 25 Lts. HEB25R Negro', 'No desperdicies la oportunidad y consigue este producto. Gracias a Imaco disfrutarás de lo mejor para satisfacer tus necesidades en tu hogar u oficina. Dale gusto a tu familia preparándoles deliciosos platos con este horno. No te preocupes si eres no eres un inexperto, ya que gracias a su selector de temperatura las comidas obtendrán la cocción esperada. Anímate a adquirir este gran producto que trae para ti Imaco, siempre pensando en tu bienestar.  Motor de 1380 watts  Horno Rosticera de 19 litros de capacidad  Selector de funciones y resistencias independientes  Programador de tiempo de apagado hasta 60 minutos  Varilla rosticera ideal para hornear pollo, pavos, etc.  Canastilla rosticera, para presas más pequeñas  Interior de acero inoxidable de gran duración con luz de funcionamiento  Accesorios de metal, para una adecuada manipulación de los alimentos calientes  Garantía de 2 años.', 379.00, 8, 'uploads/P007_1764548759868.png', '2025-12-01 00:25:59'),
(16, 'P008', 'Estación de Desayuno Multifuncional Portátil 3 en 1: Horno, Sartén y Olla', 'La Estación de Desayuno Vivibox VVB-00039P reúne en un solo producto todo lo que necesitas para preparar comidas rápidas y completas. Su diseño inteligente integra horno eléctrico, olla multifunción y sartén antiadherente, permitiéndote freír, hervir, cocinar al vapor y hornear sin ocupar espacio extra en tu cocina.  Gracias a su potencia total de 1450W y materiales de alta calidad como acero inoxidable 304, vidrio templado y teflón, garantiza una cocción eficiente, rápida y segura. Ideal para departamentos pequeños, oficinas, cafeterías y cualquier lugar donde necesites una solución práctica y compacta para cocinar.', 129.00, 5, 'uploads/P008_1764549212350.png', '2025-12-01 00:33:32');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `venta`
--

CREATE TABLE `venta` (
  `id` int(11) NOT NULL,
  `cliente_id` int(11) NOT NULL,
  `fecha` timestamp NOT NULL DEFAULT current_timestamp(),
  `subtotal` decimal(12,2) NOT NULL,
  `igv` decimal(12,2) NOT NULL,
  `total` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `venta`
--

INSERT INTO `venta` (`id`, `cliente_id`, `fecha`, `subtotal`, `igv`, `total`) VALUES
(1, 1, '2025-11-17 17:31:30', 50.00, 9.00, 59.00),
(2, 1, '2025-11-17 17:52:46', 50.00, 9.00, 59.00),
(3, 1, '2025-11-17 17:54:03', 50.00, 9.00, 59.00),
(4, 1, '2025-11-17 18:43:13', 50.00, 9.00, 59.00),
(5, 1, '2025-11-18 01:56:46', 200.00, 36.00, 236.00),
(6, 1, '2025-11-18 02:05:45', 1800.00, 324.00, 2124.00),
(7, 1, '2025-11-24 20:19:52', 1800.00, 324.00, 2124.00),
(8, 1, '2025-11-25 13:27:10', 3200.00, 576.00, 3776.00),
(9, 1, '2025-12-01 01:45:11', 1080.00, 194.40, 1274.40),
(10, 1, '2025-12-01 03:55:11', 129.00, 23.22, 152.22),
(11, 1, '2025-12-01 03:56:20', 35.00, 6.30, 41.30),
(12, 1, '2025-12-01 03:57:37', 35.00, 6.30, 41.30),
(13, 1, '2025-12-01 03:58:30', 2799.00, 503.82, 3302.82),
(14, 1, '2025-12-01 04:27:05', 35.00, 6.30, 41.30),
(15, 1, '2025-12-01 04:28:59', 6485.90, 1167.46, 7653.36);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `venta_detalle`
--

CREATE TABLE `venta_detalle` (
  `id` int(11) NOT NULL,
  `venta_id` int(11) NOT NULL,
  `producto_id` int(11) NOT NULL,
  `codigo_producto` varchar(50) DEFAULT NULL,
  `nombre_producto` varchar(150) DEFAULT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(12,2) NOT NULL,
  `subtotal_item` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `venta_detalle`
--

INSERT INTO `venta_detalle` (`id`, `venta_id`, `producto_id`, `codigo_producto`, `nombre_producto`, `cantidad`, `precio_unitario`, `subtotal_item`) VALUES
(11, 9, 9, 'P001', 'LG Lavadora 13 kg Smart Inverter TurboDrum WT13WPBK', 1, 1080.00, 1080.00),
(12, 10, 16, 'P008', 'Estación de Desayuno Multifuncional Portátil 3 en 1: Horno, Sartén y Olla', 1, 129.00, 129.00),
(13, 11, 14, 'P006', 'Aspiradora Mano Recargable Portátil 3 en 1', 1, 35.00, 35.00),
(14, 12, 14, 'P006', 'Aspiradora Mano Recargable Portátil 3 en 1', 1, 35.00, 35.00),
(15, 13, 12, 'P004', 'refrigeradora Samsung 250L', 1, 2799.00, 2799.00),
(16, 14, 14, 'P006', 'Aspiradora Mano Recargable Portátil 3 en 1', 1, 35.00, 35.00),
(17, 15, 16, 'P008', 'Estación de Desayuno Multifuncional Portátil 3 en 1: Horno, Sartén y Olla', 4, 129.00, 516.00),
(18, 15, 9, 'P001', 'LG Lavadora 13 kg Smart Inverter TurboDrum WT13WPBK', 1, 1080.00, 1080.00),
(19, 15, 10, 'P002', 'Oster Microondas 25 L POGGM3902G', 1, 499.00, 499.00),
(20, 15, 11, 'P003', 'Oster Licuadora 1.5 L BLSTPEG‑CRT', 1, 279.90, 279.90),
(21, 15, 12, 'P004', 'refrigeradora Samsung 250L', 1, 2799.00, 2799.00),
(22, 15, 13, 'P005', 'Cocina a Gas 24\" Midea 4 Quemadores Negra MGS24FS2LFABBC', 1, 519.00, 519.00),
(23, 15, 14, 'P006', 'Aspiradora Mano Recargable Portátil 3 en 1', 1, 35.00, 35.00),
(24, 15, 15, 'P007', 'Imaco Horno Eléctrico Con Rosticero 25 Lts. HEB25R Negro', 2, 379.00, 758.00);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `administrador`
--
ALTER TABLE `administrador`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indices de la tabla `cliente`
--
ALTER TABLE `cliente`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indices de la tabla `producto`
--
ALTER TABLE `producto`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `codigo` (`codigo`);

--
-- Indices de la tabla `venta`
--
ALTER TABLE `venta`
  ADD PRIMARY KEY (`id`),
  ADD KEY `cliente_id` (`cliente_id`);

--
-- Indices de la tabla `venta_detalle`
--
ALTER TABLE `venta_detalle`
  ADD PRIMARY KEY (`id`),
  ADD KEY `venta_id` (`venta_id`),
  ADD KEY `venta_detalle_ibfk_2` (`producto_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `administrador`
--
ALTER TABLE `administrador`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `cliente`
--
ALTER TABLE `cliente`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `producto`
--
ALTER TABLE `producto`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT de la tabla `venta`
--
ALTER TABLE `venta`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT de la tabla `venta_detalle`
--
ALTER TABLE `venta_detalle`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=25;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `venta`
--
ALTER TABLE `venta`
  ADD CONSTRAINT `venta_ibfk_1` FOREIGN KEY (`cliente_id`) REFERENCES `cliente` (`id`);

--
-- Filtros para la tabla `venta_detalle`
--
ALTER TABLE `venta_detalle`
  ADD CONSTRAINT `venta_detalle_ibfk_1` FOREIGN KEY (`venta_id`) REFERENCES `venta` (`id`),
  ADD CONSTRAINT `venta_detalle_ibfk_2` FOREIGN KEY (`producto_id`) REFERENCES `producto` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
