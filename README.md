# Sistema de Gestión de Turnos Médicos

Sistema web para la gestión de turnos en una clínica con múltiples sucursales. Permite registrar pacientes, asignar turnos a médicos y llevar el seguimiento del estado de cada turno.

## Estructura del proyecto

```
/backend    API REST desarrollada con Java + Spring Boot
/frontend   Interfaz de usuario desarrollada con React
```

## Backend

### Requisitos

- Java 17 o superior
- Maven 3.6 o superior

### Setup

```bash
cd backend
mvn spring-boot:run
```

La API levanta en `http://localhost:8080`.

La base de datos SQLite se crea automáticamente en `backend/turnos.db` al iniciar la aplicación por primera vez. Los datos de ejemplo se cargan en el primer inicio.

### Documentación de la API

Con el backend corriendo, accedé a Swagger UI en:

```
http://localhost:8080/swagger-ui.html
```

## Frontend

### Requisitos

- Node.js 18 o superior
- npm 9 o superior

### Setup

```bash
cd frontend
npm install
npm run dev
```

La aplicación levanta en `http://localhost:5174`.

> Asegurate de que el backend esté corriendo antes de usar el frontend.

## Endpoints principales

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | /pacientes | Lista de pacientes |
| POST | /pacientes | Crear paciente |
| PUT | /pacientes/{id} | Actualizar paciente |
| DELETE | /pacientes/{id} | Eliminar paciente |
| GET | /turnos | Lista de turnos |
| POST | /turnos | Crear turno |
| GET | /turnos/cancelar/{id} | Cancelar turno |
| POST | /turnos/{id}/ausencia | Registrar ausencia |
| GET | /medicos | Lista de médicos |
| GET | /sucursales | Lista de sucursales |
