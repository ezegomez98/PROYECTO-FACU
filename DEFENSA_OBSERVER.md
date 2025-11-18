
## 1. Revisión del Diagrama de Clases
- El diagrama de clases incluye las interfaces `ISujeto` y `IObservadorCierreOI`, junto con las clases concretas `InterfazEmail` y `InterfazMonitor` que implementan el patrón Observer.
- Las relaciones entre sujeto y observadores están representadas: el sujeto (`GestorCierreOI`) mantiene una lista de observadores y los notifica.

## 2. Revisión de las Clases del Patrón Observer
- **ISujeto** define los métodos `notificar()`, `suscribir()`, y `quitar()`.
- **IObservadorCierreOI** define el método `enviarNotificacion(...)` con los parámetros requeridos por el caso de uso.
- Las clases `InterfazEmail` y `InterfazMonitor` implementan la interfaz y definen la lógica específica para mostrar notificaciones (por email y por monitor).
- Se eligió que cada clase observadora implemente el método, permitiendo personalizar el comportamiento de la notificación según el canal (no se usó implementación por defecto).

## 3. Implementación Paso a Paso del Patrón Observer

- El sujeto (`GestorCierreOI`) mantiene una lista de observadores y los notifica al cerrar una orden de inspección.
- Se suscribe una única instancia de cada observador (`InterfazEmail` y `InterfazMonitor`), evitando duplicados en las notificaciones.
- La delegación y el polimorfismo se aplican correctamente: el método `notificar()` recorre la lista y llama a `enviarNotificacion()` en cada observador, garantizando que cada uno reciba la notificación una sola vez.
- Los mensajes y parámetros enviados concuerdan con los del diagrama de secuencia y los requerimientos del caso de uso.

## 4. Levantamiento de Datos desde la Base de Datos
- Los datos se levantan usando Spring Data JPA. Por ejemplo, los métodos de los repositories (`findByEmpleadoId`, `findByEstacionSismologicaId`, etc.) permiten obtener entidades y relaciones desde la base de datos.
- Se eligió el esquema de persistencia basado en **framework** (Spring Data JPA + Hibernate), por su robustez y facilidad de integración con el resto del proyecto.

## 5. Implementación de un Repository
- Ejemplo: `NotificacionRepository` extiende `JpaRepository<Notificacion, Long>`, lo que permite operaciones CRUD y consultas personalizadas sobre la entidad `Notificacion`.
- La persistencia de notificaciones se realiza en el listener de eventos, asegurando que los datos se guarden después del commit de la transacción principal.

## 6. Guardado de Datos en la Base de Datos
- Al cerrar una orden, se crea y guarda una entidad `Notificacion` con los datos relevantes (sismógrafo, estado, fecha/hora, motivos y comentarios).
- Se puede verificar la persistencia real usando la consola de H2, DBBrowser o cualquier cliente SQL, consultando la tabla `notificaciones`.

---

## Ejemplo de Flujo Completo

1. El usuario cierra una orden de inspección.
2. El `GestorCierreOI` actualiza la orden y el sismógrafo, prepara los datos de notificación y publica el evento.
3. El listener de eventos persiste las notificaciones y llama a `notificar()` en los observadores (`InterfazEmail`, `InterfazMonitor`).
4. Cada observador muestra la notificación correspondiente (ventana emergente por email o monitor). Se garantiza que cada destinatario recibe una sola notificación por canal.
5. Los datos quedan guardados en la base de datos y pueden ser consultados para auditoría.

---

