# Análisis de Arquitectura Integral - Tic-Tac-Toe Heaven

Este documento detalla la estructura y los patrones de diseño que permiten que el Cliente, el Servidor y la API convivan de forma escalable y robusta.

## 1. Visión General de Módulos

El sistema se divide en cuatro grandes módulos, cada uno con una responsabilidad clara y fronteras definidas:

| Módulo | Responsabilidad | Tecnología Clave |
| :--- | :--- | :--- |
| **Shared** | Contratos de dominio y protocolo de comunicación. | Java 21 Records / Jackson 2 |
| **Server** | Orquestación de partidas, lógica de juego y concurrencia. | Virtual Threads (Java 25) / DDD |
| **API** | Persistencia a largo plazo y servicios REST. | Spring Boot 4 / Hibernate 7 / PostgreSQL |
| **Client** | Interfaz de usuario e interacción en tiempo real con el servidor. | JavaFX / Protocolo Binario via Sockets |

---

## 2. Patrones Arquitectónicos Aplicados

### A. Clean Architecture (Hexagonal)
Tanto el **Server** como el **Client** siguen una estructura de capas para aislar la lógica del negocio de los detalles técnicos:
- **Domain**: Entidades (Game, Player) y reglas de negocio puras.
- **Application**: Casos de uso (MoveUseCase, AuthenticateUseCase) que orquestan el flujo.
- **Infrastructure**: Implementaciones de red (SslSockets), persistencia (HTTP/In-memory) y configuración.

### B. Soberanía de Identidad del Cliente
A diferencia de sistemas donde el servidor impone la identidad, aquí el cliente "llega con su ID" (`UUID`). El servidor valida este ID y mantiene una sesión efímera, permitiendo la reconexión transparente si la red falla.

### C. Protocolo Orientado a Comandos
La comunicación Cliente-Servidor no es un simple intercambio de datos, sino un flujo de **CommandRequest** y **CommandResponse** gestionados por un `CommandDispatcher` en el servidor.

---

## 3. El Corazón DDD (Domain-Driven Design)

La lógica de negocio se protege en el **Dominio** mediante:
- **Aggregate Roots**: `GameRoom` centraliza la consistencia de la partida.
- **Value Objects**: Objetos inmutables como `PlayerName`, `Board` y `Symbol` que garantizan la validez de los datos sin lógica de identidad.
- **Domain Events**: El uso de `MovePlayedEvent` y `GameFinishedEvent` permite que el sistema reaccione a cambios de estado de forma reactiva y desacoplada.

## 4. Arquitectura Dirigida por Eventos y Persistencia

El proceso de guardado es ahora **reactivo**:
1.  **Domain**: La entidad `GameRoom` publica un `GameFinishedEvent`.
2.  **Application**: El `EventBus` distribuye el evento a los suscriptores interesados.
3.  **Infrastructure**: El suscriptor `HttpMatchRepository` captura el evento, traduce el estado a un `MatchRecord` y realiza el envio REST a la API.

## 5. Seguridad y Concurrencia

El sistema garantiza la robustez mediante:
- **TLS 1.3**: Implementado mediante `SslContextFactory` en los extremos de comunicación (Cliente y Servidor).
- **Virtual Threads**: El motor de juego utiliza hilos virtuales (Java 25) para manejar miles de sesiones concurrentes de forma ligera, permitiendo que cada `ClientHandler` sea una unidad de ejecución aislada y eficiente.
