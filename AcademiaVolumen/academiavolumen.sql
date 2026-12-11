-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: localhost
-- Tiempo de generación: 03-12-2026 a las 12:59:57
-- Versión del servidor: 10.4.28-MariaDB
-- Versión de PHP: 8.2.4
CREATE DATABASE IF NOT EXISTS `academiavolumen` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE `academiavolumen`;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `academiavolumen`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `alumno`
--

CREATE TABLE `alumno` (
  `rut` varchar(12) NOT NULL,
  `nombre_completo` varchar(100) NOT NULL,
  `telefono` varchar(9) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `curso_musica`
--

CREATE TABLE `curso_musica` (
  `id` int(11) NOT NULL,
  `id_tipo` int(11) NOT NULL,
  `codigo` varchar(10) NOT NULL,
  `rut_alumno` varchar(12) NOT NULL,
  `nivel` varchar(20) NOT NULL,
  `duracion_minutos` int(11) NOT NULL,
  `estado` varchar(20) NOT NULL,
  `estilo_musical` varchar(30) DEFAULT NULL,
  `cuerdas_acustica` int(11) DEFAULT NULL,
  `genero_enfoque` varchar(30) DEFAULT NULL,
  `modalidad_clase` varchar(20) DEFAULT NULL,
  `tecnica_principal` varchar(30) DEFAULT NULL,
  `cuerdas_bajo` int(11) DEFAULT NULL
) ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `tipo_curso`
--

CREATE TABLE `tipo_curso` (
  `id_tipo` int(11) NOT NULL,
  `descripcion` varchar(40) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

--
-- Volcado de datos para la tabla `tipo_curso`
--

INSERT INTO `tipo_curso` (`id_tipo`, `descripcion`) VALUES
(3, 'Bajo Eléctrico'),
(1, 'Guitarra Acústica'),
(2, 'Guitarra Eléctrica');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `alumno`
--
ALTER TABLE `alumno`
  ADD PRIMARY KEY (`rut`);

--
-- Indices de la tabla `curso_musica`
--
ALTER TABLE `curso_musica`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_curso_codigo` (`codigo`),
  ADD KEY `fk_curso_tipo` (`id_tipo`),
  ADD KEY `fk_curso_alumno` (`rut_alumno`);

--
-- Indices de la tabla `tipo_curso`
--
ALTER TABLE `tipo_curso`
  ADD PRIMARY KEY (`id_tipo`),
  ADD UNIQUE KEY `uq_tipo_curso_descripcion` (`descripcion`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `curso_musica`
--
ALTER TABLE `curso_musica`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `curso_musica`
--
ALTER TABLE `curso_musica`
  ADD CONSTRAINT `fk_curso_alumno` FOREIGN KEY (`rut_alumno`) REFERENCES `alumno` (`rut`),
  ADD CONSTRAINT `fk_curso_tipo` FOREIGN KEY (`id_tipo`) REFERENCES `tipo_curso` (`id_tipo`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
