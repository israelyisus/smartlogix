# SmartLogix

Plataforma web de gestion logistica para PYMEs, desarrollada como proyecto semestral para el ramo Desarrollo Fullstack III.
Permite a pequeñas y medianas empresas gestionar su inventario, crear pedidos, hacer seguimiento de envios y recibir notificaciones — todo desde una interfaz web moderna.


- Registro e inicio de sesion con JWT
- Gestion de inventario con alertas de stock bajo
- Creacion de pedidos con seleccion de region y tipo de envio
- Asignacion automatica de transportista segun la región
- Seguimiento de envios en tiempo real
- Panel de notificaciones y alertas


## Tecnologias usadas

**Backend:** Java con Spring Boot, dividido en 6 microservicios independientes  
**Frontend:** React  
**Base de datos:** PostgreSQL (una por microservicio)  
**Mensajeria:** Apache Kafka  
**Cache:** Redis  
**Infraestructura:** Docker


## como ejecutar el proyecto necesario docker desktop

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) — es lo unico necesario

## Pasos para ejecutar

Paso 1 abre Docker Desktop y espera a que este corriend.
Paso 2 abre una terminal en la carpeta del proyecto y ejecuta:

comando:
docker-compose up --build


Esto descarga las imagenes necesarias, construye los servicios y los levanta todos juntos. La primera vez puede tardar unos minutos.

Paso 3 Cuando veas en la consola mensajes como `Started MsUsuariosApplication`, `Started ApiGatewayApplication`, etc, el sistema esta listo.

Oaso 4 Abre el navegador y entra a:

---
http://localhost:3000
---


## comando extra
---
.\actualizar.ps1 
permite ejecutar todo a la vez
---

## Como se usa

1. Haz clic en **Registrate aqui** y crea una cuenta (tipo PYME)
2. Inicia sesion con tus credenciales
3. Ve a **Inventario** y agrega algunos productos
4. Ve a **Pedidos**, crea un pedido seleccionando producto, region y tipo de envio
5. Revisa **Envios** para ver el transportista asignado
6. En **Notificaciones** puedes ver las alertas de stock bajo

---

## Para apagar el sistema

En la misma terminal donde esta corriendo, presiona `Ctrl + C`.
Si quieres apagarlo desde otra terminal:

---
docker-compose down
---

## Puertos utilizados

| Servicio | Puerto |
|---------|--------|
| Frontend | 3000 |
| API Gateway | 8080 |
| ms-usuarios | 8084 |
| ms-inventario | 8081 |
| ms-pedidos | 8082 |
| ms-envios | 8083 |
| ms-notificaciones | 8085 |

## DTOs

Cada microservicio usa DTOs para no exponer la entidad de base de datos directamente, evitando datos sensibles y referencias circulares en el JSON.

| DTO | Microservicio | Para que sirve |
|-----|---------------|-----------------|
| RegistroDTO | ms-usuarios | Datos de registro (email, password, tipo, rut, empresa) |
| ProductoDTO | ms-inventario | Crear o editar un producto del inventario |
| PedidoDTO | ms-pedidos | Crear un pedido con items, region y tipo de envio |
| EnvioResponseDTO | ms-envios | Devuelve el transportista y codigo de seguimiento asignado |
| NotificacionEventoDTO | Kafka → ms-notificaciones | Evento que dispara las notificaciones al confirmar un pedido |

## Pruebas unitarias

Se implementaron 32 pruebas unitarias con JUnit 5 y Mockito, siguiendo la estructura AAA (Arrange-Act-Assert), todas aprobadas.

| Microservicio | Clase de prueba | Pruebas |
|---------------|------------------|---------|
| ms-usuarios | AuthServiceTest | 5 |
| ms-inventario | ProductoServiceTest | 7 |
| ms-pedidos | PedidoServiceTest | 6 |
| ms-envios | EnvioStrategyTest | 7 |
| ms-notificaciones | ObserverTest | 7 |

Para ejecutarlas en un microservicio:

---
cd ms-usuarios
.\mvnw test
---
