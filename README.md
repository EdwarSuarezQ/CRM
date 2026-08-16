# CRM - Gestión de Clientes y Ventas

Plataforma web CRM desarrollada como proyecto académico para la materia **Electiva Profesional 1**, orientada a la gestión comercial de clientes, prospectos, oportunidades de venta y seguimiento de vendedores. El sistema permite administrar el ciclo comercial completo, desde la captación de prospectos hasta el cierre de ventas, con reportes y dashboards de seguimiento por vendedor.

## Integrantes del Grupo

- Jhon Edwar Suarez Quiñonez
- Jheison Cabal
- Jose Rodriguez

## Tecnologías Utilizadas

- **Spring Boot 4.1.0** - Framework backend
- **Thymeleaf** - Motor de plantillas web
- **Spring Data JPA / Hibernate** - Persistencia de datos
- **Spring Security** - Autenticación y autorización
- **Spring Validation** - Validación de formularios
- **JasperReports 6.20.0** - Generación de reportes PDF y Excel
- **Tailwind CSS v4** - Estilos de interfaz (compilado con CLI)
- **MariaDB 11.x** - Base de datos relacional
- **Java 17** - Lenguaje de programación
- **Maven** - Gestión de dependencias y build

> **Nota (Jaspersoft Studio):** Para editar los reportes (`.jrxml`) se recomienda **Jaspersoft Studio 6.21.x** o cualquier versión **6.x** (compatible con JasperReports 6.20.0 del proyecto). Al abrir/guardar un `.jrxml`, evita que el editor cambie la versión del esquema o reescriba el archivo, ya que puede romper la compilación con la librería 6.20.0. Se recomienda usar la fuente **DejaVu Sans** (incluida en Jasper) para evitar errores de fuente al exportar a PDF.

## Requisitos Previos

| Herramienta       | Versión mínima                                     |
| ----------------- | -------------------------------------------------- |
| Java JDK          | 17+                                                |
| Maven             | 3.8+ (se incluye el wrapper `mvnw`)                |
| Node.js + npm     | 18+ (para compilar el CSS de Tailwind)             |
| MariaDB           | 11.x                                               |
| Jaspersoft Studio | 6.x (opcional, solo para editar reportes `.jrxml`) |
| Navegador web     | Chrome, Firefox o Edge (moderno)                   |

## Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/EdwarSuarezQ/CRM.git
cd crm
```

### 2. Configurar la base de datos

Crear la base de datos en MariaDB:

```sql
CREATE DATABASE crm;
```

### 3. Configurar credenciales de base de datos

Editar `src/main/resources/application.properties` con tus credenciales:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/crm
spring.datasource.username=root
spring.datasource.password=micontraseña123
```

> La aplicación usa `spring.jpa.hibernate.ddl-auto=update`, así que las tablas se crean automáticamente al iniciar.

### 4. Compilar el CSS (Tailwind)

El CSS se genera con Tailwind v4 a partir de `src/main/resources/static/css/input.css`. **Este paso es obligatorio**, de lo contrario la interfaz no tendrá estilos:

```bash
npm install
npm run build:css
```

> Para desarrollo puedes usar `npm run watch:css` (recompila automáticamente al guardar).

### 5. Instalar dependencias de Java

```bash
mvnw clean install
```

## Ejecución del Proyecto

### Opción A: Con Maven Wrapper (recomendado)

```bash
mvnw spring-boot:run
```

### Opción B: Ejecutar el JAR compilado

```bash
mvnw clean package
java -jar target/crm-0.0.1-SNAPSHOT.jar
```

### Acceso a la aplicación

- URL: **http://localhost:8080**
- Al iniciar, se crean automáticamente los siguarios de prueba (ver `DataInitializer.java`):

| Usuario  | Contraseña | Rol      |
| -------- | ---------- | -------- |
| admin    | admin      | ADMIN    |
| gerente  | gerente    | GERENTE  |
| vendedor | vendedor   | VENDEDOR |

## Módulos del Sistema

Cada módulo tiene su propio controlador, servicio, repositorio y vistas Thymeleaf:

| Módulo                      | Ruta                               | Función                                                                                                                                                                                                                   |
| --------------------------- | ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Dashboard**               | `/dashboard`                       | Indicadores comerciales (KPIs) según el rol: prospectos, clientes, valor de pipeline, ventas y tareas.                                                                                                                    |
| **Prospectos**              | `/prospectos`                      | Registro y seguimiento de prospectos (leads) con su estado, asignación a vendedor y filtros. Incluye el botón _Convertir_.                                                                                                |
| **Clientes**                | `/clientes`                        | Registro y gestión de clientes (compradores ya concretados), con estado y asignación a vendedor. Pueden crearse directo o por conversión de un prospecto.                                                                 |
| **Oportunidades**           | `/oportunidades`                   | Gestión de oportunidades de venta asociadas a un cliente y un vendedor, con monto y estados (nuevo, contactado, en negociación, ganado, perdido).                                                                         |
| **Actividades Comerciales** | `/actividades`                     | Registro de llamadas, visitas, reuniones y correos ligados a una oportunidad, cliente y vendedor, con fecha y resultado.                                                                                                  |
| **Tareas**                  | `/tareas`                          | Seguimiento de tareas con prioridad y estado; permite completar y reabrir.                                                                                                                                                |
| **Ventas**                  | `/ventas`                          | Registro y consulta de ventas (generadas al cerrar una oportunidad como ganada, o manualmente), con método de pago, estado y número de factura.                                                                           |
| **Vendedores**              | `/vendedores`                      | Registro y gestión de vendedores (recurso humano comercial).                                                                                                                                                              |
| **Reportes**                | `/reportes` (solo ADMIN/GERENTE)   | Centro de informes en pantalla (ventas, oportunidades, clientes y por vendedor) y exportaciones **Jasper (PDF/Excel)** de ventas, oportunidades, clientes y desempeño por vendedor. Filtros por fecha, vendedor y estado. |
| **Usuarios y Roles**        | `/usuarios`, `/roles` (solo ADMIN) | Gestión de accesos: usuarios (contraseña cifrada BCrypt) y catálogo de roles.                                                                                                                                             |
| **API REST**                | `/api/**` (sin CSRF)               | Endpoints REST para integraciones externas.                                                                                                                                                                               |

### Flujo comercial (ciclo de venta)

```
Prospecto ──(Convertir)──▶ Cliente ◀──(1:N)── Oportunidad ──(cerrar Ganado)──▶ Venta
    │                          │
    └──────── Vendedor ────────┘
```

1. Se registra un **Prospecto** (lead) y se le asigna un vendedor.
2. Con el botón _Convertir_ se copian sus datos a un nuevo **Cliente** (`prospectoOrigenId` guarda el rastro) y el prospecto queda estado _"Convertido"_.
3. Sobre el **Cliente** se crea una **Oportunidad** de venta (con monto y estado).
4. Al cerrar la oportunidad como **Ganado**, el sistema crea automáticamente la **Venta** (trazabilidad venta → oportunidad).
5. Durante el ciclo se registran **Actividades** y **Tareas** para dar seguimiento.
6. Gerencia y Admin consultan **Reportes** filtrables y exportables.

## Roles del Sistema

- **ADMIN** - Acceso total (gestión de usuarios, roles, vendedores y todos los módulos)
- **GERENTE** - Consulta de reportes y seguimiento de ventas
- **VENDEDOR** - Gestión de clientes, prospectos, actividades, tareas y ventas asignadas

## Estructura del Proyecto

```
src/main/java/com/crm/
├── config/         # SecurityConfig, DataInitializer
├── controller/     # Controladores MVC
├── api/            # Controladores REST (/api/**)
├── entity/         # Entidades JPA
├── repository/     # Repositorios Spring Data JPA
├── service/        # Lógica de negocio
└── CrmApplication.java

src/main/resources/
├── application.properties
├── informes/            # Reportes Jasper (.jrxml) - ventas.jrxml
├── static/
│   └── css/
│       ├── input.css    # Fuente de Tailwind
│       └── output.css   # CSS compilado (generado)
└── templates/           # Vistas Thymeleaf
    ├── fragments/nav.html
    ├── dashboard/
    ├── clientes/  prospectos/  oportunidades/
    ├── actividades/  tareas/  ventas/
    ├── vendedores/  usuarios/  roles/
    └── reportes/     # index, oportunidades, clientes, vendedor
```

## Funcionalidades Principales

- CRUD completo de clientes, prospectos, oportunidades, actividades, tareas y ventas
- Búsqueda y filtros por nombre, estado, vendedor y fecha (consultas compuestas con JPA)
- Conversión de prospectos a clientes
- Cierre rápido de oportunidades (ganado / perdido)
- Validación de formularios con mensajes de error
- Dashboard con indicadores y vista diferenciada por rol
- Reportes en pantalla de oportunidades, clientes y desempeño por vendedor (filtros por fecha, vendedor y estado)
- Exportación de reportes con **JasperReports** a PDF y Excel (módulo de Ventas)
- API REST en `/api/**` (sin CSRF) para integraciones
- Autenticación y control de acceso por roles (Spring Security)

## Solución de Problemas

### La interfaz se ve sin estilos

Ejecuta `npm run build:css` y reinicia la aplicación. El archivo `output.css` debe existir en `src/main/resources/static/css/`.

### Puerto 8080 ocupado

Modificar `src/main/resources/application.properties`:

```properties
server.port=8081
```

### Error de conexión a MariaDB

```bash
# Windows
net start | findstr MariaDB

# Linux / Mac
sudo systemctl status mariadb
```

Verifica que la base de datos `crm` exista y que el usuario/contraseña en `application.properties` sean correctos.

### Error de compilación de Tailwind (`npx` se queda esperando)

El script usa `npx --yes` para evitar prompts. Si tu versión de Node es antigua, ejecuta primero `npm install`.

### Error 500 al exportar un reporte Jasper (PDF/Excel)

- Verifica que el archivo `src/main/resources/informes/ventas.jrxml` no haya sido reescrito por una versión distinta de Jaspersoft Studio (debe ser compatible con JasperReports 6.20.0).
- Usa la fuente **DejaVu Sans** en los elementos de texto del reporte para evitar errores de fuente (`Font 'X' is not available`) al exportar a PDF.
- Confirma que la ruta del informe en `ReportePdfController` coincide con `classpath:/informes/ventas.jrxml`.
- Si Jaspersoft Studio muestra advertencias persistentes (`OperationCanceledException`, triángulos amarillos), limpia la carpeta `.metadata` del workspace del Studio y usa JDK 17.

## Licencia

Proyecto académico - Electiva Profesional 1
