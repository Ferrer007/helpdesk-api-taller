# API de Mesa de Ayuda (Helpdesk) con SLA - Spring Boot + JWT

## Descripción
API REST para gestión de tickets de soporte técnico con autenticación JWT,
control de acceso por roles (RBAC) y cálculo automático de SLA.

## Stack tecnológico
- Java 17
- Spring Boot 3.x
- Spring Security + JWT (jjwt)
- Spring Data JPA
- H2 Database (en memoria)
- Lombok

## Cómo ejecutar el proyecto

1. Clonar el repositorio
2. Ejecutar: `./mvnw spring-boot:run` (Linux/Mac) o `.\mvnw spring-boot:run` (Windows)
3. La API queda disponible en `http://localhost:8080`
4. Consola H2 disponible en `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:helpdeskdb`
   - Usuario: `sa`
   - Password: (vacío)

## Estrategia de Refresh Token

Se eligió la **Opción A: Persistido en base de datos**.

Se creó una entidad `RefreshToken` con los campos: id, token, usuario, expiraEn y revocado.
Esta estrategia se eligió porque permite:
- Revocar tokens de forma real en el logout (marcando `revocado = true`)
- Invalidar sesiones específicas sin afectar otras
- Auditar y controlar el ciclo de vida completo del token

## Endpoints principales

### Públicos
- POST /api/auth/registro
- POST /api/auth/login
- POST /api/auth/refresh
- GET /api/ping

### Autenticados
- POST /api/auth/logout
- POST /api/tickets
- GET /api/tickets/mios
- GET /api/tickets/{id}

### Por rol (SOPORTE/ADMIN)
- GET /api/tickets
- PATCH /api/tickets/{id}/estado
- GET /api/tickets/vencidos

### Solo ADMIN
- POST /api/admin/soporte

## Reglas de negocio implementadas
- Cálculo automático de SLA según prioridad: ALTA=4h, MEDIA=24h, BAJA=72h
- Un ticket se considera vencido si la fecha actual supera `slaVenceEn` y el estado no es RESUELTO
- Un usuario con rol USUARIO solo puede ver sus propios tickets
- Las contraseñas se almacenan cifradas con BCrypt

## Autor
Juan David Ferrer Castillo 