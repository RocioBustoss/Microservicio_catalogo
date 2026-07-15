# Microservicio de Catálogo - EcoMarket SPA

## Descripción del proyecto
El microservicio de Catálogo administra la información de los productos y sus categorías dentro de EcoMarket SPA. Su objetivo es mantener actualizado el catálogo disponible para los clientes, permitiendo registrar, consultar, modificar y eliminar productos y categorías mediante una API REST desarrollada con Spring Boot.

## Integrantes
- Dairys Bernal
- Rocio Bustos
- Amaru Burdiles

## Microservicios implementados
- API Gateway
- Usuarios
- Inventario
- Catálogo
- Cupones
- Pedidos
- Ventas
- Envíos
- Reportes y Soporte

## Rutas principales
Catálogos
GET / POST
/api/ecomarket/v1/catalogos


Categorías
GET / POST
/api/ecomarket/v1/categorias


Productos del catálogo
GET / POST
/api/ecomarket/v1/productos


## Documentación Swagger
Swagger UI
http://localhost:8090/doc/swagger-ui.html

OpenAPI
http://localhost:8090/v3/api-docs


## Ejecución local
1. Clonar el repositorio.
2. Configurar la base de datos MySQL correspondiente.
3. Ejecutar el proyecto con Spring Boot.
4. Verificar que el servicio esté disponible en el puerto **8090**.
5. Acceder a Swagger para probar los endpoints.

## Ejecución mediante API Gateway
http://localhost:9000/api/ecomarket/v1/catalogos

