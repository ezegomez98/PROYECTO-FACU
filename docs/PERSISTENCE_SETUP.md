PERSISTENCE SETUP
=================

This document explains how to run the application with the production MySQL profile and how notifications are handled.

1) MySQL production profile
---------------------------
- File: `src/main/resources/application-prod.properties`
- Edit credentials and URL before starting the application in prod.
- Flyway is enabled and will apply migrations from `classpath:db/migration` on startup.

Run with the `prod` profile:

```powershell
mvn -Dspring-boot.run.profiles=prod -DskipTests spring-boot:run
```

Or build and run the jar with:

```powershell
mvn -DskipTests clean package
java -jar target/ppai-sismos-springboot-1.0.0.jar --spring.profiles.active=prod
```

2) How notifications are persisted and sent
-------------------------------------------
- The closure service publishes a `NotificacionEvento` after preparing the notification content.
- A `NotificacionListener` listens for that event with `@TransactionalEventListener(phase = AFTER_COMMIT)` so that the DB commit has completed.
- The listener:
  - Persists a `Notificacion` record for the EMAIL destination (destinatario = domain of responsible repair emails),
  - Persists one `Notificacion` record per monitor that will be notified,
  - Calls the existing observer notification flow (`gestor.notificar()`) to show UI popups for monitors and email boundary.

3) Notes
--------
- In development the application still uses H2 (see `application.properties`).
- Flyway migration V1__init.sql contains DDL for the main domain tables.
- For CI or local MySQL testing, consider using Testcontainers to run an ephemeral MySQL instance.

If you want, I can also:
- Change the listener to insert the actual `OrdenDeInspeccion` reference in `Notificacion.orden` (now `null` for simplicity) and add retries.
- Add integration tests that run Flyway and verify notificaciones are created.
