# Setup inicial (Sprint 0)

## Estructura creada
- `apps/frontend`
- `apps/backend`

## Frontend (React + Vite)
Desde `apps/frontend`:

```bash
npm install
npm run dev
```

## Backend (Spring Boot + Maven Wrapper)
El proyecto backend ya incluye `mvnw` y no requiere Maven global.

### Base de datos local
- Entorno `local` ahora usa PostgreSQL (persistente).
- Flyway aplica migraciones automaticamente al iniciar backend.

Parametros por defecto (`application-local.properties`):
- Host: `localhost`
- Puerto: `5432`
- Database: `reservas_system`
- User: `postgres`
- Password: `postgres`

Se dejo un JDK 21 portable en:

- `tools/jdk/jdk-21.0.10+7`

### Ejecutar backend en Git Bash
Desde `apps/backend`:

```bash
export JAVA_HOME="C:/Users/diego/PROYECTOS/Sistema de Reservas front/tools/jdk/jdk-21.0.10+7"
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw spring-boot:run
```

### Ejecutar tests backend en Git Bash

```bash
export JAVA_HOME="C:/Users/diego/PROYECTOS/Sistema de Reservas front/tools/jdk/jdk-21.0.10+7"
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw test
```

## IntelliJ IDEA
- Abre `apps/backend` como proyecto Maven.
- En SDK del proyecto, apunta a:
  - `C:\Users\diego\PROYECTOS\Sistema de Reservas front\tools\jdk\jdk-21.0.10+7`

Con eso compila y corre sin depender de Java global instalado en Windows.
