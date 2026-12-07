# Arquitectura de TaskFlow

TaskFlow es una API REST construida con Spring Boot. Su código Java vive bajo `com.taskflow` y separa el transporte HTTP, los casos de uso, el dominio y el acceso a datos. La aplicación arranca desde `TaskflowApiApplication`, en `src/main/java/com/taskflow/TaskflowApiApplication.java`.

## Capas y paquetes

El recorrido habitual sigue esta dirección:

`controller` → `service` → `repository` → base de datos

El paquete `model` contiene las entidades y su comportamiento; los DTO y los mappers separan esas entidades del contrato HTTP.

| Paquete | Responsabilidad y ejemplos |
| --- | --- |
| `com.taskflow.controller` | Endpoints y traducción HTTP. `TaskController`, `ProjectController` y `AuthController` reciben solicitudes, delegan y devuelven respuestas. |
| `com.taskflow.dto` | Contratos de entrada y salida. `TaskRequest` y `TaskResponse` describen los datos que la API acepta y entrega; no exponen entidades JPA. |
| `com.taskflow.mapper` | Conversión manual entre DTO y dominio. `TaskMapper` transforma solicitudes en entidades y entidades en respuestas. |
| `com.taskflow.service` | Casos de uso y coordinación entre repositorios y dominio. `TaskService` trabaja con tareas; `ProjectService` trabaja con proyectos y verifica relaciones necesarias. |
| `com.taskflow.model` | Entidades y reglas del dominio. `Task`, `Project`, `User`, `TaskStatus`, `Priority` y `Role`. |
| `com.taskflow.repository` | Interfaces de Spring Data JPA. `TaskRepository`, `ProjectRepository` y `UserRepository` proporcionan persistencia y consultas derivadas. |
| `com.taskflow.security` y `com.taskflow.config` | Autenticación y configuración. `JwtAuthenticationFilter`, `JwtService`, `ProjectSecurity` y `SecurityConfig`. |
| `com.taskflow.advice` y `com.taskflow.exception` | Traducción centralizada de errores HTTP y excepciones del dominio. `GlobalExceptionHandler` genera respuestas uniformes. |

Las clases principales están en `src/main/java/com/taskflow/controller/TaskController.java`, `src/main/java/com/taskflow/service/TaskService.java`, `src/main/java/com/taskflow/model/Task.java`, `src/main/java/com/taskflow/mapper/TaskMapper.java` y `src/main/java/com/taskflow/repository/TaskRepository.java`.

## Recorrido de `POST /projects/{projectId}/tasks`

1. **Seguridad de la solicitud.** La ruta está protegida: debe llegar un JWT válido en `Authorization: Bearer <token>`. `JwtAuthenticationFilter` valida el token y coloca la autenticación en el contexto de Spring Security antes de que la solicitud llegue al controlador.
2. **Controlador y validación de entrada.** `TaskController.createTask` recibe `projectId` de la ruta y un `TaskRequest` del JSON. `@Valid` aplica las restricciones de forma del DTO, como título no vacío y longitud de 3 a 120 caracteres, y prioridad obligatoria.
3. **Comprobación del proyecto.** El controlador llama a `ProjectService.buscarPorId(projectId)`. Si no existe, lanza `ProjectNotFoundException` y la solicitud termina en 404; no se intenta guardar la tarea.
4. **Caso de uso y creación de dominio.** El controlador llama a `TaskService.crear(request, projectId)`. El servicio delega la conversión a `TaskMapper.aEntidadNueva`, que invoca `Task.crear(...)`. El identificador del proyecto proviene de la ruta, no del JSON.
5. **Reglas del modelo.** `Task.crear` aplica las reglas de creación: el título debe ser válido, toda tarea debe tener proyecto y la fecha límite no puede estar en el pasado. Inicializa la tarea con estado `TODO` e identificador aún nulo. Si falla una regla de dominio, `TaskValidationException` se convierte en 400 mediante `GlobalExceptionHandler`.
6. **Persistencia.** `TaskService` entrega la entidad a `TaskRepository.save`. Spring Data JPA/Hibernate inserta la fila en `tasks`; la base asigna el identificador. `Task` mapea `projectId` a `project_id` y almacena estados y prioridades como texto.
7. **Respuesta.** `TaskController` convierte la entidad a `TaskResponse` usando `TaskMapper.aResponse` y responde `201 Created`, con `Location` apuntando a `/tasks/{id}` y el DTO en el cuerpo.

Los archivos de este flujo son `src/main/java/com/taskflow/controller/TaskController.java`, `src/main/java/com/taskflow/dto/TaskRequest.java`, `src/main/java/com/taskflow/service/ProjectService.java`, `src/main/java/com/taskflow/service/TaskService.java`, `src/main/java/com/taskflow/mapper/TaskMapper.java`, `src/main/java/com/taskflow/model/Task.java`, `src/main/java/com/taskflow/repository/TaskRepository.java` y `src/main/java/com/taskflow/advice/GlobalExceptionHandler.java`.

## Reglas de negocio

Las invariantes y el comportamiento propio de una tarea pertenecen a `Task`, no al controlador: por ejemplo, `Task.crear(...)` rechaza fechas pasadas y `Task.setStatus(...)` impide pasar a `DONE` sin responsable. La entidad también calcula si está vencida. El constructor de rehidratación permite fechas pasadas para que una tarea vencida existente pueda volver a leerse.

`TaskService` coordina estas reglas con la persistencia, pero no las duplica: al cambiar el estado, traduce la excepción de validación del dominio a `TaskStateException`, que `GlobalExceptionHandler` responde como 422. Las restricciones de formato del JSON viven en `TaskRequest`; la comprobación de que el proyecto referenciado existe forma parte del flujo HTTP de `TaskController` y `ProjectService`.

## Seguridad con JWT

`SecurityConfig` declara una cadena sin sesión (`STATELESS`). Permite sin token las rutas de autenticación `/auth/**`, `/info`, Swagger, la consola H2 y los recursos de la UI; las demás rutas requieren autenticación. También configura BCrypt para contraseñas y habilita `@PreAuthorize`.

El registro y el inicio de sesión pasan por `AuthController` y `AuthService`. En el login, `AuthenticationManager` valida las credenciales usando `JpaUserDetailsService`, el repositorio de usuarios y BCrypt. `JwtService` firma un token con el nombre de usuario como sujeto y una fecha de expiración. El claim de rol del token es informativo: al recibir cada solicitud, `JwtAuthenticationFilter` valida firma y expiración, carga los datos y authorities actuales del usuario y establece la autenticación para el resto de la cadena. El payload JWT está firmado, no cifrado.

Sin token, o con uno inválido o expirado, la API responde 401. Un usuario autenticado sin permiso recibe 403. La operación que añade una regla de autorización dependiente de datos es borrar un proyecto: `ProjectController` aplica `@PreAuthorize` para permitir al administrador o al propietario, consultando `ProjectSecurity`.

La configuración está en `src/main/java/com/taskflow/config/SecurityConfig.java`; el filtro y servicio JWT, en `src/main/java/com/taskflow/security/JwtAuthenticationFilter.java` y `src/main/java/com/taskflow/security/JwtService.java`; el flujo de credenciales, en `src/main/java/com/taskflow/controller/AuthController.java` y `src/main/java/com/taskflow/service/AuthService.java`.

## Organización de los tests

Los tests están separados por alcance bajo `src/test/java/com/taskflow`:

- **Unitarios (`unit`)**: prueban lógica aislada, normalmente sin iniciar Spring. Por ejemplo, `TaskServiceTest` usa Mockito para sustituir el repositorio y `TaskValidationTest` prueba reglas del dominio. Ver `src/test/java/com/taskflow/unit/TaskServiceTest.java` y `src/test/java/com/taskflow/unit/TaskValidationTest.java`.
- **Slices (`slice`)**: levantan solo la capa que se quiere probar. `TaskControllerTest` usa `@WebMvcTest` y mocks para servicios; `TaskRepositoryTest` usa `@DataJpaTest` y H2 en memoria para el mapeo y las consultas JPA. Ver `src/test/java/com/taskflow/slice/TaskControllerTest.java` y `src/test/java/com/taskflow/slice/TaskRepositoryTest.java`.
- **Integración (`integration`)**: `@SpringBootTest` comprueba componentes conectados. `SecurityRulesTest` prueba JWT y autorización, mientras `FlujoCompletoE2ETest` recorre registro, login, creación de proyecto y tarea, cambio de estado y lectura. Estos tests usan el perfil `test` y H2 en memoria. Ver `src/test/java/com/taskflow/integration/SecurityRulesTest.java` y `src/test/java/com/taskflow/integration/FlujoCompletoE2ETest.java`.
- **PostgreSQL con Testcontainers**: `TaskRepositoryPostgresIT` valida el repositorio contra PostgreSQL. Su nombre `*IT.java` la excluye de la ejecución normal de Maven; el perfil `docker-it` del `pom.xml` la habilita con `-Ddocker.tests=true` y requiere Docker. Ver `src/test/java/com/taskflow/integration/TaskRepositoryPostgresIT.java`.

La configuración de perfiles y ejecución de tests está en `pom.xml`.
La regla de fecha límite al crear vive en `Task.crear` (`src/main/java/com/taskflow/model/Task.java`).
