# 🚀 Spring Boot Blog API Professional

Una API RESTful robusta y escalable para un sistema de blogs, construida con **Java 21** y **Spring Boot 4**. Este proyecto implementa estándares de seguridad de grado industrial, arquitectura limpia y manejo avanzado de excepciones.



## 🛠️ Tecnologías Utilizadas

* **Java 21** & **Spring Boot 4**
* **Spring Security** & **JWT (JSON Web Tokens)**
* **Spring Data JPA** & **PostgreSQL**
* **Lombok** (Para un código más limpio)
* **Hibernate Validator** (Bean Validation JSR 380)
* **Maven** (Gestor de dependencias)

## 🔐 Características Principales

### 1. Seguridad de Nivel Profesional
* **Autenticación Stateless:** Implementación de JWT con el ID de usuario como "ancla" inmutable, permitiendo cambios de email sin invalidar la sesión.
* **Autorización Granular:** Uso de `@PreAuthorize` y SpEL para validar que solo el dueño de un recurso (Post/Comentario) pueda editarlo o borrarlo.
* **Role-Based Access Control (RBAC):** Diferenciación clara entre roles `ADMIN` (gestión de usuarios) y `USER` (creación de contenido).

### 2. Arquitectura y Patrones
* **SOLID Principles:** Responsabilidades separadas. Los servicios no gestionan seguridad, delegando esa tarea a componentes especializados.
* **Data Transfer Objects (DTO):** Uso de DTOs para evitar la exposición de entidades de base de datos y controlar la entrada/salida de datos.
* **Global Exception Handling:** Sistema centralizado que captura errores y responde con un formato JSON estandarizado y amigable.

### 3. Rendimiento
* **Paginación y Ordenamiento:** Implementados en los endpoints de Posts, Comentarios y Usuarios para garantizar tiempos de respuesta constantes independientemente del volumen de datos.

## 📋 Endpoints Principales

### Autenticación e Identidad
* `POST /api/auth/login` - Obtener Token JWT.
* `POST /api/users` - Registro de nuevos usuarios.
* `GET /api/users` - Lista paginada de usuarios (Solo ADMIN).

### Publicaciones (Posts)
* `GET /api/posts` - Lista paginada de posts (Público).
* `POST /api/posts` - Crear post (Autenticado).
* `PUT /api/posts/{id}` - Editar post (Solo el autor).
* `DELETE /api/posts/{id}` - Eliminar post (Solo el autor).

### Comentarios
* `GET /api/comments/post/{postId}` - Comentarios paginados de un post.
* `POST /api/comments/post/{postId}` - Crear comentario (Autenticado).
* `DELETE /api/comments/{id}` - Eliminar comentario (Solo el autor).
