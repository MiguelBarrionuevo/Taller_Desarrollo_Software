# Sistema de Gestión de Biblioteca - Arquitectura de Microservicios

Sistema completo de biblioteca desarrollado con arquitectura de microservicios usando Spring Boot, Spring Cloud y OAuth2/Keycloak.

## 🏗️ Arquitectura

```
Clientes HTTP
    ↓ (Bearer Token JWT)
    ↓
Eureka Server (8761) - Descubrimiento de Servicios
    ↓
ms-library-composite (7006) - Orquestador
    ↓ (Propaga JWT Token)
    ├─→ ms-book (7004) - Gestión de Libros
    ├─→ ms-loan (7005) - Gestión de Préstamos
    ├─→ ms-registration (7003) - Usuarios/Bibliotecarios
    └─→ ms-notification (7002) - Notificaciones
```

## 📦 Componentes

### Infraestructura

- **Eureka Server** (Puerto 8761): Registro y descubrimiento de servicios
- **MongoDB** (Puerto 27017): Base de datos NoSQL con bases separadas por servicio
- **RabbitMQ** (Puertos 5672/15672): Message broker para comunicación asíncrona
- **Keycloak** (Puerto 8081): Servidor de autenticación OAuth2/JWT
- **PostgreSQL** (Puerto 5432): Base de datos para Keycloak

### Microservicios

#### ms-library-composite (Orquestador)
- **Puerto**: 7006
- **Función**: Orquesta llamadas a los microservicios core y agrega datos
- **Tecnologías**: WebFlux reactivo, OAuth2 Resource Server con propagación de tokens
- **Endpoints principales**:
  - `GET /v1/library/book/{bookId}` - Info completa de libro con préstamos
  - `GET /v1/library/user/{userId}` - Info de préstamos de usuario
  - `GET /v1/library/books` - Todos los libros (delegado a ms-book)
  - `GET /v1/library/books/{bookId}` - Libro por ID (delegado a ms-book)
  - `POST /v1/library/loans` - Crear préstamo (delegado a ms-loan)
  - `GET /v1/library/loans/book/{bookId}` - Préstamos por libro
  - `GET /v1/library/loans/user/{userId}` - Préstamos por usuario

#### ms-book
- **Puerto**: 7004
- **Función**: CRUD completo de libros
- **Base de datos**: MongoDB (book-db)
- **Roles**: `ROLE_BOOK_READ`, `ROLE_BOOK_WRITE`
- **Endpoints**:
  - `POST /v1/books` - Crear libro
  - `GET /v1/books` - Obtener todos los libros
  - `GET /v1/books/{bookId}` - Obtener libro por ID
  - `PUT /v1/books/{bookId}` - Actualizar libro
  - `DELETE /v1/books/{bookId}` - Eliminar libro

#### ms-loan
- **Puerto**: 7005
- **Función**: CRUD de préstamos con filtros avanzados
- **Base de datos**: MongoDB (loan-db)
- **Roles**: `ROLE_LOAN_READ`, `ROLE_LOAN_WRITE`
- **Endpoints**:
  - `POST /v1/loans` - Crear préstamo
  - `GET /v1/loans` - Obtener todos los préstamos
  - `GET /v1/loans/{loanId}` - Obtener préstamo por ID
  - `GET /v1/loans/book/{bookId}` - Préstamos por libro
  - `GET /v1/loans/user/{userId}` - Préstamos por usuario
  - `PUT /v1/loans/{loanId}` - Actualizar préstamo
  - `PUT /v1/loans/{loanId}/return` - Marcar como devuelto
  - `DELETE /v1/loans/{loanId}` - Eliminar préstamo

#### ms-registration
- **Puerto**: 7003
- **Función**: Gestión de clientes y bibliotecarios
- **Base de datos**: MongoDB (registration-db)
- **Roles**: `ROLE_REGISTRATION_READ`, `ROLE_REGISTRATION_WRITE`
- **Endpoints** (con ID de negocio):
  - `POST /v1/registration` - Crear registro
  - `GET /v1/registration` - Obtener todos los registros
  - `GET /v1/registration/{registrationId}` - Por ID de negocio
  - `PUT /v1/registration/{registrationId}` - Actualizar por ID de negocio
  - `DELETE /v1/registration/{registrationId}` - Eliminar por ID de negocio
- **Endpoints** (con MongoDB ID):
  - `GET /v1/registration/db/{mongoId}` - Por MongoDB ID
  - `PUT /v1/registration/db/{mongoId}` - Actualizar por MongoDB ID
  - `DELETE /v1/registration/db/{mongoId}` - Eliminar por MongoDB ID

#### ms-notification
- **Puerto**: 7002
- **Función**: Sistema de notificaciones
- **Base de datos**: MongoDB (notification-db)
- **Roles**: `ROLE_NOTIFICATION_READ`, `ROLE_NOTIFICATION_WRITE`
- **Endpoints** (con ID de negocio):
  - `POST /v1/notification` - Crear notificación
  - `GET /v1/notification/{notificationId}` - Por ID de negocio
  - `PUT /v1/notification/{notificationId}` - Actualizar por ID de negocio
  - `DELETE /v1/notification/{notificationId}` - Eliminar por ID de negocio
- **Endpoints** (con MongoDB ID):
  - `GET /v1/notification/db/{mongoId}` - Por MongoDB ID
  - `PUT /v1/notification/db/{mongoId}` - Actualizar por MongoDB ID
  - `DELETE /v1/notification/db/{mongoId}` - Eliminar por MongoDB ID

## 🚀 Inicio Rápido

### Prerrequisitos

- **Docker** y **Docker Compose** instalados
- **Java 21** (para compilación)
- **Maven 3.8+** (para compilación)
- Agregar en `C:\Windows\System32\drivers\etc\hosts` (Windows) o `/etc/hosts` (Linux/Mac):
  ```
  127.0.0.1    keycloak.ucb.edu.bo
  ```

### 1. Compilar Todo

Usa el script automatizado desde la raíz del proyecto:

```powershell
.\build-all.ps1
```

Este script compila automáticamente:
- Módulos compartidos (util, dto-book, dto-loan, dto-notification, dto-registration)
- Eureka Server y Gateway
- Todos los microservicios (ms-book, ms-loan, ms-notification, ms-registration, ms-library-composite)
- Elimina archivos `.jar.original` para evitar conflictos en Docker

### 2. Levantar los Servicios

```powershell
docker-compose up -d
```

### 3. Verificar Estado

```powershell
# Ver estado de contenedores
docker-compose ps

# Ver logs de todos los servicios
docker-compose logs -f

# Ver logs de un servicio específico
docker logs taller_desarrollo_software-ms-book-1 -f
```

### 4. Acceder a los Servicios

- **Eureka Dashboard**: http://localhost:8761
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **Keycloak**: http://keycloak.ucb.edu.bo:8081
- **ms-book**: http://localhost:7004
- **ms-loan**: http://localhost:7005
- **ms-library-composite**: http://localhost:7006
- **ms-notification**: http://localhost:7002
- **ms-registration**: http://localhost:7003

### 5. Detener Todo

```powershell
docker-compose down
```

## 🔐 Autenticación con Keycloak

### Configuración de Keycloak

- **Realm**: `DemoUCB`
- **URL**: `http://keycloak.ucb.edu.bo:8081`
- **Usuario de prueba**: `testuser` / `test123`
- **Client ID**: `library-client`

### Roles Disponibles

El realm `DemoUCB` tiene los siguientes roles:

- `ROLE_ADMIN` - Acceso total
- `ROLE_BOOK_READ` - Leer libros
- `ROLE_BOOK_WRITE` - Crear/modificar libros
- `ROLE_LOAN_READ` - Leer préstamos
- `ROLE_LOAN_WRITE` - Crear/modificar préstamos
- `ROLE_NOTIFICATION_READ` - Leer notificaciones
- `ROLE_NOTIFICATION_WRITE` - Crear/modificar notificaciones
- `ROLE_REGISTRATION_READ` - Leer registros
- `ROLE_REGISTRATION_WRITE` - Crear/modificar registros

### Obtener Token JWT

```bash
curl -X POST 'http://keycloak.ucb.edu.bo:8081/realms/DemoUCB/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'client_id=library-client' \
  -d 'grant_type=password' \
  -d 'username=testuser' \
  -d 'password=test123'
```

### Usar Token en Postman

1. Ejecutar request "Get Token from Keycloak" en la carpeta "0. Authentication"
2. El token se guarda automáticamente en la variable `access_token`
3. Todos los demás requests heredan la autenticación automáticamente

## 🧪 Testing con Postman

El proyecto incluye una colección completa de Postman en `postman/`:

- **Colección**: `Library-Microservices.postman_collection.json`
- **Ambiente**: `Library-Local.postman_environment.json`

### Importar en Postman

1. Abrir Postman
2. Import → File → Seleccionar ambos archivos JSON
3. Seleccionar el ambiente "Library Local Environment"
4. Ejecutar "Get Token from Keycloak" primero
5. Probar los demás endpoints

### Estructura de la Colección

- **0. Authentication** - Obtener token JWT
- **1. Books Service** - CRUD de libros (5 endpoints)
- **2. Loans Service** - CRUD de préstamos (8 endpoints)
- **3. Library Composite** - Endpoints compuestos y delegados (7 endpoints)
- **4. Notification Service** - CRUD de notificaciones (7 endpoints)
- **5. Registration Service** - CRUD de registros (8 endpoints)
- **6. Health Checks** - Verificar salud de servicios

## 🗄️ Bases de Datos MongoDB

Cada microservicio tiene su propia base de datos:

- `book-db` - ms-book
- `loan-db` - ms-loan
- `registration-db` - ms-registration
- `notification-db` - ms-notification

### Conectarse a MongoDB

```bash
# Desde el contenedor
docker exec -it taller_desarrollo_software-mongodb-1 mongosh

# Ver bases de datos
show dbs

# Usar una base específica
use book-db

# Ver colecciones
show collections

# Consultar documentos
db.books.find().pretty()
```

## 📊 Monitoreo

### Eureka Dashboard

Accede a http://localhost:8761 para ver:
- Servicios registrados
- Estado de salud de cada instancia
- Metadata de servicios

### Health Checks

Todos los servicios exponen actuator endpoints:

```bash
curl http://localhost:7004/actuator/health  # ms-book
curl http://localhost:7005/actuator/health  # ms-loan
curl http://localhost:7006/actuator/health  # ms-library-composite
curl http://localhost:7002/actuator/health  # ms-notification
curl http://localhost:7003/actuator/health  # ms-registration
curl http://localhost:8761/actuator/health  # eureka-server
```

## 🔧 Reconstruir un Microservicio

Si modificas código de un microservicio:

```powershell
# 1. Recompilar el servicio
cd ms-book
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force

# 2. Detener el contenedor actual
cd ..
docker-compose stop ms-book
docker-compose rm -f ms-book

# 3. Reconstruir sin caché (IMPORTANTE)
docker-compose build --no-cache ms-book

# 4. Iniciar de nuevo
docker-compose up -d ms-book

# 5. Ver logs
docker logs taller_desarrollo_software-ms-book-1 -f
```

## 🛠️ Tecnologías Utilizadas

- **Spring Boot** 3.4.4
- **Spring Cloud** 2024.0.1
- **Spring WebFlux** (Programación reactiva)
- **Spring Cloud Netflix Eureka** (Service Discovery)
- **Spring Security OAuth2 Resource Server** (JWT)
- **MongoDB Reactive** (Base de datos NoSQL)
- **RabbitMQ** (Mensajería asíncrona)
- **MapStruct** 1.5.5.Final (Mapeo de entidades)
- **OpenAPI/Swagger** (Documentación API)
- **Keycloak** 25.0.1 (Autenticación OAuth2/OIDC)
- **Docker & Docker Compose** (Contenedores)

## 🐛 Troubleshooting

### Servicios no se registran en Eureka

**Problema**: Los microservicios no aparecen en http://localhost:8761

**Solución**:
1. Verificar que Eureka esté completamente iniciado (esperar 30-60 segundos)
2. Verificar logs del servicio: `docker logs <container-name> -f`
3. Verificar configuración de eureka en application.yml

### Error 401 Unauthorized

**Problema**: Requests retornan 401 Unauthorized

**Solución**:
1. Verificar que Keycloak esté corriendo
2. Obtener un token fresco ejecutando "Get Token from Keycloak" en Postman
3. Verificar que el usuario tenga los roles necesarios
4. Verificar archivo hosts: `127.0.0.1 keycloak.ucb.edu.bo`

### ms-library-composite retorna 401 en llamadas internas

**Problema**: El composite service no puede llamar a otros servicios

**Solución**:
- El `WebClient.Builder` debe incluir `ServerBearerExchangeFilterFunction` para propagar tokens
- Ya está configurado en `MsLibraryCompositeApplication.java`

### MapStruct no genera mappers

**Problema**: RegistrationMapperImpl no encontrado

**Solución**:
1. Verificar que `maven-compiler-plugin` incluya `mapstruct-processor` en `annotationProcessorPaths`
2. Recompilar con `mvn clean package`
3. Verificar que el mapper se generó en `target/generated-sources/annotations`

### Docker usa imagen antigua después de recompilar

**Problema**: Cambios en código no se reflejan en contenedor

**Solución**:
1. Eliminar archivo `.jar.original`: `Remove-Item -Path "target/*.jar.original"`
2. Reconstruir sin caché: `docker-compose build --no-cache <service-name>`
3. Forzar recreación: `docker-compose up -d --force-recreate <service-name>`

### MongoDB connection failed

**Problema**: Servicios no pueden conectarse a MongoDB

**Solución**:
1. Verificar que MongoDB esté corriendo: `docker-compose ps mongodb`
2. Verificar logs de MongoDB: `docker logs taller_desarrollo_software-mongodb-1`
3. Verificar URIs de conexión en application.yml

## 📝 Notas Importantes

1. **Keycloak Host**: Se requiere entrada en archivo hosts para que `keycloak.ucb.edu.bo` resuelva a `127.0.0.1`, esto es necesario para que el JWT issuer coincida.

2. **Orden de inicio**: Eureka debe estar completamente iniciado antes de los demás servicios (docker-compose maneja esto con `depends_on` y `healthcheck`).

3. **Perfiles Spring**: Los microservicios usan el perfil `docker` cuando se ejecutan en contenedores, configurado con `SPRING_PROFILES_ACTIVE=docker`.

4. **Propagación de tokens**: El ms-library-composite usa `ServerBearerExchangeFilterFunction` para propagar automáticamente el JWT a las llamadas internas.

5. **Compilación**: Siempre usar `build-all.ps1` que compila en el orden correcto y limpia archivos `.jar.original`.

## 📚 Estructura del Proyecto

```
Taller_Desarrollo_Software/
├── build-all.ps1                  # Script de compilación automatizada
├── docker-compose.yml              # Orquestación de contenedores
├── eureka-server/                  # Servidor de descubrimiento
├── gateway/                        # API Gateway (opcional)
├── ms-book/                        # Microservicio de libros
├── ms-loan/                        # Microservicio de préstamos
├── ms-library-composite/           # Microservicio orquestador
├── ms-notification/                # Microservicio de notificaciones
├── ms-registration/                # Microservicio de registros
├── dto-book/                       # DTOs compartidos - libros
├── dto-loan/                       # DTOs compartidos - préstamos
├── dto-notification/               # DTOs compartidos - notificaciones
├── dto-registration/               # DTOs compartidos - registros
├── util/                           # Utilidades compartidas
├── keycloack/                      # Configuración de Keycloak
├── postman/                        # Colección y ambiente de Postman
└── mongo-init/                     # Scripts de inicialización MongoDB
```

## 👥 Autor

Proyecto desarrollado para Taller de Desarrollo de Software - Universidad Católica Boliviana

## 📄 Licencia

Este proyecto es de uso académico.
