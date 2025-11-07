-- V1__init.sql: inicializa esquema mínimo para PPAI Sismos
-- Compatible con H2 y MySQL

-- Roles
CREATE TABLE IF NOT EXISTS roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion VARCHAR(255)
);

-- Empleados
CREATE TABLE IF NOT EXISTS empleados (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100),
  apellido VARCHAR(100),
  mail VARCHAR(200),
  telefono VARCHAR(50),
  rol_id BIGINT,
  FOREIGN KEY (rol_id) REFERENCES roles(id)
);

-- Usuarios
CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre_usuario VARCHAR(100),
  contrasena VARCHAR(200),
  empleado_id BIGINT,
  FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);

-- Sesiones
CREATE TABLE IF NOT EXISTS sesiones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT,
  fecha_inicio TIMESTAMP,
  fecha_fin TIMESTAMP NULL,
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

-- Estaciones sismologicas
CREATE TABLE IF NOT EXISTS estaciones_sismologicas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  codigo_estacion VARCHAR(50),
  nombre VARCHAR(200),
  latitud VARCHAR(50),
  longitud VARCHAR(50),
  documento_certificacion_adquirido BOOLEAN,
  nro_certificacion_adquisicion VARCHAR(100)
);

-- Estados OI
CREATE TABLE IF NOT EXISTS estados_oi (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL
);

-- Estados Sismografo
CREATE TABLE IF NOT EXISTS estados_sismografo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL
);

-- Ordenes de inspeccion
CREATE TABLE IF NOT EXISTS ordenes_inspeccion (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  numero_orden INT UNIQUE,
  fecha_hora_inicio TIMESTAMP,
  fecha_hora_finalizacion TIMESTAMP,
  fecha_hora_cierre TIMESTAMP NULL,
  observacion_cierre TEXT,
  empleado_id BIGINT,
  estado_oi_id BIGINT,
  estacion_sismologica_id BIGINT,
  FOREIGN KEY (empleado_id) REFERENCES empleados(id),
  FOREIGN KEY (estado_oi_id) REFERENCES estados_oi(id),
  FOREIGN KEY (estacion_sismologica_id) REFERENCES estaciones_sismologicas(id)
);

-- Sismografos
CREATE TABLE IF NOT EXISTS sismografos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  estacion_sismologica_id BIGINT,
  identificador VARCHAR(100),
  nro_serie VARCHAR(100),
  fecha_adquisicion TIMESTAMP,
  FOREIGN KEY (estacion_sismologica_id) REFERENCES estaciones_sismologicas(id)
);

-- Motivos Tipo
CREATE TABLE IF NOT EXISTS motivos_tipo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  descripcion VARCHAR(255) NOT NULL
);

-- Cambio Estado Sismografo
CREATE TABLE IF NOT EXISTS cambio_estado_sismografo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  sismografo_id BIGINT,
  fecha TIMESTAMP,
  motivo_fuera_servicio_id BIGINT,
  comentario TEXT,
  empleado_id BIGINT,
  FOREIGN KEY (sismografo_id) REFERENCES sismografos(id),
  FOREIGN KEY (motivo_fuera_servicio_id) REFERENCES motivos_tipo(id),
  FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);

-- Tabla básica de notificaciones
CREATE TABLE IF NOT EXISTS notificaciones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  orden_id BIGINT,
  sistema_destino VARCHAR(100),
  destinatario VARCHAR(255),
  estado VARCHAR(50),
  intentos INT DEFAULT 0,
  last_error TEXT,
  fecha_envio TIMESTAMP NULL,
  FOREIGN KEY (orden_id) REFERENCES ordenes_inspeccion(id)
);

-- ========================================================
-- DATOS MAESTROS - Deben existir en producción
-- ========================================================

-- Roles del sistema
INSERT INTO roles (nombre, descripcion) VALUES 
  ('ResponsableDeInspecciones', 'Responsable de realizar inspecciones'),
  ('AnalistaSupervisor', 'Supervisor de análisis sísmicos'),
  ('ResponsableEnReparacion', 'Responsable de reparaciones'),
  ('AnalistaEnSismos', 'Analista especializado en sismos'),
  ('EncargadoDeInstalaciones', 'Encargado de instalaciones de equipos');

-- Estados de Orden de Inspección
INSERT INTO estados_oi (nombre) VALUES 
  ('Realizada'),
  ('Cerrada'),
  ('PendienteDeRealizacion'),
  ('ParcialmenteRealizada');

-- Estados de Sismógrafo
INSERT INTO estados_sismografo (nombre) VALUES 
  ('EnEsperaDeCertificacion'),
  ('EnInstalacion'),
  ('EnLinea'),
  ('DeBaja'),
  ('Disponible'),
  ('FueraDeServicio'),
  ('HabilitadoASerIncluido'),
  ('IncluidoEnPlanDeConstruccion'),
  ('InhabilitadoPorInspeccion'),
  ('Reclamado');

-- Tipos de Motivo
INSERT INTO motivos_tipo (descripcion) VALUES 
  ('Averia por vibracion'),
  ('Desgaste de componente'),
  ('Fallo en el sistema de registro'),
  ('Vandalismo'),
  ('Fallo en la fuente de alimentacion');

COMMIT;
