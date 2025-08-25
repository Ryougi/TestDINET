# Pedidos - Carga CSV (Starter)

Microservicio Spring Boot 3 / Java 17 para cargar pedidos desde CSV, validar y persistir con arquitectura hexagonal, batching e idempotencia.

## Requisitos
- Java 17+
- Maven 3.9+
- Docker (para Postgres)

## Arranque rápido
```bash
docker compose up -d
./mvnw spring-boot:run
```
o
```bash
mvn spring-boot:run
```

## Endpoint
- `POST /pedidos/cargar` (multipart/form-data) con campo `file` y header obligatorio `Idempotency-Key`.
- Seguridad: OAuth2 Resource Server (JWT). Para desarrollo puedes desactivar temporalmente en `SecurityConfig` o proveer un JWT válido.
- OpenAPI: `/swagger-ui` y `/v3/api-docs` en runtime.

## Batching
El tamaño de lote es configurable con `app.carga-pedidos.batch-size` (default 500). Cada lote precarga clientes y zonas para minimizar consultas.

## Idempotencia
Se calcula el hash SHA-256 del archivo recibido y se guarda junto con el header `Idempotency-Key` en `cargas_idempotencia`. Si la combinación ya existe, la carga no se reprocesa.

## Observabilidad
Logs JSON con `correlationId` (header `X-Correlation-Id` o generado).

## Migraciones
Flyway `V1__init.sql` crea tablas `clientes`, `zonas`, `pedidos`, `cargas_idempotencia`.

## Samples
Ver `/samples/pedidos_ok.csv`.

## Postman
Ver `/postman/PedidosCarga.postman_collection.json`.

## Testing
Incluye pruebas unitarias de reglas de dominio. Ejecutar `mvn test`.

## Decisiones de diseño
- Arquitectura hexagonal con puertos para catálogos y repositorio de pedidos.
- Validación de `fechaEntrega` contra zona horaria `America/Lima`.
- Seguridad con Resource Server (JWT) estándar de Spring Security.
