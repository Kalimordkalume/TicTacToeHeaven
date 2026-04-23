# Handoff Doc: Tic-Tac-Toe Heaven Architecture

## Current Status: Robust Implementation
The server is now a fully functional production-ready system following Clean Architecture and DDD principles. It handles complex connectivity scenarios, grace periods, and SSL.

---

## 🏗 Core Architecture

### Infrastructure Layer
- **TCP Server**: High-concurrency server using `ExecutorService` per connection.
- **SSL Support**: Secure communication using TLS (implemented in `GameServer`).
- **SessionCleanupService**: Background service that monitors inactive sessions. 
    - **Lobby Cleanup**: Immediate deletion of waiting rooms if host fails.
    - **Match Grace Period**: 15-second timeout for active matches before triggering automatic forfeiture.
- **ConnectionRegistry**: Maintains the mapping between `SessionId` and open sockets. Supports broadcast and targeted messaging (`sendTo`).

### Application Layer
- **Command Dispatcher**: Routes plain-text commands to specific UseCases.
- **Supported Use Cases**:
    1. `Authenticate`: Player identity and session recovery.
    2. `CreateGame`: Dynamic room creation.
    3. `JoinGame`: Opponent connection.
    4. `ListGames`: Real-time lobby listing.
    5. `Move`: Validated game play.
    6. `Rematch`: Immediate game restart.
    7. `LeaveGame`: Graceful exit.
    8. `UpdateRoomName`: Metadata management.

### Domain Layer
- **GameRoom**: Aggregate root handling player occupancy, symbols, and status.
- **MatchResult**: Domain record capturing final scores and move history.
- **Repositories**: Standardized via interfaces to allow future shifts (e.g., from In-Memory to Postgres).

---

## 📡 Protocol & Real-time Events

### Command Set
- `AUTH <name> [sessionId]`
- `CREATE [name:<roomName>]`
- `JOIN <roomId>`
- `LIST`
- `MOVE <roomId> <row> <col>`
- `LEAVE <roomId>`
- `REMATCH <roomId>`

### Server Events (Push)
- `MOVE_MADE`: Notifies move coordinates and symbol.
- `GAME_STARTED`: Signals match start and player names.
- `GAME_FINISHED`: Final score or winner.
- `PLAYER_ABANDONED`: Triggered immediately on intentional leave or after 15s timeout.
- `PLAYER_DISCONNECTED`: Notifies that the opponent might return.

---

## 🛠 Operation & Cleanup Policy

1. **Wait State**: If a Host disconnects while `WAITING_FOR_PLAYER`, the room is destroyed immediately.
2. **Play State**: If a player disconnects during a match:
    - Broadast `PLAYER_DISCONNECTED`.
    - Wait **15 seconds**.
    - If no reconnect: Trigger `abandon()`, save `MatchResult`, and notify winner.
3. **Graceful Exit**: Clicking the 'X' in the client sends a `LEAVE` command, bypassing the 15s wait.
 viva. Usa `touch()` y `lastSeen: Instant` para detectar desconexiones fantasmas. Guarda temporalmente el `PlayerId` asilado.
   - En el futuro, el "Registro fósil" (Base de Datos) guardará el histórico y ELO por `PlayerId` inmutable; el `Session` es solo el administrador temporal.

4. **El Puente Asíncrono de Eventos**:
   - El Dominio muta su estado y acumula `DomainEvent` usando un patrón "Accumulator" (La clase `AggregateRoot` tiene un `record(event)` y un `pullDomainEvents()`).
   - El `MoveUseCase` (Application) procesa el turno, coge los eventos del Dominio y los publica mediante `EventBus.publish()`.
   - En Infraestructura, `ClientHandler` es un `EventListener`. Recibe el evento de red y lo envía de vuelta por `TCPSocket.send()` al cliente remoto para que se repinte su pantalla.

5. **Configuración Desacoplada (The 12-Factor App)**:
   - Modelado para `SnakeYaml` como jerarquía de POJOs: `TicTacToeConfig` la cual se compone de `ServerProperties` (port, maxClients) y `SessionProperties` (ttlMinutes). Estas clases mapean directamente los objetos jerárquicos del archivo YAML.

---

## 🧬 2. Diccionario de Clases por Capas (Ver `.puml` aportados por el usuario)

### Capa de Dominio (El Rey)
Diseñada rigurosamente con Value Objects (Clases inmutables con métodos estáticos validadores como `PlayerId.createNew()` o `Move.of()`).
- **Agregado Raiz**: `GameRoom` (posee a dos `Player`, un `Game`, estado de sala `RoomStatus` y un acumulador de Eventos).
- **Entidad secundaria**: `Player` (Entity, identificada por `PlayerId` y vinculada temporalmente a un `SessionId`).
- **Mecánica**: `Game` y `GameBoard`. Contienen el `GameStatus` (IN_PROGRESS, X_WON, etc.), el historial de `Move`s y variables `PlayerSymbol` (X, O, EMPTY).

### Capa de Aplicación (El Orquestador)
- **`CommandDispatcher`**: Recibe text parseado `CommandRequest`, mira el `CommandType` (enum) y redirige al Caso de Uso inyectando de forma segura el `SessionId` vinculado a la IP.
- **Use Cases**: `ConnectUseCase`, `MoveUseCase`, `CreateGameUseCase`... Procesan, validan con el Repositorio y publican eventos al Bus.
- **`Session`**: Componente crítico que rastrea la conexión persistente con tiempos absolutos en UTF (`java.time.Instant`).

### Capa de Infraestructura (Los Sirvientes)
- **`GameServer`**: Clase maestra que levanta el puerto y crea `ClientHandler`s por cada usuario nuevo usando un ThreadPool.
- **`TcpConnection` && `CommandParser`**: Traductores en bruto del Socket a objetos POJO `CommandRequest`.
- **Repositorios Modestos**: `InMemorySessionRepository` e `InMemoryGameRoomRepository` usando `ConcurrentHashMap`.

---

## 🚀 3. Siguientes Pasos (Tu primera misión)

Al retomar esta conversación en una nueva carpeta vacía, debes ofrecerle al usuario acometer el **Hito 1**:

1. Inicializar el proyecto Java con un `pom.xml` o `build.gradle` base.
2. Añadir dependencias críticas: JUnit 5 (Júpiter), AssertJ y si es necesario SnakeYaml.
3. Crear el andamiaje de paquetes: `domain`, `application`, `infrastructure`.
4. **Comenzar el Desarrollo Guiado por Pruebas (TDD) desde el interior (Dominio)**: Escribir los primeros Tests Unitarios (siguiendo ciclo `Red -> Green -> Refactor`) para los `Value Objects` del dominio (ej: validaciones de que un `PlayerEmail` es correcto o un `PlayerId` no es nulo) o la entidad core `Player` y `GameBoard`.
