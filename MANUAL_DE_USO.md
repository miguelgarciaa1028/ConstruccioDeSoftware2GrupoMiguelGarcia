# MANUAL DE USO — Sistema Bancario API

**Proyecto:** ConstruccionDeSoftware2GrupoMiguelGarcia  
**Versión:** 1.0  
**Stack:** Spring Boot + MySQL + MongoDB + JWT

---

## 1. REQUISITOS PREVIOS

Antes de levantar el proyecto asegúrate de tener instalado:

| Herramienta | Versión mínima | Verificar con |
|-------------|----------------|---------------|
| Java JDK | 17 o superior | `java -version` |
| Maven | 3.8+ (o usar el wrapper incluido) | `mvn -version` |
| Docker Desktop | Cualquier versión reciente | `docker -v` |
| Git | Cualquier versión | `git --version` |
| Postman | Cualquier versión | — |

---

## 2. CLONAR EL REPOSITORIO

```bash
git clone https://github.com/miguelgarciaa1028/ConstruccionDeSoftware2GrupoMiguelGarcia.git
cd ConstruccionDeSoftware2GrupoMiguelGarcia
```

---

## 3. LEVANTAR LAS BASES DE DATOS CON DOCKER

El proyecto usa MySQL (base relacional) y MongoDB (bitácora). Levántalas con Docker Compose:

```bash
cd MiguelGarcia
docker-compose up -d
```

Esto levanta:
- **MySQL** en el puerto `3306` — base de datos `banking_db`
- **MongoDB** en el puerto `27017` — base de datos `banking_audit`

Verifica que los contenedores estén corriendo:
```bash
docker ps
```

Debes ver dos contenedores activos: `mysql_banking` y `mongo_banking`.

---

## 4. CONFIGURAR LA APLICACIÓN

El archivo de configuración está en:
```
MiguelGarcia/src/main/resources/application.properties
```

Valores por defecto (no necesitas cambiarlos si usas Docker Compose):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db
spring.datasource.username=root
spring.datasource.password=root
spring.data.mongodb.uri=mongodb://localhost:27017/banking_audit
server.port=8080
app.jwt.secret=clave-secreta-bancaria-2026
app.jwt.expiration=86400000
app.transfer.company-approval-threshold=50000000
app.transfer.pending-expiration-minutes=60
```

---

## 5. COMPILAR Y LEVANTAR LA APLICACIÓN

```bash
# Desde la carpeta MiguelGarcia/
mvn spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

Cuando veas este mensaje en la consola, la aplicación está lista:
```
Started MiguelGarciaApplication in X.XXX seconds
```

---

## 6. USUARIOS DE PRUEBA

| Username | Password | Rol | Qué puede hacer |
|----------|----------|-----|-----------------|
| `analista` | `Analista123!` | INTERNAL_ANALYST | Aprobar/rechazar/desembolsar préstamos, ver todo |
| `cajero` | `Cajero123!` | BANK_TELLER_EMPLOYEE | Abrir cuentas, ver saldos |
| `supervisor` | `Supervisor123!` | COMPANY_SUPERVISOR | Aprobar/rechazar transferencias empresariales |
| `backoffice` | `Backoffice123!` | BACK_OFFICE | Desembolsar préstamos, ver todo |
| `comercial` | `Comercial123!` | COMMERCIAL_EMPLOYEE | Crear clientes y solicitar préstamos |
| `empresa1` | `Empresa123!` | BUSINESS_EMPLOYEE | Crear transferencias desde cuentas de empresa |
| `cliente1` | `Cliente123!` | NATURAL_CLIENT | Ver sus cuentas, solicitar préstamos propios |

---

## 7. IMPORTAR POSTMAN

### 7.1 Importar el Environment
1. Abre Postman
2. Clic en **Environments** (panel izquierdo)
3. Clic en **Import**
4. Selecciona el archivo: `postman/BankingAPI_Environment.postman_environment.json`
5. Clic en **BankingAPI - Local** y selecciónalo como environment activo (esquina superior derecha)

### 7.2 Importar la Colección
1. Clic en **Collections** (panel izquierdo)
2. Clic en **Import**
3. Selecciona el archivo: `postman/BankingAPI.postman_collection.json`
4. La colección aparece con 9 carpetas

---

## 8. FLUJO PASO A PASO EN POSTMAN

### PASO 1 — Obtener tokens de acceso

Abre la carpeta **Auth** y ejecuta en orden:

1. **Login Analista** → guarda automáticamente `analystToken`
2. **Login Cajero** → guarda automáticamente `tellerToken`
3. **Login Supervisor** → guarda automáticamente `supervisorToken`
4. **Login Cliente1** → guarda automáticamente `naturalClientToken`

> Todos los demás requests usan estos tokens automáticamente.

---

### PASO 2 — Crear datos base

#### 2.1 Crear cliente natural
- Carpeta: **Clientes Naturales**
- Request: **Crear Cliente Natural**
- Usa el token: `analystToken`
- Body ya tiene datos de ejemplo, solo ejecuta

#### 2.2 Crear empresa
- Carpeta: **Clientes Empresa**
- Request: **Crear Cliente Empresa**
- Usa el token: `analystToken`

#### 2.3 Abrir cuenta bancaria
- Carpeta: **Cuentas Bancarias**
- Request: **Abrir Cuenta**
- Usa el token: `tellerToken`
- El campo `clientDocumentNumber` debe coincidir con el cliente creado

---

### PASO 3 — Flujo de Préstamo

| Paso | Request | Token | Resultado esperado |
|------|---------|-------|--------------------|
| 1 | Solicitar Préstamo | `naturalClientToken` | 201 — estado PENDING, guarda `loanId` |
| 2 | Aprobar Préstamo | `analystToken` | 200 — estado APPROVED |
| 3 | Desembolsar Préstamo | `analystToken` | 200 — estado DISBURSED, saldo cuenta aumenta |

> Para rechazar en lugar de aprobar: usa **Rechazar Préstamo** en el paso 2.

---

### PASO 4 — Flujo de Transferencia (monto bajo — ejecuta directo)

| Paso | Request | Token | Resultado esperado |
|------|---------|-------|--------------------|
| 1 | Crear Transferencia | `naturalClientToken` | 201 — estado EJECUTADA, saldos actualizados |

---

### PASO 5 — Flujo de Transferencia Empresarial (monto alto — requiere aprobación)

| Paso | Request | Token | Resultado esperado |
|------|---------|-------|--------------------|
| 1 | Crear Transferencia | `businessEmployeeToken` | 201 — estado EN_ESPERA_APROBACION, guarda `transferId` |
| 2 | Aprobar Transferencia | `supervisorToken` | 200 — estado EJECUTADA, saldos actualizados |

> Para rechazar: usa **Rechazar Transferencia** en el paso 2.

---

### PASO 6 — Ver Bitácora de Auditoría

- Carpeta: **Bitácora**
- Token requerido: `analystToken`
- Requests disponibles:
  - **Listar Todos los Logs** — ve todas las operaciones
  - **Logs por Usuario** — filtra por `userId`
  - **Logs por Entidad** — filtra por número de cuenta o préstamo
  - **Logs por Acción** — filtra por tipo: `PRESTAMO_APROBADO`, `TRANSFERENCIA_EJECUTADA`, etc.
  - **Logs por Rango de Fechas** — filtra entre dos fechas

---

## 9. REFERENCIA RÁPIDA DE ENDPOINTS

### Autenticación
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/auth/login` | Público | Login y obtener JWT |

### Usuarios
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/v1/usuarios` | INTERNAL_ANALYST, BACK_OFFICE | Crear usuario |
| GET | `/api/v1/usuarios` | INTERNAL_ANALYST, BACK_OFFICE | Listar usuarios |
| GET | `/api/v1/usuarios/{id}` | INTERNAL_ANALYST, BACK_OFFICE | Obtener usuario |
| PUT | `/api/v1/usuarios/{id}/estado` | INTERNAL_ANALYST, BACK_OFFICE | Cambiar estado |

### Clientes Naturales
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/v1/clientes/naturales` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Crear cliente natural |
| GET | `/api/v1/clientes/naturales` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Listar clientes naturales |
| GET | `/api/v1/clientes/naturales/{id}` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Obtener cliente natural |
| PUT | `/api/v1/clientes/naturales/{id}` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Actualizar cliente natural |

### Clientes Empresariales
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/v1/clientes/empresas` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Crear empresa |
| GET | `/api/v1/clientes/empresas` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Listar empresas |
| GET | `/api/v1/clientes/empresas/{id}` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Obtener empresa |
| PUT | `/api/v1/clientes/empresas/{id}` | COMMERCIAL_EMPLOYEE, INTERNAL_ANALYST | Actualizar empresa |

### Cuentas Bancarias
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/v1/cuentas` | BANK_TELLER_EMPLOYEE, COMMERCIAL_EMPLOYEE | Abrir cuenta |
| GET | `/api/v1/cuentas` | Autenticado | Listar cuentas |
| GET | `/api/v1/cuentas/{accountNumber}` | Autenticado | Obtener cuenta |
| PUT | `/api/v1/cuentas/{accountNumber}/estado` | BANK_TELLER_EMPLOYEE, INTERNAL_ANALYST | Cambiar estado |

### Préstamos
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/v1/prestamos` | NATURAL_CLIENT, COMPANY_CLIENT, COMMERCIAL_EMPLOYEE | Solicitar préstamo |
| GET | `/api/v1/prestamos` | Autenticado | Listar préstamos |
| GET | `/api/v1/prestamos/{id}` | Autenticado | Obtener préstamo |
| PUT | `/api/v1/prestamos/{id}/aprobar` | INTERNAL_ANALYST | Aprobar préstamo |
| PUT | `/api/v1/prestamos/{id}/rechazar` | INTERNAL_ANALYST | Rechazar préstamo |
| PUT | `/api/v1/prestamos/{id}/desembolsar` | INTERNAL_ANALYST, BACK_OFFICE | Desembolsar |

### Transferencias
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/v1/transferencias` | Autenticado | Crear transferencia |
| GET | `/api/v1/transferencias` | Autenticado | Listar transferencias |
| GET | `/api/v1/transferencias/{id}` | Autenticado | Obtener transferencia |
| GET | `/api/v1/transferencias/pending` | COMPANY_SUPERVISOR, INTERNAL_ANALYST | Pendientes por aprobar |
| PUT | `/api/v1/transferencias/{id}/aprobar` | COMPANY_SUPERVISOR | Aprobar |
| PUT | `/api/v1/transferencias/{id}/rechazar` | COMPANY_SUPERVISOR | Rechazar |

### Productos
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| GET | `/api/products/catalog` | Autenticado | Listar productos |
| POST | `/api/products/catalog` | INTERNAL_ANALYST | Crear producto |

### Auditoría
| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| GET | `/api/audit` | INTERNAL_ANALYST, BACK_OFFICE | Listar bitácora |
| GET | `/api/audit/user/{userId}` | INTERNAL_ANALYST, BACK_OFFICE | Logs por usuario |
| GET | `/api/audit/entity/{entityId}` | INTERNAL_ANALYST, BACK_OFFICE | Logs por entidad |
| GET | `/api/audit/action/{action}` | INTERNAL_ANALYST, BACK_OFFICE | Logs por acción |
| GET | `/api/audit/range` | INTERNAL_ANALYST, BACK_OFFICE | Logs por fechas |

---

## 10. SOLUCIÓN DE PROBLEMAS COMUNES

| Error | Causa probable | Solución |
|-------|---------------|----------|
| `Connection refused` al iniciar | MySQL o MongoDB no están corriendo | Ejecuta `docker-compose up -d` |
| `401 Unauthorized` | Token vencido o no enviado | Vuelve a hacer login y usa el nuevo token |
| `403 Forbidden` | Rol incorrecto para ese endpoint | Usa el token del rol correcto según la tabla |
| `409 Conflict` | Dato duplicado (documento, email, etc.) | Usa un valor diferente en el body |
| `400 Bad Request` | Datos inválidos en el body | Revisa el body vs ejemplos |
| Puerto 8080 ocupado | Otra aplicación usa el puerto | Cambia `server.port` en `application.properties` |

---

## 11. ESTRUCTURA DEL PROYECTO

```
ConstruccionDeSoftware2GrupoMiguelGarcia/
├── MiguelGarcia/                    ← Código fuente principal
│   ├── src/main/java/app/
│   │   ├── application/
│   │   │   ├── adapters/api/        ← Controllers, Requests, Responses
│   │   │   ├── adapters/persistence/← Adaptadores MySQL y MongoDB
│   │   │   └── useCases/           ← Casos de uso: LoanApplicationUseCase, etc.
│   │   ├── domain/
│   │   │   ├── models/             ← Entidades: User, BankAccount, Loan, Transfer
│   │   │   ├── ports/              ← Interfaces de entrada/salida
│   │   │   ├── services/           ← Servicios de dominio
│   │   │   ├── enums/              ← Role, LoanStatus, TransferStatus, etc.
│   │   │   └── exceptions/         ← BusinessException, ResourceNotFoundException
│   │   └── infrastructure/
│   │       ├── config/             ← Configuración JWT, JpaConfig
│   │       └── security/           ← SecurityConfig, SecurityUtil, JwtUtil
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── docker-compose.yml           ← MySQL + MongoDB setup
│   └── pom.xml
├── postman/
│   ├── BankingAPI.postman_collection.json
│   └── BankingAPI_Environment.postman_environment.json
└── test-data/                       ← Datos de prueba consolidados
    ├── usuarios.json
    ├── clientes_naturales.json
    ├── clientes_empresa.json
    ├── cuentas_bancarias.json
    ├── prestamos.json
    └── transferencias.json
```

---

## 12. ARQUITECTURA HEXAGONAL (Puertos y Adaptadores)

El proyecto sigue **Hexagonal Architecture**:

```
┌─────────────────────────────────────────────────┐
│         Capa de Aplicación (Controllers)         │
└────────┬────────────────────────────────┬────────┘
         │                                │
    ┌────▼──────┐              ┌──────────▼─────┐
    │Adapters/API│              │ Adapters/      │
    │(REST)      │              │ Persistence    │
    └────┬──────┘              └──────────┬─────┘
         │                                │
┌────────▼──────────────────────────────▼────────┐
│      Puertos (Interfaces del Dominio)          │
│ - UserPort - BankAccountPort - LoanPort        │
│ - TransferPort - OperationLogPort              │
└────────┬──────────────────────────────┬────────┘
         │                                │
    ┌────▼──────┐              ┌──────────▼─────┐
    │Use Cases  │              │ Servicios      │
    │(Business) │              │ de Dominio     │
    └───────────┘              └────────────────┘
         │
┌────────▼────────────────────────────────────────┐
│       Modelos de Dominio (Entities)             │
│   User, BankAccount, Loan, Transfer, etc.      │
└─────────────────────────────────────────────────┘
```

---

## 13. ESTADÍSTICAS DEL PROYECTO

- **Controllers:** 8 (Auth, Users, Clients, Accounts, Loans, Transfers, Products, Audit)
- **Use Cases:** 5 (LoanApplication, LoanApproval, Transfer, ClientManagement, UserManagement)
- **Domain Services:** 12 (BankAccount, Loan, Transfer, Client, User, etc.)
- **Ports:** 15 (in/out)
- **Repositories:** 8 (MySQL + MongoDB)
- **Endpoints:** 35 REST endpoints unificados
- **Roles:** 8 (NATURAL_CLIENT, COMPANY_CLIENT, BANK_TELLER_EMPLOYEE, etc.)

---

## 14. TESTING

### Ejecutar pruebas unitarias
```bash
mvn test
```

### Ver resultados
```bash
cat target/surefire-reports/TEST-app.MiguelGarciaApplicationTests.xml
```

---

## 15. DEPLOYMENT

### Build para producción
```bash
mvn clean package -DskipTests
```

### Crear imagen Docker
```bash
docker build -t banking-api:latest .
docker run -p 8080:8080 banking-api:latest
```

---

## 16. CONTACTO Y SOPORTE

- **Repositorio:** https://github.com/miguelgarciaa1028/ConstruccionDeSoftware2GrupoMiguelGarcia
- **Autor:** Grupo Miguel García
- **Email:** grupo.miguel.garcia@email.com

---

**Última actualización:** Mayo 2026  
**Estado:** 100% Deduplicado y Unificado

