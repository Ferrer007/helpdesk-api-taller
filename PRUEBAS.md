# Pruebas de la API - Colección de Endpoints

## Herramienta usada: Thunder Client (VS Code)

## 1. GET /api/ping
**Request:** GET http://localhost:8080/api/ping
**Response:** 200 OK
```json
{ "message": "pong" }
```

## 2. POST /api/auth/registro
**Request:** POST http://localhost:8080/api/auth/registro
**Body:**
```json
{
  "nombre": "Juan David",
  "email": "juan@test.com",
  "password": "123456"
}
```
**Response:** 201 Created
```json
{ "message": "Usuario registrado exitosamente" }
```

## 3. POST /api/auth/login
**Request:** POST http://localhost:8080/api/auth/login
**Body:**
```json
{
  "email": "juan@test.com",
  "password": "123456"
}
```
**Response:** 200 OK
```json
{
  "accessToken": "eyJhbGci...",
  "refreshToken": "uuid-generado"
}
```

## 4. POST /api/auth/refresh
**Request:** POST http://localhost:8080/api/auth/refresh
**Body:**
```json
{ "refreshToken": "uuid-generado" }
```
**Response:** 200 OK — nuevo accessToken

## 5. POST /api/auth/logout
**Request:** POST http://localhost:8080/api/auth/logout
**Body:**
```json
{ "refreshToken": "uuid-generado" }
```
**Response:** 204 No Content

## 6. POST /api/tickets
**Request:** POST http://localhost:8080/api/tickets
**Headers:** Authorization: Bearer {accessToken}
**Body:**
```json
{
  "titulo": "No puedo acceder al correo",
  "descripcion": "Me sale error de contraseña incorrecta",
  "prioridad": "ALTA"
}
```
**Response:** 201 Created — con slaVenceEn calculado a 4 horas

## 7. GET /api/tickets/mios
**Response:** 200 OK — lista de tickets del usuario autenticado

## 8. GET /api/tickets (solo SOPORTE/ADMIN)
**Response:** 200 OK (con rol ADMIN) / 403 Forbidden (con rol USUARIO)

## 9. PATCH /api/tickets/{id}/estado
**Body:**
```json
{ "estado": "EN_PROCESO" }
```
**Response:** 200 OK

## 10. GET /api/tickets/vencidos
**Response:** 200 OK — lista de tickets vencidos (solo SOPORTE/ADMIN)

## 11. POST /api/admin/soporte (solo ADMIN)
**Body:**
```json
{ "email": "maria@test.com" }
```
**Response:** 200 OK
```json
{ "message": "Usuario ascendido a SOPORTE exitosamente" }
```