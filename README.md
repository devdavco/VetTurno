# VetTurno — Agenda Digital de Veterinaria Huellitas

API REST desarrollada con Spring Boot para ordenar la atención diaria de **Veterinaria Huellitas**, fundada por Doña Marta junto al doctor Andrés y la recepcionista Paula. Permite registrar responsables, mascotas y veterinarios, agendar citas futuras sin cruces de horario por profesional y consultar la agenda de forma segura y persistente.

---

## Alcance del MVP

* **Incluye:** Registro y login con JWT, roles `USER` y `ADMIN`, gestión de propietarios, mascotas, veterinarios y citas, validación de fechas futuras, prevención de horarios duplicados por veterinario, consulta de agenda general y por veterinario, manejo global de errores (`ApiError`), persistencia en MySQL y documentación interactiva con Swagger/OpenAPI.
* **Fuera de alcance:** Historia clínica, diagnósticos, facturación, inventario, envío de recordatorios por correo/WhatsApp e interfaz gráfica web o móvil.

---

## Tecnologías utilizadas

* **Lenguaje:** Java 17
* **Framework:** Spring Boot (Web MVC, Data JPA, Security, Validation)
* **Base de datos:** MySQL 8
* **Seguridad:** JWT (`jjwt` 0.12.6) y cifrado `BCrypt`
* **Documentación:** Springdoc OpenAPI / Swagger UI
* **Construcción:** Maven

---

## Arquitectura del proyecto

El proyecto sigue una arquitectura por capas dentro del paquete base `com.huellitas.veterinaria`:

* `model/`: Entidades JPA (`Propietario`, `Mascota`, `Veterinario`, `Cita`, `Usuario`) y enum `Rol`.
* `repository/`: Interfaces `JpaRepository` y consultas derivadas.
* `dto/`: Contratos de entrada (`*Request`) y salida plana (`*DTO`, `AuthResponse`) para evitar recursión JSON.
* `service/`: Lógica de negocio, resolución de relaciones y reglas de agenda.
* `controller/`: Endpoints REST con respuestas `ResponseEntity` y códigos HTTP semánticos.
* `security/`: Generación/validación de JWT (`JwtService`), filtro (`JwtAuthFilter`), `UsuarioDetailsService` y reglas de acceso (`SecurityConfig`).
* `exception/`: Formato estándar `ApiError` y manejador centralizado `GlobalExceptionHandler`.
* `config/`: Configuración de OpenAPI (`OpenApiConfig`).

---

## Configuración y ejecución local

### 1. Requisitos previos
* Java 17 instalado.
* MySQL Server en ejecución con una base de datos vacía llamada `huellitas_db`:
  ```sql
  CREATE DATABASE huellitas_db;
  ```

### 2. Variables de entorno
Configura las siguientes variables de entorno antes de arrancar la aplicación:

| Variable | Descripción | Ejemplo |
| :--- | :--- | :--- |
| `USER_DB` | Usuario de tu servidor MySQL local | `root` |
| `PASS_DB` | Contraseña de tu servidor MySQL local | `tu_contraseña_mysql` |
| `SECRET_KEY` | Clave secreta para firmar JWT (mínimo 32 caracteres) | `clave_secreta_vetturno_huellitas_2026` |

### 3. Ejecutar el proyecto
Desde la raíz del repositorio:

* **Windows:**
  ```bash
  .\mvnw.cmd spring-boot:run
  ```
* **macOS / Linux:**
  ```bash
  ./mvnw spring-boot:run
  ```

### 4. Acceder a Swagger UI
Con el servidor activo, abre en el navegador:
`http://localhost:8080/swagger-ui/index.html`

---

## Modelo de datos y reglas de negocio

| Entidad | Campos principales | Reglas clave |
| :--- | :--- | :--- |
| **Propietario** | `id`, `nombre`, `telefono`, `email` | Nombre y teléfono obligatorios; email válido y único; puede tener varias mascotas. |
| **Mascota** | `id`, `nombre`, `especie`, `raza`, `propietario` | Nombre, especie y propietario existente obligatorios; pertenece a un solo responsable. |
| **Veterinario** | `id`, `nombre`, `especialidad` | Nombre y especialidad obligatorios; solo `ADMIN` puede registrarlo. |
| **Cita** | `id`, `fechaHora`, `motivo`, `mascota`, `veterinario` | Fecha estrictamente futura; motivo obligatorio; no puede coincidir con otra cita del mismo veterinario. |
| **Usuario** | `id`, `email`, `password`, `rol` | Email único; contraseña cifrada con `BCrypt`; rol `USER` o `ADMIN` almacenado como texto. |

---

## Endpoints y control de roles

| Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Público | Registra un usuario con rol `USER` y devuelve JWT (`200`). |
| `POST` | `/api/auth/login` | Público | Autentica credenciales y devuelve JWT (`200`). |
| `POST` | `/api/propietarios` | `USER` / `ADMIN` | Registra un responsable (`201`). |
| `GET` | `/api/propietarios` | `USER` / `ADMIN` | Lista responsables mediante DTO (`200`). |
| `POST` | `/api/mascotas` | `USER` / `ADMIN` | Registra una mascota asociada a un propietario (`201`). |
| `GET` | `/api/mascotas` | `USER` / `ADMIN` | Lista mascotas sin anidar colecciones (`200`). |
| `POST` | `/api/veterinarios` | `ADMIN` | Registra un veterinario (`201`); `USER` recibe `403`. |
| `GET` | `/api/veterinarios` | `USER` / `ADMIN` | Lista veterinarios disponibles (`200`). |
| `POST` | `/api/citas` | `USER` / `ADMIN` | Agenda una cita futura sin cruce de horario (`201`). |
| `GET` | `/api/citas` | `USER` / `ADMIN` | Consulta toda la agenda mediante DTO (`200`). |
| `GET` | `/api/citas/veterinario/{id}` | `USER` / `ADMIN` | Filtra las citas de un veterinario específico (`200`). |

---

## Orden recomendado para probar el flujo

1. Registrar a Paula (`POST /api/auth/register`) y probar un `POST /api/veterinarios` para verificar el bloqueo `403 Forbidden`.
2. Registrar a Doña Marta (`POST /api/auth/register`), actualizar su rol a `ADMIN` en MySQL (`UPDATE usuarios SET rol = 'ADMIN' WHERE email = '...';`) e iniciar sesión (`POST /api/auth/login`).
3. Autorizar en Swagger UI usando el botón **Authorize** (`Bearer <token>`).
4. Crear un veterinario (`POST /api/veterinarios`).
5. Crear un propietario (`POST /api/propietarios`).
6. Crear una mascota vinculada al propietario (`POST /api/mascotas`).
7. Agendar una cita futura válida (`POST /api/citas`) y verificar la agenda general y filtrada por veterinario.

---

## Matriz de pruebas manuales

| # | Escenario | Resultado esperado | Estado HTTP | Resultado real |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Inicio de aplicación con MySQL disponible | Servidor activo y tablas creadas | N/A | Aprobado — tablas generadas por Hibernate |
| 2 | Registro válido de Paula | Devuelve token JWT y guarda hash BCrypt en MySQL | `200 OK` | Aprobado — token emitido y clave cifrada con BCrypt |
| 3 | Registro con email inválido y clave corta | Rechazo con `ApiError` y errores por campo | `400 Bad Request` | Aprobado — respuesta controlada con mapa `errores` |
| 4 | Login con credenciales válidas | Devuelve token JWT vigente | `200 OK` | Aprobado — JWT firmado devuelto |
| 5 | `GET /api/citas` sin token | Acceso rechazado por Spring Security | `403 Forbidden` | Aprobado — acceso bloqueado sin Bearer token |
| 6 | `POST /api/veterinarios` con usuario `USER` | Permiso denegado | `403 Forbidden` | Aprobado — rol `USER` rechazado |
| 7 | `POST /api/veterinarios` con usuario `ADMIN` | Veterinario creado y persistido | `201 Created` | Aprobado — veterinario guardado en MySQL |
| 8 | Creación válida de propietario | Propietario creado sin colecciones anidadas | `201 Created` | Aprobado — `PropietarioDTO` plano devuelto |
| 9 | Creación de mascota con propietario existente | Mascota creada con nombre de propietario en DTO | `201 Created` | Aprobado — relación resuelta correctamente |
| 10 | Creación de mascota con propietario inexistente | Rechazo controlado sin insertar fila | `400 Bad Request` | Aprobado — `ApiError` sin trazas internas |
| 11 | Cita futura con referencias válidas | Cita agendada y persistida en MySQL | `201 Created` | Aprobado — `CitaDTO` devuelto y persistido |
| 12 | Cita con fecha pasada | Rechazo controlado por `@Future` | `400 Bad Request` | Aprobado — validación de fecha futura activa |
| 13 | Segundo intento con mismo veterinario y horario | Rechazo por cruce de horario; se conserva una sola cita | `400 Bad Request` | Aprobado — duplicado bloqueado en `CitaService` |
| 14 | Filtro de citas por veterinario | Devuelve solo las citas del veterinario consultado | `200 OK` | Aprobado — filtrado exacto por `veterinarioId` |
| 15 | Reinicio de aplicación y consulta en Swagger | Datos persisten en MySQL y flujo protegido funciona | `200 OK` | Aprobado — registros intactos tras reiniciar |

---

## Errores frecuentes

* **`400 Bad Request` al agendar cita:** Verifica que `fechaHora` sea estrictamente posterior a la hora actual del servidor, que `mascotaId` y `veterinarioId` existan en la base de datos y que el veterinario no tenga ya otra cita a esa misma hora.
* **`403 Forbidden` al consultar o crear:** Asegúrate de haber iniciado sesión, copiado el token y pegado el valor en el botón **Authorize** de Swagger UI (o en el header `Authorization: Bearer <token>`). Si intentas crear un veterinario, verifica que tu usuario tenga rol `ADMIN`.
* **Error de conexión a MySQL al arrancar:** Confirma que el servicio de MySQL esté activo, que la base `huellitas_db` exista y que las variables `USER_DB`, `PASS_DB` y `SECRET_KEY` estén definidas.

---

## Nota sobre el uso de IA

Se utilizó asistencia de IA como apoyo para auditar la estructura por capas frente al contrato funcional, contrastar validaciones de Bean Validation y reglas de negocio en la capa de servicio, y verificar la configuración de seguridad stateless con JWT y el manejador global de excepciones. Todo el código integrado fue probado manualmente y contrastado con los apuntes y ejemplos del módulo.
