# README_TESTING
## SECCIÓN 1: DESCRIPCIÓN DEL PROYECTO
### Propósito del sistema
Esta API bancaria expone operaciones para autenticación, administración de usuarios, gestión de clientes naturales y empresariales, apertura de cuentas, catálogo de productos bancarios, aprobación de préstamos, gestión de transferencias y consulta de auditoría.
### Arquitectura hexagonal
El proyecto aplica una arquitectura hexagonal o de puertos y adaptadores:
- **Dominio**: `app.domain.models`, `app.domain.services`, `app.domain.enums` y `app.domain.ports` concentran las reglas de negocio.
- **Puertos de entrada**: `app.domain.ports.in` definen los casos de uso que consumen los controladores.
- **Puertos de salida**: `app.domain.ports.out` abstraen persistencia y servicios externos.
- **Adaptadores REST**: `app.application.adapters.api.controllers` reciben requests HTTP y devuelven `ApiResponse`.
- **Adaptadores de persistencia**: `app.application.adapters.persistence.sql` y `app.application.adapters.persistence.mongodb` conectan con MySQL y MongoDB.
- **Infraestructura**: `app.infrastructure.security` y configuración de arranque.
### Stack tecnológico con versiones exactas del `pom.xml`
| Tecnología | Versión exacta / Observación |
|---|---|
| Spring Boot | `3.5.14` |
| Java | `17` |
| Spring Web | gestionado por Spring Boot |
| Spring Data JPA | gestionado por Spring Boot |
| Spring Data MongoDB | gestionado por Spring Boot |
| Spring Validation | gestionado por Spring Boot |
| Spring Security | gestionado por Spring Boot |
| JJWT API | `0.11.5` |
| JJWT Impl | `0.11.5` |
| JJWT Jackson | `0.11.5` |
| MySQL Connector/J | gestionado por Spring Boot / BOM del proyecto |
| Lombok | gestionado por Spring Boot / declarado como opcional |
### Bases de datos y sus roles
- **MySQL**: almacena usuarios, clientes, cuentas, productos, préstamos y transferencias.
- **MongoDB**: almacena registros de auditoría en la colección `operation_logs`.
### Puerto de la aplicación
- **Puerto HTTP de la API**: `8085`
---
## SECCIÓN 2: REQUISITOS PREVIOS
| Herramienta | Versión mínima | Cómo verificar |
|---|---:|---|
| Java | 17 | `java -version` |
| Maven | 3.9.x | `mvn -version` o `.\\mvnw -version` |
| Docker | 24.x | `docker --version` |
| Docker Compose | v2.x | `docker compose version` |
| Postman | 10.x | `postman --version` o validar la GUI |
> Nota: el proyecto incluye Maven Wrapper (`mvnw`), por lo que no es obligatorio tener Maven global instalado si se usa el wrapper.
---
## SECCIÓN 3: CONFIGURACIÓN DEL ENTORNO
### `application.properties` real
```ini
server.port=8085
# --- Configuración MySQL ---
spring.datasource.url=jdbc:mysql://127.0.0.1:13306/banking_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=rootpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
# JPA - Dialecto explícito para evitar el error de metadatos
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
# --- Configuración MongoDB ---
spring.data.mongodb.uri=mongodb://admin:adminpassword@127.0.0.1:27018/banking_mongo?authSource=admin
# --- Reglas de Negocio ---
app.transfer.approval.threshold=5000000
app.transfer.expiration.minutes=60
# New properties required by transfer use case
app.transfer.company-approval.threshold=1000000
app.transfer.pending-expiration-minutes=60
# --- Configuración JWT ---
app.jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
app.jwt.expiration-ms=86400000
```
### Tabla de credenciales MySQL y MongoDB
| Servicio | Host | Puerto host | Usuario | Contraseña | Base de datos |
|---|---|---:|---|---|---|
| MySQL | `127.0.0.1` | `13306` | `root` | `rootpassword` | `banking_db` |
| MongoDB | `127.0.0.1` | `27018` | `admin` | `adminpassword` | `banking_mongo` |
### JWT Secret
- **Secret configurado**: `404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970`
- **Expiración**: `86400000` ms = 24 horas
### Tabla de puertos
| Servicio | Puerto interno | Puerto host |
|---|---:|---:|
| API Spring Boot | `8085` | `8085` |
| MySQL | `3306` | `13306` |
| MongoDB | `27017` | `27018` |
---
## SECCIÓN 4: LEVANTAR LA BASE DE DATOS
### `docker-compose.yml` real
```yaml
services:
  mysql:
    image: mysql:8.0
    container_name: bank_mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: banking_db
      MYSQL_USER: banking_user
      MYSQL_PASSWORD: banking_password
    ports:
      - "13306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    networks:
      - bank_network
  mongodb:
    image: mongo:7.0
    container_name: bank_mongodb
    restart: always
    environment:
      MONGO_INITDB_ROOT_USERNAME: admin
      MONGO_INITDB_ROOT_PASSWORD: adminpassword
      MONGO_INITDB_DATABASE: banking_mongo
    ports:
      - "27018:27017"
    volumes:
      - mongo_data:/data/db
    networks:
      - bank_network
networks:
  bank_network:
    driver: bridge
volumes:
  mysql_data:
  mongo_data:
```
### Pasos para levantar los contenedores
1. Abrir PowerShell.
2. Ir al directorio del módulo Java:
```powershell
Set-Location "C:\Users\Deyner Chaverra\Api-Grupo-Miguel\contrucciondesoftware2MiguelGarcia\MiguelGarcia"
```
3. Levantar los contenedores:
```powershell
docker compose up -d
```
4. Verificar el estado:
```powershell
docker compose ps
```
### Verificación de contenedores en ejecución
```powershell
docker ps --filter "name=bank_mysql" --filter "name=bank_mongodb"
```
### Verificación de logs
```powershell
docker logs bank_mysql --tail 50
docker logs bank_mongodb --tail 50
```
### Conexión a MySQL
```powershell
docker exec -it bank_mysql mysql -uroot -prootpassword banking_db
```
### Conexión a MongoDB
```powershell
docker exec -it bank_mongodb mongosh -u admin -p adminpassword --authenticationDatabase admin banking_mongo
```
---
## SECCIÓN 5: CARGA INICIAL DE DATOS
### Tabla de usuarios
| username | password | role | documentNumber | fullName | email | phoneNumber | address | birthDate |
|---|---|---|---|---|---|---|---|---|
| juan.perez | `Juan#2026` | NATURAL_PERSON_CLIENT | 1001234567 | Juan Pablo Pérez Gómez | juan.perez@correo.com | 3001234567 | Calle 45 # 12-34, Bogotá | 1990-04-18 |
| empresa.andina | `Empresa#2026` | COMPANY_CLIENT | 9002345678 | Andina Soluciones S.A.S. | contacto@andinasoluciones.com | 3102345678 | Carrera 15 # 93-45, Medellín | 1988-08-22 |
| cecilia.rios | `Cajero#2026` | BANK_TELLER_EMPLOYEE | 1023456789 | Cecilia Ríos Herrera | cecilia.rios@banco.com | 3123456789 | Calle 10 # 20-30, Cali | 1987-11-03 |
| laura.mora | `Supervisor#2026` | COMPANY_SUPERVISOR | 1034567890 | Laura Camila Mora Díaz | laura.mora@banco.com | 3134567890 | Avenida 68 # 24-10, Bogotá | 1985-02-27 |
| andres.fernandez | `Analista#2026` | INTERNAL_ANALYST | 1045678901 | Andrés Felipe Fernández Ruiz | andres.fernandez@banco.com | 3145678901 | Carrera 7 # 72-18, Bogotá | 1984-09-14 |
### Nota sobre MongoDB
La colección `operation_logs` se crea automáticamente en MongoDB cuando el sistema persiste el primer registro de auditoría.
---
## SECCIÓN 6: COMPILACIÓN DEL PROYECTO
### 1) Compilación rápida
```powershell
.\\mvnw clean compile
```
- **Qué hace**: descarga dependencias, limpia artefactos previos y compila el código fuente.
- **Si es exitoso debe verse**: `BUILD SUCCESS` y ausencia de errores de compilación.
- **Si falla**: revisar imports, DTOs, entidades, anotaciones Lombok y versión de Java.
### 2) Ejecución de pruebas unitarias
```powershell
.\\mvnw test
```
- **Qué hace**: compila y ejecuta las pruebas de `src/test/java`.
- **Si es exitoso debe verse**: `Tests run: ... , Failures: 0, Errors: 0, Skipped: 0` y `BUILD SUCCESS`.
- **Si falla**: revisar datos de prueba, configuración de perfil y mocks.
### 3) Empaquetado del artefacto
```powershell
.\\mvnw clean package -DskipTests
```
- **Qué hace**: construye el `.jar` final sin ejecutar pruebas.
- **Si es exitoso debe verse**: `BUILD SUCCESS` y el JAR en `target/`.
- **Si falla**: verificar que el proyecto compile antes de empaquetar.
---
## SECCIÓN 7: EJECUCIÓN DEL PROYECTO
### Comando de ejecución
```powershell
.\\mvnw spring-boot:run
```
### Logs esperados
```text
:: Spring Boot ::                (v3.5.14)
Starting MiguelGarciaApplication using Java 17
No active profile set, falling back to 1 default profile
Tomcat initialized with port 8085 (http)
Tomcat started on port 8085 (http) with context path '/'
Started MiguelGarciaApplication in X.XXX seconds
```
### Cómo saber que está listo
- Debe aparecer `Tomcat started on port 8085 (http)`.
- Debe aparecer `Started MiguelGarciaApplication`.
- La API responde en `http://localhost:8085`.
### Cómo detenerlo
- Presionar `Ctrl + C` en la terminal.
---
## SECCIÓN 8: VALIDACIÓN DE SPRING
- [ ] **Contexto inicia** — buscar `Starting MiguelGarciaApplication` y `Started MiguelGarciaApplication`.
- [ ] **Beans cargan** — buscar mensajes de creación de `SecurityFilterChain`, `JwtService`, `JwtAuthFilter`, servicios y repositorios.
- [ ] **Repositorios cargan** — buscar inicialización de JPA/Mongo y ausencia de errores de proxy.
- [ ] **Seguridad carga** — buscar inicialización de `SecurityFilterChain` y filtro JWT.
- [ ] **Conexión DB activa** — buscar conexión exitosa a MySQL y MongoDB sin `Communications link failure`.
### Qué buscar exactamente en logs
- `Tomcat initialized with port 8085 (http)`
- `Tomcat started on port 8085 (http)`
- `Hibernate ORM core version`
- `HikariPool-1 - Start completed`
- `Connected to MongoDB`
- `Started MiguelGarciaApplication`
---
## SECCIÓN 9: PRUEBAS DE AUTENTICACIÓN
> Base común: `POST {{baseUrl}}/api/auth/login`
### 1) Usuario natural
**Body JSON**
```json
{
  "username": "juan.perez",
  "password": "Juan#2026"
}
```
**Respuesta esperada**
```json
{
  "success": true,
  "message": "Inicio de sesión exitoso",
  "data": {
    "id": 1,
    "username": "juan.perez",
    "role": "NATURAL_PERSON_CLIENT",
    "status": "ACTIVE",
    "token": "<jwt>"
  }
}
```
**Cómo extraer y usar el token**: guardar `data.token` en `{{token}}` o en una variable por rol.
### 2) Usuario empresa
**Body JSON**
```json
{
  "username": "empresa.andina",
  "password": "Empresa#2026"
}
```
**Respuesta esperada**
```json
{
  "success": true,
  "message": "Inicio de sesión exitoso",
  "data": {
    "id": 2,
    "username": "empresa.andina",
    "role": "COMPANY_CLIENT",
    "status": "ACTIVE",
    "token": "<jwt>"
  }
}
```
### 3) Cajero
**Body JSON**
```json
{
  "username": "cecilia.rios",
  "password": "Cajero#2026"
}
```
**Respuesta esperada**
```json
{
  "success": true,
  "message": "Inicio de sesión exitoso",
  "data": {
    "id": 3,
    "username": "cecilia.rios",
    "role": "BANK_TELLER_EMPLOYEE",
    "status": "ACTIVE",
    "token": "<jwt>"
  }
}
```
### 4) Supervisor
**Body JSON**
```json
{
  "username": "laura.mora",
  "password": "Supervisor#2026"
}
```
**Respuesta esperada**
```json
{
  "success": true,
  "message": "Inicio de sesión exitoso",
  "data": {
    "id": 4,
    "username": "laura.mora",
    "role": "COMPANY_SUPERVISOR",
    "status": "ACTIVE",
    "token": "<jwt>"
  }
}
```
### 5) Analista interno
**Body JSON**
```json
{
  "username": "andres.fernandez",
  "password": "Analista#2026"
}
```
**Respuesta esperada**
```json
{
  "success": true,
  "message": "Inicio de sesión exitoso",
  "data": {
    "id": 5,
    "username": "andres.fernandez",
    "role": "INTERNAL_ANALYST",
    "status": "ACTIVE",
    "token": "<jwt>"
  }
}
```
### Pruebas de error
- **400**: usuario vacío
```json
{ "username": "", "password": "" }
```
- **401**: credenciales incorrectas
```json
{ "username": "juan.perez", "password": "wrong" }
```
**Estructura de error esperada para validación o credenciales**
```json
{
  "success": false,
  "message": "...",
  "data": null
}
```
---
## SECCIÓN 10: PRUEBAS DE CADA ENDPOINT
### AuthController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Login | `POST /api/auth/login` | Ninguno / público | `Content-Type: application/json` | `LoginRequest` con `username`, `password` | `ApiResponse<LoginResponse>` | `@NotBlank` en `username` y `password` |
### UserController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Crear usuario | `POST /api/v1/usuarios` | Autenticado | `Content-Type`, `Authorization: Bearer {{token}}` | `UserRequest` | `ApiResponse<User>` | `@Size`, `@NotBlank`, `@Email`, `@Pattern`, `@Past` |
| Login de usuario | `POST /api/v1/usuarios/login` | Autenticado | `Content-Type`, `Authorization: Bearer {{token}}` | `LoginRequest` | `ApiResponse<User>` | `@NotBlank` |
| Listar usuarios | `GET /api/v1/usuarios` | Autenticado | `Authorization: Bearer {{token}}` | N/A | `ApiResponse<List<User>>` | N/A |
| Buscar usuario por id | `GET /api/v1/usuarios/{id}` | Autenticado | `Authorization: Bearer {{token}}` | N/A | `ApiResponse<User>` | `@PathVariable Long id` |
| Actualizar estado | `PUT /api/v1/usuarios/{id}/estado?estado=ACTIVE` | Autenticado | `Authorization: Bearer {{token}}` | N/A | `ApiResponse<User>` | `estado` debe ser `ACTIVE`, `INACTIVE` o `BLOCKED` |
### ClientController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Crear cliente natural | `POST /api/clients/natural` | Autenticado | `Content-Type`, `Authorization` | `NaturalClientRequest` | `ApiResponse<Void>` | `documentNumber`, `fullname`, `email`, `phoneNumber`, `address`, `birthDate` |
| Actualizar cliente natural | `PUT /api/clients/natural/{documentNumber}` | Autenticado | `Content-Type`, `Authorization` | `UpdateNaturalClientRequest` | `ApiResponse<Void>` | `fullname`, `email`, `phoneNumber`, `address`, `documentNumber` |
| Crear cliente empresa | `POST /api/clients/company` | Autenticado | `Content-Type`, `Authorization` | `CompanyClientRequest` | `ApiResponse<Void>` | `documentNumber`, `fullname`, `email`, `phoneNumber`, `address` |
| Actualizar cliente empresa | `PUT /api/clients/company/{documentNumber}` | Autenticado | `Content-Type`, `Authorization` | `UpdateCompanyClientRequest` | `ApiResponse<Void>` | `fullname`, `email`, `phoneNumber`, `address` |
| Listar clientes naturales | `GET /api/clients/natural` | Autenticado | `Authorization` | N/A | `ApiResponse<List<NaturalClient>>` | N/A |
| Buscar cliente natural | `GET /api/clients/natural/{id}` | Autenticado | `Authorization` | N/A | `ApiResponse<NaturalClient>` | N/A |
| Listar clientes empresa | `GET /api/clients/company` | Autenticado | `Authorization` | N/A | `ApiResponse<List<CompanyClient>>` | N/A |
| Buscar cliente empresa | `GET /api/clients/company/{id}` | Autenticado | `Authorization` | N/A | `ApiResponse<CompanyClient>` | N/A |
### BankAccountController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Buscar cuenta por número | `GET /api/accounts/{accountNumber}` | Autenticado | `Authorization` | N/A | `ApiResponse<BankAccount>` | N/A |
| Buscar cuentas por propietario | `GET /api/accounts/owner/{identification}` | Autenticado | `Authorization` | N/A | `ApiResponse<List<BankAccount>>` | N/A |
### BankProductController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Abrir cuenta natural | `POST /api/products/accounts/natural` | `BANK_TELLER_EMPLOYEE` | `Content-Type`, `Authorization` | `BankAccountRequest` | `ApiResponse<Void>` | `ownerIdentification`, `accountType`, `currency`, `initialBalance` |
| Abrir cuenta empresa | `POST /api/products/accounts/company` | `BANK_TELLER_EMPLOYEE` | `Content-Type`, `Authorization` | `BankAccountRequest` | `ApiResponse<Void>` | `ownerIdentification`, `accountType`, `currency`, `initialBalance` |
| Solicitar préstamo natural | `POST /api/products/loans/natural` | Autenticado | `Content-Type`, `Authorization` | `LoanRequest` | `ApiResponse<Void>` | `loanType`, `clientIdentification`, `requestedAmount`, `termMonths` |
| Solicitar préstamo empresa | `POST /api/products/loans/company` | Autenticado | `Content-Type`, `Authorization` | `LoanRequest` | `ApiResponse<Void>` | `loanType`, `clientIdentification`, `requestedAmount`, `termMonths` |
| Crear producto bancario | `POST /api/products/catalog` | Autenticado | `Content-Type`, `Authorization` | `BankProduct` | `ApiResponse<Void>` | `productCode`, `productName`, `category`, `requiresApproval` |
### LoanController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Aprobar préstamo | `POST /api/loans/approve` | `INTERNAL_ANALYST` | `Content-Type`, `Authorization` | `ApproveLoanRequest` | `ApiResponse<Void>` | `loanId`, `approvedAmount`, `interestRate` |
| Rechazar préstamo | `POST /api/loans/reject` | `INTERNAL_ANALYST` | `Content-Type`, `Authorization` | `RejectLoanRequest` | `ApiResponse<Void>` | `loanId` |
| Desembolsar préstamo | `POST /api/loans/disburse` | `INTERNAL_ANALYST` | `Content-Type`, `Authorization` | `DisburseLoanRequest` | `ApiResponse<Void>` | `loanId` |
| Listar préstamos | `GET /api/loans` | Autenticado | `Authorization` | N/A | `ApiResponse<List<Loan>>` | N/A |
| Buscar préstamo por id | `GET /api/loans/{id}` | Autenticado | `Authorization` | N/A | `ApiResponse<Loan>` | N/A |
| Buscar préstamos por estado | `GET /api/loans/status/{status}` | Autenticado | `Authorization` | N/A | `ApiResponse<List<Loan>>` | `status` debe ser `PENDING`, `APPROVED`, `REJECTED`, `DISBURSED` o `PAID` |
### TransferController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Crear transferencia | `POST /api/transfers` | Autenticado | `Content-Type`, `Authorization` | `TransferRequest` | `ApiResponse<Void>` | `sourceAccountNumber`, `destinationAccountNumber`, `amount` |
| Aprobar transferencia | `POST /api/transfers/approve` | `COMPANY_SUPERVISOR` | `Content-Type`, `Authorization` | `ApproveTransferRequest` | `ApiResponse<Void>` | `transferId` |
| Rechazar transferencia | `POST /api/transfers/reject` | `COMPANY_SUPERVISOR` | `Content-Type`, `Authorization` | `RejectTransferRequest` | `ApiResponse<Void>` | `transferId` |
| Expirar transferencias | `POST /api/transfers/expire` | Autenticado | `Authorization` | N/A | `ApiResponse<Void>` | N/A |
| Listar transferencias | `GET /api/transfers` | Autenticado | `Authorization` | N/A | `ApiResponse<List<Transfer>>` | N/A |
| Buscar transferencia por id | `GET /api/transfers/{id}` | Autenticado | `Authorization` | N/A | `ApiResponse<Transfer>` | N/A |
| Listar transferencias pendientes | `GET /api/transfers/pending` | Autenticado | `Authorization` | N/A | `ApiResponse<List<Transfer>>` | N/A |
### AuditController
| Operación | Método y URL | Rol requerido | Headers | Body | Respuesta exitosa | Validaciones |
|---|---|---|---|---|---|---|
| Listar auditoría | `GET /api/audit` | `INTERNAL_ANALYST` | `Authorization` | N/A | `ApiResponse<List<OperationLog>>` | N/A |
| Buscar por usuario | `GET /api/audit/user/{userId}` | `INTERNAL_ANALYST` | `Authorization` | N/A | `ApiResponse<List<OperationLog>>` | `userId` numérico |
| Buscar por entidad | `GET /api/audit/entity/{entityId}` | `INTERNAL_ANALYST` | `Authorization` | N/A | `ApiResponse<List<OperationLog>>` | N/A |
| Buscar por acción | `GET /api/audit/action/{action}` | `INTERNAL_ANALYST` | `Authorization` | N/A | `ApiResponse<List<OperationLog>>` | N/A |
| Buscar por rango de fechas | `GET /api/audit/range?start=...&end=...` | `INTERNAL_ANALYST` | `Authorization` | N/A | `ApiResponse<List<OperationLog>>` | `start` y `end` deben ser `LocalDateTime` ISO-8601 |
---
## SECCIÓN 11: PRUEBAS DE NEGOCIO (E2E)
### 1. Creación de cliente natural completo
1. `POST /api/auth/login` con `cecilia.rios` para obtener token de cajero.
2. `POST /api/clients/natural` con datos completos del cliente.
3. `GET /api/clients/natural/{documentNumber}` para verificar persistencia.
4. Resultado esperado: cliente almacenado en MySQL y recuperable por documento.
### 2. Creación de cliente empresa completo
1. `POST /api/auth/login` con `cecilia.rios` o un usuario autenticado.
2. `POST /api/clients/company` con razón social, documento y representante.
3. `GET /api/clients/company/{documentNumber}`.
4. Resultado esperado: empresa creada con estado activo.
### 3. Apertura de cuenta bancaria
1. Login con `cecilia.rios`.
2. `POST /api/products/accounts/natural`.
3. `GET /api/accounts/{accountNumber}`.
4. Resultado esperado: cuenta abierta y asociada al titular.
### 4. Transferencia aprobada por supervisor
1. Login cliente origen.
2. `POST /api/transfers`.
3. Login supervisor `laura.mora`.
4. `POST /api/transfers/approve`.
5. `GET /api/transfers/{id}`.
6. Resultado esperado: estado `EXECUTED`.
### 5. Transferencia rechazada
1. Crear transferencia pendiente.
2. Login supervisor.
3. `POST /api/transfers/reject`.
4. `GET /api/transfers/{id}`.
5. Resultado esperado: estado `REJECTED`.
### 6. Transferencia expirada
1. Crear transferencia pendiente.
2. Esperar o simular vencimiento.
3. `POST /api/transfers/expire`.
4. `GET /api/transfers/pending`.
5. Resultado esperado: la transferencia ya no aparece como pendiente y pasa a `EXPIRED`.
### 7. Préstamo aprobado y desembolsado
1. Solicitar préstamo.
2. Login `andres.fernandez`.
3. `POST /api/loans/approve`.
4. `POST /api/loans/disburse`.
5. `GET /api/loans/{id}`.
6. Resultado esperado: estados `APPROVED` y luego `DISBURSED`.
### 8. Préstamo rechazado
1. Solicitar préstamo.
2. Login `andres.fernandez`.
3. `POST /api/loans/reject`.
4. Resultado esperado: estado `REJECTED`.
### 9. Consulta de auditoría completa
1. Realizar operaciones de negocio.
2. Login `andres.fernandez`.
3. `GET /api/audit`.
4. Resultado esperado: registros en MongoDB con detalles de operación.
### 10. Validación de cambios de estado
1. Crear usuario o cliente.
2. Actualizar estado.
3. Consultar de nuevo.
4. Resultado esperado: el estado persiste en MySQL.
### 11. Pruebas de control de acceso por rol
1. Intentar aprobar préstamo con token de cliente.
2. Intentar aprobar transferencia con token de analista.
3. Intentar acceder a auditoría con token sin rol interno.
4. Resultado esperado: `403 Forbidden`.
---
## SECCIÓN 12: PRUEBAS DE SEGURIDAD
### 1) Sin token en endpoint protegido
- **Descripción**: verificar que la API rechace peticiones sin autenticación.
- **Request**: `GET /api/loans` sin header `Authorization`.
- **Resultado esperado**: `401` o rechazo de seguridad.
- **Importancia**: evita acceso anónimo a información bancaria.
### 2) Token con rol incorrecto
- **Descripción**: usar token de cajero en `POST /api/loans/approve`.
- **Request exacto**: header `Authorization: Bearer {{cajeroToken}}`.
- **Resultado esperado**: `403 Forbidden`.
- **Importancia**: valida control de autorización por rol.
### 3) Token manipulado
- **Descripción**: alterar un JWT válido.
- **Request exacto**: cambiar un carácter del token y llamar `GET /api/audit`.
- **Resultado esperado**: acceso denegado o `401`.
- **Importancia**: verifica firma e integridad.
### 4) Token expirado
- **Descripción**: usar un JWT vencido.
- **Request**: cualquier endpoint protegido con token expirado.
- **Resultado esperado**: `401`.
- **Importancia**: evita reutilización de tokens antiguos.
### 5) Validación de entradas malformadas
- **Descripción**: enviar JSON incompleto.
- **Request**: `POST /api/clients/natural` con `birthDate` nulo.
- **Resultado esperado**: `400` con detalle de campos.
- **Importancia**: protege integridad de datos.
### 6) Inyección lógica / datos inválidos
- **Descripción**: enviar valores fuera de patrón.
- **Request**: `POST /api/products/accounts/natural` con `accountType: "ADMIN"`.
- **Resultado esperado**: `400`.
- **Importancia**: evita corrupción de dominio.
---
## SECCIÓN 13: PRUEBAS DE BASE DE DATOS
### Qué verificar en MySQL después de cada operación
- Inserción correcta en `users` tras crear usuario.
- Inserción correcta en `natural_clients` y `company_clients` tras crear clientes.
- Inserción correcta en `bank_accounts` tras abrir cuentas.
- Inserción correcta en `bank_products` tras crear productos.
- Inserción correcta en `loans` y `transfers` tras las operaciones de negocio.
### Qué verificar en MongoDB
- Colección `operation_logs` creada automáticamente.
- Inserción de documentos al crear usuario o cambiar estado.
- Persistencia de `operationType`, `operationDate`, `userId`, `userRole`, `affectedProductId` y `details`.
### Comandos SQL
```sql
SELECT * FROM users;
SELECT * FROM natural_clients;
SELECT * FROM company_clients;
SELECT * FROM bank_accounts;
SELECT * FROM bank_products;
SELECT * FROM loans;
SELECT * FROM transfers;
```
### Comandos MongoDB
```javascript
show collections
use banking_mongo
db.operation_logs.find().sort({ operationDate: -1 })
db.operation_logs.countDocuments()
```
### Prueba de persistencia al reiniciar
1. Crear registros de negocio.
2. Detener contenedores.
3. Volver a ejecutar `docker compose up -d`.
4. Consultar nuevamente.
5. Resultado esperado: los datos siguen disponibles gracias a los volúmenes `mysql_data` y `mongo_data`.
---
## SECCIÓN 14: PRUEBAS DE ERRORES
### 400 Bad Request
- **Cómo provocarlo**: enviar un `UserRequest` sin `email`.
- **Request**: `POST /api/v1/usuarios` con JSON incompleto.
- **Respuesta esperada**:
```json
{
  "success": false,
  "message": "Error de validación: algunos campos no cumplen los requisitos",
  "data": {
    "errores": [
      {
        "campo": "email",
        "mensaje": "El correo electrónico es obligatorio",
        "valorRechazado": null
      }
    ],
    "cantidad": 1
  }
}
```
### 401 Unauthorized
- **Cómo provocarlo**: llamar `GET /api/audit` sin token o con JWT inválido.
- **Request exacto**: sin header `Authorization`.
- **Respuesta esperada**: rechazo de seguridad con acceso denegado a la autenticación.
### 403 Forbidden
- **Cómo provocarlo**: usar token de analista en `POST /api/transfers/approve`.
- **Request exacto**: `Authorization: Bearer {{analistaToken}}`.
- **Respuesta esperada**:
```json
{
  "success": false,
  "message": "No tiene permisos para realizar esta operación",
  "data": null
}
```
### 404 Not Found
- **Cómo provocarlo**: buscar un recurso inexistente.
- **Request exacto**: `GET /api/clients/natural/9999999999`.
- **Respuesta esperada**:
```json
{
  "success": false,
  "message": "Cliente natural no encontrado",
  "data": null
}
```
### 409 Conflict
- **Cómo provocarlo**: crear un usuario con email ya registrado.
- **Request exacto**: `POST /api/v1/usuarios` repitiendo correo.
- **Respuesta esperada**:
```json
{
  "success": false,
  "message": "El correo electronico ya esta en uso",
  "data": null
}
```
### 500 Internal Server Error
- **Cómo provocarlo**: forzar una excepción no controlada.
- **Request exacto**: cualquier endpoint con error inesperado del servidor.
- **Respuesta esperada**:
```json
{
  "success": false,
  "message": "Ocurrió un error interno en el servidor",
  "data": null
}
```
---
## SECCIÓN 15: CHECKLIST FINAL DE CERTIFICACIÓN
| # | PRUEBA | RESULTADO ESPERADO | VALIDADO |
|---|---|---|---|
| 1 | La API inicia en el puerto 8085 | Arranque correcto | ⬜ |
| 2 | MySQL levanta correctamente | Contenedor sano | ⬜ |
| 3 | MongoDB levanta correctamente | Contenedor sano | ⬜ |
| 4 | Login JWT exitoso | Token válido | ⬜ |
| 5 | Login inválido | 401/400 | ⬜ |
| 6 | Creación de usuario natural | Registro persistido | ⬜ |
| 7 | Creación de usuario empresa | Registro persistido | ⬜ |
| 8 | Listado de usuarios | Datos devueltos | ⬜ |
| 9 | Cambio de estado de usuario | Estado actualizado | ⬜ |
| 10 | Creación de cliente natural | Registro persistido | ⬜ |
| 11 | Actualización de cliente natural | Cambios persistidos | ⬜ |
| 12 | Creación de cliente empresa | Registro persistido | ⬜ |
| 13 | Actualización de cliente empresa | Cambios persistidos | ⬜ |
| 14 | Consulta de clientes naturales | Respuesta correcta | ⬜ |
| 15 | Consulta de clientes empresa | Respuesta correcta | ⬜ |
| 16 | Apertura de cuenta natural | Cuenta creada | ⬜ |
| 17 | Apertura de cuenta empresa | Cuenta creada | ⬜ |
| 18 | Consulta de cuenta por número | Cuenta encontrada | ⬜ |
| 19 | Consulta de cuentas por propietario | Lista correcta | ⬜ |
| 20 | Solicitud de préstamo natural | Préstamo creado | ⬜ |
| 21 | Solicitud de préstamo empresa | Préstamo creado | ⬜ |
| 22 | Aprobación de préstamo | Estado `APPROVED` | ⬜ |
| 23 | Rechazo de préstamo | Estado `REJECTED` | ⬜ |
| 24 | Desembolso de préstamo | Estado `DISBURSED` | ⬜ |
| 25 | Consulta de préstamos por estado | Filtrado correcto | ⬜ |
| 26 | Creación de transferencia | Estado `PENDING` | ⬜ |
| 27 | Aprobación de transferencia | Estado `EXECUTED` | ⬜ |
| 28 | Rechazo de transferencia | Estado `REJECTED` | ⬜ |
| 29 | Expiración de transferencias | Estado `EXPIRED` | ⬜ |
| 30 | Consulta de transferencias pendientes | Solo pendientes | ⬜ |
| 31 | Consulta de auditoría general | Registros en MongoDB | ⬜ |
| 32 | Consulta de auditoría por usuario | Filtrado correcto | ⬜ |
| 33 | Consulta de auditoría por entidad | Filtrado correcto | ⬜ |
| 34 | Consulta de auditoría por acción | Filtrado correcto | ⬜ |
| 35 | Consulta de auditoría por rango | Filtrado por fechas | ⬜ |
| 36 | Control de acceso por rol | 403 cuando aplica | ⬜ |
| 37 | Validación de campos obligatorios | 400 con detalle | ⬜ |
| 38 | Persistencia tras reinicio | Datos conservados | ⬜ |
| 39 | Seguridad JWT | Token firmado y válido | ⬜ |
| 40 | Colección Postman sincronizada | Requests correctos | ⬜ |
---
## SECCIÓN 16: CRITERIO FINAL
### APTO PARA ENTREGA ✅ si:
1. La API arranca sin errores en `8085`.
2. MySQL y MongoDB se levantan correctamente con `docker compose up -d`.
3. El login JWT devuelve un token válido para cada rol requerido.
4. Los endpoints protegidos rechazan accesos sin token o con rol incorrecto.
5. Las operaciones bancarias persisten en MySQL y los logs en MongoDB.
6. La colección de Postman coincide con los endpoints reales del código.
### NO APTO PARA ENTREGA ❌ si:
1. La aplicación no inicia o falla el contexto de Spring.
2. MySQL o MongoDB no responden en los puertos configurados.
3. El login no genera token o genera tokens inválidos.
4. Existen endpoints críticos sin pruebas o sin control de acceso.
5. La persistencia o la auditoría no almacenan datos correctamente.
6. La colección de Postman está desactualizada respecto al código.
