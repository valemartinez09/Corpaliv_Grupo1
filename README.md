# CORPALIV – App móvil de difusión de impacto social y vinculación empresarial

Proyecto final de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC), Evaluación Final Transversal (EFT).

Aplicación Android desarrollada con **Kotlin** y **Jetpack Compose** que centraliza la propuesta de valor de la **Corporación de Padres y Amigos por el Limitado Visual (CORPALIV) y su Red Sociolaboral Alba Lab**, conectando a usuarios, empresas y funcionarios mediante una arquitectura de microservicios.

> ⚠️ **Proyecto académico.** Todos los datos, credenciales y documentos son ficticios. No ingreses información personal real.

---

## 👥 Integrantes y Equipo

| Nombre | Rol en el equipo |
|--------|------------------|
| Valentina Martinez | Desarrollo Frontend, Recursos Nativos y API Externa |
| Alexandra Vicuña | Desarrollo Backend, Persistencia de Datos, Despliegue y Pruebas |

**Equipo:** Grupo 1 · **Sección:** DSY1105

---

## 🎯 Contexto y Problema

CORPALIV promueve la autonomía, la participación y la inclusión social y laboral de personas con discapacidad múltiple, a través de la Escuela Especial Jan Van Dijk y la Red Sociolaboral Alba Lab.

Hoy la información sobre cómo colaborar está dispersa en reuniones, redes sociales y contacto directo. Esto dificulta que el interés inicial de una persona o empresa se transforme en una colaboración concreta (donación, alianza, voluntariado, compra de productos o capacitación).

**Solución:** una app móvil que centraliza la propuesta de valor de la organización, explica de forma simple cómo colaborar y permite dejar un registro de interés que el equipo de vinculación puede revisar y gestionar.

---

## ✨ Funcionalidades Implementadas

### 👤 Roles de Usuario (4 roles con privilegios diferenciados)

1. **Administrador:** Gestión global de usuarios y estadísticas.
2. **Funcionario de Vinculación:** Revisa, edita el estado y elimina registros de interés.
3. **Colaborador Persona:** Se registra, gestiona su perfil y envía formularios de donación/voluntariado.
4. **Colaborador Empresa:** Se registra como empresa, adjunta carta de presentación y revisa el estado de sus alianzas.

### 📱 Flujo de Usuario (Frontend)

- **Autenticación completa:** Inicio de sesión, registro de usuarios, recuperación de contraseña y modificación de perfil.
- **Pantalla de inicio** con logo, identidad visual de CORPALIV y accesos a las secciones principales.
- **Quiénes somos:** descripción de la organización y de cómo ayudar.
- **Nuestros programas:** inclusión sociolaboral, producción y comercialización, y Escuela Jan Van Dijk.
- **Quiero colaborar:** el usuario elige colaborar como **persona** o como **empresa**.
- **Tu aporte (personas):** elección entre donación única, hacerse socio (donación mensual) u otra forma de ayudar.
- **Formulario de interés** (adaptado según sea persona o empresa):
    - Campos con ícono y mensaje de error por campo.
    - Validaciones: nombre obligatorio, persona de contacto obligatoria para empresas, correo con formato válido, tipo de colaboración y aceptación de contacto obligatorios.
    - Carta de presentación opcional para voluntariado (PDF, Word o texto, máximo 5 MB).
    - Indicador de carga durante el envío.
- **Resumen** con los datos ingresados y mensaje de agradecimiento ("nos pondremos en contacto a la brevedad").

### 🛠️ Panel de Funcionario (Backend integrado)

- Login seguro con persistencia de sesión mediante **DataStore**.
- Panel CRUD: Listado de registros, **edición de estado** (Pendiente, Contactado, Resuelto) y eliminación con confirmación.
- Cierre de sesión con limpieza de datos locales.

### 🌐 API Externa Pública

- **Mindicador.cl** (`https://mindicador.cl/api`): Consumida vía Retrofit para mostrar indicadores económicos (UF/Dólar) en la pantalla de "Quiero Colaborar", contextualizando el valor de las donaciones.

### 📱 Recursos Nativos (2 integrados)

1. **Selector de documentos** (`OpenDocument`): Selector nativo para adjuntar carta de presentación (PDF/Word).
2. **Selector de imagen** (`PickVisualMedia` / `Camera`): Selector nativo para foto de perfil en la edición de usuario.

### 🎨 Animaciones y UX

- Transiciones suaves entre pantallas.
- `AnimatedVisibility` en tarjetas y elementos dinámicos.
- `Crossfade` en el resumen del formulario.
- Animación de pulso en la pantalla de inicio.
- Indicadores de carga durante operaciones de red.

---

## 🌐 Endpoints Utilizados

### APIs Propias (Microservicios en Spring Boot)

| Método | Endpoint | Descripción | Microservicio |
|--------|----------|-------------|---------------|
| `POST` | `/api/funcionarios/login` | Autenticación y obtención de rol | `funcionarios-service` |
| `POST` | `/api/funcionarios/registro` | Registro de nuevos usuarios | `funcionarios-service` |
| `POST` | `/api/funcionarios/recuperar` | Recuperación de contraseña | `funcionarios-service` |
| `PUT` | `/api/funcionarios/perfil` | Modificación de perfil | `funcionarios-service` |
| `GET`  | `/api/registros` | Listar registros de interés | `registros-service` |
| `POST` | `/api/registros` | Crear nuevo registro | `registros-service` |
| `PUT`  | `/api/registros/{id}` | Actualizar estado de registro | `registros-service` |
| `DELETE`| `/api/registros/{id}` | Eliminar registro | `registros-service` |
| `GET`  | `/api/programas` | Listar programas de CORPALIV | `programas-service` |

### API Externa Pública

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET`  | `https://mindicador.cl/api` | Indicadores económicos (UF, Dólar, Euro) |

---

## 🏗️ Arquitectura y Tecnologías

### App Móvil (Android)

- **Lenguaje:** Kotlin 2.2.10
- **UI:** Jetpack Compose + Material 3
- **Arquitectura:** MVVM (Model-View-ViewModel) + Repositorios
- **Persistencia Local:**
    - **Room** (caché de registros para modo offline)
    - **DataStore** (sesión de usuario y preferencias)
- **Red:** Retrofit 2 + OkHttp + Coroutines
- **Pruebas:** Kotest 5.9.1 + MockK 1.13.13 + JUnit 5
- **Navegación:** Navigation Compose 2.7.7

### Backend (Microservicios)

- **Framework:** Spring Boot (Java/Kotlin)
- **Base de datos:** MySQL/PostgreSQL (según configuración local)
- **Estructura:** 3 microservicios independientes
    - `funcionarios-service` (puerto 8081)
    - `registros-service` (puerto 8082)
    - `programas-service` (puerto 8083)

---
## ▶️ Instrucciones para Ejecutar el Proyecto

### 1. Requisitos Previos

- Android Studio (última versión estable) con SDK 37.
- JDK 17+ y Maven instalados (para el backend).
- Base de datos MySQL/PostgreSQL activa.
- Emulador o dispositivo con Android 7.0 (API 24) o superior.

### 2. Levantar el Backend (Microservicios)

1. Clonar el repositorio y navegar a la carpeta `backend/`.
2. Levantar cada servicio en orden (cada uno en su puerto correspondiente):
   ```bash
   cd funcionarios-service && ./mvnw spring-boot:run
   cd ../programas-service && ./mvnw spring-boot:run
   cd ../registros-service && ./mvnw spring-boot:run