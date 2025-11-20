## Objetivo

Implementar una API completa con frontend en React y backend en Spring Boot, con login/registro, JWT, almacenamiento seguro de contraseñas y aplicación de Factory Method, Singleton y Facade. Mantener carpetas `frontend/` y `backend/`.

## Decisiones Técnicas

* Backend: Spring Boot (Maven), `spring-boot-starter-web`, `spring-boot-starter-validation`, `spring-security-crypto` (bcrypt), `jjwt` (JWT).

* Frontend: React + Vite, `react-router-dom`. API via `fetch` con `Authorization: Bearer <JWT>`.

* Persistencia: En esta fase, almacenamiento en memoria con `Map`/`List`; extensible a base de datos.

* Seguridad: HS256 con secreto en `application.yml`; expiración configurable.

## Backend (Spring Boot)

* Estructura de paquetes: `com.example.auth` con subpaquetes `controller`, `facade`, `service`, `factory`, `domain`, `security`, `datastruct`, `config`.

* Modelos (domain):

  * `User` (id, username, email, passwordHash, roles: `List<String>`)

  * `AuthRequestLogin` (email, password) y `AuthRequestRegister` (username, email, password)

  * `AuthResponse` (token, username, expiresAt)

* Data structures (datastruct):

  * `UserStoreSingleton`: `Map<String,User>` indexado por email + `List<User>`; Singleton explícito.

  * `RequestQueue`: `Queue<String>` para trazabilidad de solicitudes.

  * `HistoryStack`: `Stack<String>` para operaciones recientes.

  * `RoleHierarchyTree`: árbol simple (nodo con `role` y `children`) para relaciones de roles.

* Seguridad (security):

  * `BCryptPasswordEncoder` desde `spring-security-crypto` para hash y verificación.

  * `JwtUtil` (generar/validar tokens HS256, `sub`=email, `roles`, `exp`).

* Servicios (service):

  * `AuthService` (interface): `register(AuthRequestRegister)`, `login(AuthRequestLogin)`.

  * `JwtAuthService` (impl): usa `UserStoreSingleton`, `BCryptPasswordEncoder`, `JwtUtil`.

* Factory Method (factory):

  * `AuthServiceFactory` (abstract): `createAuthService()`.

  * `JwtAuthServiceFactory` (concreto): produce `JwtAuthService` con dependencias.

* Facade (facade):

  * `AuthFacade`: expone `register` y `login`; orquesta encoder, store, JWT y estructuras de soporte (cola/pila/árbol).

* Controlador (controller):

  * `POST /api/auth/register` → body `AuthRequestRegister`; valida y retorna `AuthResponse` (sin token) o 201/400.

  * `POST /api/auth/login` → body `AuthRequestLogin`; retorna `AuthResponse` con `token` JWT.

* Configuración (config):

  * `CorsConfig`: permitir origen del frontend.

  * `SecurityConfig` (opcional): si se añaden rutas protegidas, filtro JWT.

  * `application.yml`: `jwt.secret`, `jwt.expMinutes`, `server.port`.

* Validación y errores:

  * Anotaciones `@Valid`; `@ControllerAdvice` para respuestas consistentes.

* Pruebas:

  * Unit: `JwtUtil`, `BCrypt` y `AuthService`.

  * Integración: `AuthController` con `MockMvc`.

## Frontend (React + Vite)

* Estructura `frontend/` con Vite: `src/App.tsx`, `pages/Login.tsx`, `pages/Register.tsx`, `pages/Welcome.tsx`, `api/client.ts`, `hooks/useAuth.ts`.

* Rutas: `/login`, `/register`, `/welcome` con `react-router-dom`.

* Formularios básicos:

  * Registro: username, email, password → `POST /api/auth/register`.

  * Login: email, password → `POST /api/auth/login`; guardar `token` en `localStorage`.

* Protección de rutas:

  * Componente `PrivateRoute` que verifica `token`.

* Configuración de entorno:

  * `VITE_API_BASE` para base URL del backend.

## Patrones de Software aplicados

* Factory Method: para instanciar `AuthService` concreto (`JwtAuthServiceFactory`).

* Singleton: `UserStoreSingleton` (almacenamiento en memoria) y beans singleton por defecto de Spring.

* Facade: `AuthFacade` como API interna simplificada usada por el controlador.

## Endpoints y contratos

* `POST /api/auth/register`

  * Request: `{ "username": "", "email": "", "password": "" }`

  * Response 201: `{ "username": "", "token": null, "expiresAt": null }`

* `POST /api/auth/login`

  * Request: `{ "email": "", "password": "" }`

  * Response 200: `{ "username": "", "token": "<JWT>", "expiresAt": "<ISO>" }`

## Ejecución

* Backend:

  * Configurar `application.yml` con `jwt.secret` (secreto fuerte) y `jwt.expMinutes`.

  * `mvn clean package` y `mvn spring-boot:run` en `backend/`.

* Frontend:

  * `npm create vite@latest frontend -- --template react-ts`.

  * `cd frontend && npm install && npm run dev`.

  * Definir `VITE_API_BASE=http://localhost:8080`.

## Flujo de Autenticación

* Registro: frontend envía datos → backend valida → hashea con bcrypt → guarda en `UserStoreSingleton` → retorna 201.

* Login: frontend envía credenciales → backend verifica hash → genera JWT con `JwtUtil` → retorna token y expiración → frontend guarda token → accede a páginas protegidas.

## Cambios sobre el repositorio actual

* Backend actual usa Supabase (`backend/src/main/java/com/example/auth/service/SupabaseAuthService.java`, `web/AuthController.java`). Sustituiremos por implementación local con JWT/bcrypt. Mantendremos CORS y `Application.java`, actualizaremos `pom.xml`.

* Frontend actual es HTML/JS (`frontend/index.html`, `frontend/app.js`, `frontend/dashboard.html`). Lo reemplazaremos por React con Vite y routing.

* Mantendremos carpetas `frontend/` y `backend/`, añadiendo dependencias y código nuevo.

## Entregables

* Código backend listo con JWT, bcrypt y patrones.

* Código frontend en React con formularios y página de bienvenida.

* Instrucciones de arranque y variables de entorno.

* Breve documentación del flujo y contratos de endpoints.

