# Dulce Antojo — Caso Práctico 2 (Pastelería)

Aplicación web hecha con Spring Boot 3.3.5, Java 21, Thymeleaf, Spring Security, Spring Data JPA y MySQL.

## Paquete base
`com.tuapellido.pasteleria` (subpaquetes: `domain`, `repository`, `service`, `service.impl`, `controller`, `config`, `dto`, `session`)

## Configuración
1. Ejecutar el script SQL del enunciado (crea la BD `pasteleria_ventas` y el usuario `usuario_caso_practico_02` / `123456`).
2. Definir las variables de entorno del correo (nunca se suben al repositorio):
   - `MAIL_USUARIO`: cuenta de Gmail (o usuario de Mailtrap)
   - `MAIL_CLAVE`: contraseña de aplicación (o clave de Mailtrap)
3. Ejecutar la aplicación. Puerto: **8087** → http://localhost:8087

## Credenciales de prueba
| Usuario | Clave | Rol |
|---|---|---|
| admin | Admin123* | ADMIN |
| cliente | Cliente123* | CLIENTE |

## Captura del correo de activación
![Correo de activación](docs/correo-activacion.png)

## Funcionalidades
- Catálogo público, CRUD de categorías y postres (modal de confirmación para eliminar).
- Consultas: derivada (por categoría), JPQL (rango de precio) y SQL nativa (reporte de ventas, solo ADMIN).
- Login con BCrypt, logout, acceso denegado y roles ADMIN / CLIENTE.
- Registro con correo de activación (token) mediante Spring Mail.
- Carrito en sesión con validación de existencias; pedido guardado en una transacción con precio histórico.
- IVA y costo de envío leídos de la tabla `parametro`.
