CREATE TABLE IF NOT EXISTS roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS empleados (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100),
  apellido VARCHAR(100),
  mail VARCHAR(200),
  telefono VARCHAR(50),
  rol_id BIGINT,
  FOREIGN KEY (rol_id) REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre_usuario VARCHAR(100),
  contrasena VARCHAR(200),
  empleado_id BIGINT,
  FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);

CREATE TABLE IF NOT EXISTS sesiones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT,
  fecha_inicio TIMESTAMP,
  fecha_fin TIMESTAMP NULL,
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS estaciones_sismologicas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  codigo_estacion VARCHAR(50),
  nombre VARCHAR(200),
  latitud VARCHAR(50),
  longitud VARCHAR(50),
  documento_certificacion_adquirido BOOLEAN,
  nro_certificacion_adquisicion VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS estados_oi (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS estados_sismografo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL
);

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

CREATE TABLE IF NOT EXISTS sismografos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  estacion_sismologica_id BIGINT,
  estado_sismografo_id BIGINT,
  identificador VARCHAR(100),
  nro_serie VARCHAR(100),
  fecha_adquisicion TIMESTAMP,
  FOREIGN KEY (estacion_sismologica_id) REFERENCES estaciones_sismologicas(id),
  FOREIGN KEY (estado_sismografo_id) REFERENCES estados_sismografo(id)
);

CREATE TABLE IF NOT EXISTS motivos_tipo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  descripcion VARCHAR(255) NOT NULL
);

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


CREATE TABLE IF NOT EXISTS notificaciones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  identificacion_sismografo VARCHAR(100) NOT NULL,
  estado VARCHAR(50) NOT NULL,
  fecha_hora TIMESTAMP NOT NULL,
  motivos_y_comentarios TEXT,
  orden_id BIGINT,
  FOREIGN KEY (orden_id) REFERENCES ordenes_inspeccion(id)
);

INSERT INTO roles (nombre, descripcion) VALUES 
  ('ResponsableDeInspecciones', 'Responsable de realizar inspecciones'),
  ('AnalistaSupervisor', 'Supervisor de análisis sísmicos'),
  ('ResponsableEnReparacion', 'Responsable de reparaciones'),
  ('AnalistaEnSismos', 'Analista especializado en sismos'),
  ('EncargadoDeInstalaciones', 'Encargado de instalaciones de equipos');

INSERT INTO estados_oi (nombre) VALUES 
  ('Realizada'),
  ('Cerrada'),
  ('PendienteDeRealizacion'),
  ('ParcialmenteRealizada');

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

INSERT INTO motivos_tipo (descripcion) VALUES 
  ('Averia por vibracion'),
  ('Desgaste de componente'),
  ('Fallo en el sistema de registro'),
  ('Vandalismo'),
  ('Fallo en la fuente de alimentacion');

COMMIT;
