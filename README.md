# Programación Distribuida

Repositorio de prácticas y proyectos desarrollados durante la asignatura de **Programación Distribuida** en la **Universidad Central del Ecuador**.

## Objetivo

Este repositorio contiene ejercicios, laboratorios y aplicaciones desarrolladas durante el curso para comprender conceptos fundamentales de:

- Aplicaciones Web Java
- Servicios REST
- JSON
- Docker
- PostgreSQL
- Helidon
- Quarkus
- Spring Boot
- JPA / Hibernate
- MicroProfile
- Flyway
- Consul
- Service Discovery
- Load Balancing
- Arquitecturas Distribuidas

---

# Estructura del Proyecto

```text
prog-distribuida
│
├── web01
├── web02
├── web03
├── app-authors
├── app-books
├── app-customers
│
├── gradle
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

---

# Proyecto: web01

Aplicación web básica desplegada en Apache Tomcat.

## Tecnologías

- Java
- Servlets
- JSP
- Apache Tomcat
- Gradle

## Conceptos aprendidos

- Aplicaciones Web Java
- Estructura de un proyecto web
- Despliegue WAR
- Configuración de Tomcat

---

# Proyecto: web02

Primer servicio REST desarrollado con RESTEasy y Undertow.

## Tecnologías

- RESTEasy
- Undertow
- Java
- Gradle

## Conceptos aprendidos

- Servicios REST
- Endpoints HTTP
- Parámetros de ruta
- Serialización JSON

## Endpoint

```http
GET /api/hola/{nombre}
```

## Ejemplo

```http
GET /api/hola/Jhonny
```

### Respuesta

```json
{
  "mensaje": "Hola Jhonny"
}
```

---

# Proyecto: web03

Microservicio desarrollado con Helidon conectado a PostgreSQL utilizando Docker.

## Tecnologías

- Helidon SE
- Docker
- PostgreSQL
- JDBC
- JSON-B

## Conceptos aprendidos

- Configuración externa con YAML
- Docker Compose
- Conexión a bases de datos
- Consultas SQL
- Generación automática de JSON

## Endpoint

```http
GET /books
```

## Ejemplo de respuesta

```json
[
  {
    "isbn": "978-01",
    "title": "Java"
  },
  {
    "isbn": "978-02",
    "title": "Cloud Native"
  }
]
```

---

# Proyecto: app-authors

Microservicio desarrollado con Quarkus para la gestión de autores.

## Tecnologías

- Quarkus
- JPA
- Hibernate ORM
- Panache Repository
- CDI
- PostgreSQL
- Flyway
- MicroProfile Config
- Consul

## Conceptos aprendidos

- Entidades JPA
- Repositorios con Panache
- Inyección de Dependencias
- Persistencia con Hibernate
- Migraciones con Flyway
- APIs REST
- Service Discovery
- Self Registration

## Entidades

```text
Author
├── id
├── name
└── version

BookAuthor
├── bookIsbn
└── authorId
```

## Endpoints

Obtener todos los autores

```http
GET /authors
```

Obtener autor por ID

```http
GET /authors/{id}
```

Buscar autores de un libro

```http
GET /authors/find/{isbn}
```

## Ejemplo

```http
GET /authors/1
```

### Respuesta

```json
{
  "id": 1,
  "name": "Gabriel Garcia Marquez",
  "version": 1
}
```

## Consul

Registro automático del servicio mediante:

```java
AuthorsLifeCycle
```

Implementa:

- StartupEvent
- ShutdownEvent
- Service Registration
- Service Deregistration

---

# Proyecto: app-books

Microservicio desarrollado con Quarkus para la gestión de libros e inventario.

## Tecnologías

- Quarkus
- Hibernate ORM
- Panache Repository
- PostgreSQL
- Flyway
- JSON-B
- REST Client
- Consul
- SmallRye Stork

## Conceptos aprendidos

- Relaciones One-To-One
- Relaciones Many-To-Many
- DTOs
- Service Layer
- MicroProfile REST Client
- Service Discovery
- Load Balancing
- Round Robin
- Comunicación entre Microservicios

## Entidades

### Book

```text
Book
├── isbn
├── title
├── price
└── version
```

### Inventory

```text
Inventory
├── sold
├── supplied
└── version
```

## Relaciones

### One-To-One

```text
Book
 │
 │ One-To-One
 ▼
Inventory
```

### Many-To-Many

```text
Book
 │
 │ Many-To-Many
 ▼
Author
```

## DTOs

```text
BookDto

AuthorDto
```

## Endpoints

```http
GET /books

GET /books/{isbn}
```

## Comunicación entre microservicios

```text
app-books
      │
      ▼

AuthorRestClient

      │
      ▼

app-authors
```

Implementado mediante:

```java
@RestClient
```

---

## Service Discovery

Inicialmente:

```java
@RegisterRestClient(
    baseUri = "http://localhost:8070"
)
```

Posteriormente:

```java
@RegisterRestClient(
    baseUri = "stork://app-authors"
)
```

---

## Load Balancing con SmallRye Stork

Configuración:

```properties
quarkus.stork.app-authors.service-discovery.type=static

quarkus.stork.app-authors.service-discovery.address-list=localhost:8070,localhost:8071,localhost:8072

quarkus.stork.app-authors.load-balancer.type=round-robin
```

Instancias simuladas:

```text
localhost:8070

localhost:8071

localhost:8072
```

Balanceador:

```text
Round Robin
```

Distribuye automáticamente las peticiones entre las distintas instancias de `app-authors`.

---

# Proyecto: app-customers

Microservicio desarrollado con Spring Boot para explorar Service Discovery utilizando Spring Cloud Consul.

## Tecnologías

- Spring Boot
- Spring MVC
- Spring Cloud Consul Discovery
- Spring Actuator
- Tomcat Embebido

## Conceptos aprendidos

- Spring Boot
- Auto Configuration
- Spring MVC
- Actuator
- Health Checks
- Service Discovery
- Registro automático de servicios

## Configuración

```yaml
server:
  port: 8090

spring:
  application:
    name: app-customers

  cloud:
    consul:
      host: localhost
      port: 8500
```

## Registro Automático

Spring registra automáticamente el servicio en Consul mediante:

```text
spring-cloud-starter-consul-discovery
```

sin necesidad de implementar clases de ciclo de vida como:

```java
AuthorsLifeCycle

BooksLifeCycle
```

## Health Check

Spring expone automáticamente:

```http
/actuator/health
```

Consul utiliza este endpoint para verificar el estado del servicio.

---

# Service Discovery

Durante el curso se implementaron dos enfoques:

## Registro Manual con Quarkus

```text
app-authors
      │
      ▼

AuthorsLifeCycle

      │
      ▼

Consul
```

```text
app-books
      │
      ▼

BooksLifeCycle

      │
      ▼

Consul
```

---

## Registro Automático con Spring Boot

```text
app-customers
      │
      ▼

Spring Cloud Consul Discovery

      │
      ▼

Consul
```

---

# Base de Datos

## PostgreSQL

Base de datos utilizada:

```text
modelo-db
```

Ejecutada mediante Docker Compose.

## Principales tablas

```text
authors
books
inventory
books_authors
```

---

# Flyway

Migraciones gestionadas mediante:

```text
Flyway
```

Ejemplos:

```text
V1.0.1__crear_tabla_autores.sql

V1.0.2__crear_tabla_libros.sql

V1.0.3__crear_tabla_inventory.sql
```

Beneficios:

- Versionado de base de datos
- Migraciones automáticas
- Reproducibilidad del entorno

---

# Docker

Docker se utiliza para ejecutar la infraestructura de apoyo.

## PostgreSQL

```text
localhost:5432
```

## Adminer

```text
http://localhost:9080
```

## Consul

```text
http://localhost:8500
```

---

# Tecnologías Utilizadas

- Java 25
- Gradle
- PostgreSQL
- Docker
- Docker Compose
- Apache Tomcat
- RESTEasy
- Undertow
- Helidon
- Quarkus
- Spring Boot
- Spring MVC
- Hibernate ORM
- JPA
- Panache Repository
- CDI
- MicroProfile Config
- MicroProfile REST Client
- Flyway
- Consul
- Spring Cloud Consul Discovery
- SmallRye Stork
- JSON-B

---

# Autor

**Jhonny Eduardo Ninabanda Pambabay**

Universidad Central del Ecuador

Facultad de Ingeniería y Ciencias Aplicadas

Periodo Académico: 2026 - 2027

---

# Estado del Proyecto

✅ web01 implementado

✅ web02 implementado

✅ web03 implementado

✅ app-authors implementado

✅ app-books implementado

✅ app-customers implementado

✅ JPA / Hibernate

✅ Panache Repository

✅ DTOs

✅ Service Layer

✅ REST Client

✅ Flyway

✅ Consul

✅ Service Discovery

✅ Self Registration

✅ Spring Cloud Consul Discovery

✅ SmallRye Stork

✅ Load Balancing Round Robin

---

**Continuando el aprendizaje de Arquitecturas Distribuidas, Microservicios, Service Discovery, Load Balancing y Cloud Native Java.**
