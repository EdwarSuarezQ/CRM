# CRM - Gestión de Clientes y Ventas

## Descripción del Proyecto

Plataforma web CRM desarrollada como proyecto académico para la materia Electiva Profesional 1, orientada a la gestión comercial de clientes, prospectos, oportunidades de venta y seguimiento de vendedores. El sistema permite a las empresas administrar su ciclo comercial completo, desde la captación de prospectos hasta el cierre de ventas, con reportes y dashboards de seguimiento por vendedor.

## Integrantes del Grupo

Jhon Edwar Suarez Quiñonez <br>
Jheison Cabal <br>
Jose Rodriguez <br>

## Tecnologías Utilizadas

- **Spring Boot 4.1.0** - Framework backend
- **Thymeleaf** - Motor de plantillas web
- **Spring Data JPA** - Persistencia de datos
- **Spring Security** - Autenticación y autorización
- **Bootstrap** - Framework CSS para interfaz responsiva
- **MariaDB 11.8.6** - Base de datos relacional
- **Java 17** - Lenguaje de programación

## Requisitos Previos

- Java JDK 17 o superior
- Maven 3.8+ o superior
- MariaDB 11.x o superior
- Navegador web moderno (Chrome, Firefox, Edge)

## Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/EdwarSuarezQ/CRM.git

cd crm
```

### 2. Configurar la base de datos

Conectar a MariaDB y ejecutar:

```sql
CREATE DATABASE crm;
```

### 3. Configurar credenciales de base de datos

Editar el archivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/crm
spring.datasource.username=root
spring.datasource.password=[TU_CONTRASEÑA]
spring.datasource.driver-class-name=org.mariadb.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MariaDBDialect
```

### 4. Instalar dependencias

```bash
mvnw clean install
```

## Ejecución del Proyecto

### Opción 1: Ejecutar con Maven Wrapper

```bash
mvnw.cmd spring-boot:run
```

### Opción 2: Ejecutar el JAR compilado

```bash
mvnw.cmd clean package
java -jar target/crm-0.0.1-SNAPSHOT.jar
```

### Acceso a la aplicación

- URL: `http://localhost:8080`
- Usuario administrador (creado automáticamente al iniciar la aplicación)

## Módulos del Sistema

- **Clientes** - Registro y gestión de clientes
- **Prospectos** - Seguimiento de prospectos comerciales
- **Oportunidades** - Gestión de oportunidades de venta
- **Actividades Comerciales** - Registro de llamadas, visitas, reuniones y correos
- **Vendedores** - Administración del equipo comercial
- **Reportes** - Consultas y filtros por fecha, vendedor y estado
- **Usuarios y Roles** - Gestión de accesos por rol (Administrador, Vendedor, Gerente)

## Roles del Sistema

- **Administrador** - Acceso total a la plataforma
- **Vendedor** - Gestión de clientes, prospectos y actividades asignadas
- **Gerente Comercial** - Consulta de reportes y seguimiento de ventas

## Estructura del Proyecto

```
src/main/java/com/crm/
├── controller/          # Controladores MVC
├── entity/              # Entidades JPA
├── repository/          # Repositorios Spring Data JPA
├── service/             # Lógica de negocio
└── CrmApplication.java  # Clase principal

src/main/resources/
├── application.properties
├── static/              # CSS, JS, imágenes
└── templates/           # Vistas Thymeleaf
    ├── dashboard/
    ├── clientes/
    ├── prospectos/
    ├── oportunidades/
    ├── actividades/
    ├── vendedores/
    ├── reportes/
    ├── usuarios/
    └── roles/
```

## Funcionalidades Principales

- ✅ CRUD completo de clientes, prospectos y oportunidades
- ✅ Registro de actividades comerciales (llamadas, visitas, reuniones, correos)
- ✅ Asignación de clientes y oportunidades a vendedores
- ✅ Estados de oportunidad: nuevo, contactado, en negociación, ganado, perdido
- ✅ Búsqueda y filtros por nombre, estado, vendedor y fecha
- ✅ Dashboard con indicadores comerciales
- ✅ Reportes de ventas por fecha, vendedor y estado
- ✅ Autenticación y control de acceso por roles

## Solución de Problemas

### Puerto 8080 ocupado

Si el puerto 8080 está en uso, modificar el archivo `application.properties`:

```properties
server.port=8081
```

### Errores de conexión a MariaDB

```bash
# Verificar que el servicio de MariaDB esté activo
# En Windows:
net start | findstr MariaDB

# En Linux/Mac:
sudo systemctl status mariadb
```

## Licencia

Proyecto académico - Electiva Profesional 1
