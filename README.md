# Tic-Tac-Toe Heaven

Un juego de tres en raya multijugador con arquitectura Cliente-Servidor (TCP) diseñado bajo el paradigma de Arquitectura Limpia (Clean Architecture) y Domain-Driven Design (DDD).

Proyecto desarrollado empleando una estrategia multi-módulo en Maven, separando estrictamente responsabilidades para lograr el acoplamiento mínimo y un despliegue Dockerizado que garantice reproducibilidad garantizada.

---

## 🏗 Arquitectura Multi-módulo

Este repositorio centraliza tres proyectos Maven interrelacionados:

1. **Shared (`./shared`)**: Contiene el Núcleo y Protocolo.
   - Aquí residen los Value Objects puros y la validación de Reglas de Negocio (Ej. `GameBoard`).
   - Define el Contrato (`CommandRequest`, `CommandResponse`, `GameEvent`) para comunicación bidireccional, garantizando de forma estricta que Cliente y Servidor hablan en el mismo tipo y formato.

2. **Server (`./server`)**: Contiene la capa de Juego Multijugador (Daemon Backend).
   - Posee Arquitectura Hexagonal y lógica de casos de uso (Unirse a partida, Listar salas, Verificación lógica de movimientos).
   - Componentes principales empujados por hilos Virtuales de Java 21+ (`Executors.newVirtualThreadPerTaskExecutor()`) para gran concurrencia.
   - Posee control activo de desconexiones (Grace Period para reconexiones y barrido de desconexiones críticas).

3. **Client (`./client`)**: Interfaz Gráfica (JavaFX).
   - Desacoplado 100% de la lógica pesada. Se encarga únicamente de reflejar eventos emitidos por el Servidor para repintar la UI con JavaFX.
   - Se sirve de un Motor de Reconexión con retroceso exponencial (*Exponential Backoff*) para subsanar caídas de red de forma asíncrona y transparente para el usuario.

---

## 🚀 Requisitos de Ejecución

- **Java JDK 21+** (Solo si NO usas Docker).
- **Maven 3.8+** (Si decides compilarlo localmente).
- **Docker y Docker Compose** (Para la solución Plug&Play independiente de tu SO actual).

---

## 🐳 Despliegue Inmediato (Modo Plug & Play con Docker)

La forma recomendada de arrancar el servidor (y la más óptima para que profesores evalúen su ejecución) es mediante Docker. Se encargará de empaquetar el ecosistema entero en un contenedor Alpine muy ligero sin requerir Maven ni Java localmente.

Abre un Terminal en **esta misma carpeta raíz**:

```bash
# Arranca el servidor (descarga, compila y expone en el puerto 5555)
docker-compose up --build -d

# Para ver los logs del demonio en tiempo real:
docker-compose logs -f
```

¡Listo! El servidor del 3 en Raya estará disponible escuchando en `localhost:5555`.

---

## 💻 Desarrollo Local: Compilar desde Código Fuente y Ejecutar

Si decides no usar contenedores para desarrollo o testing rápido, sigue estos pasos desde la raíz:

### 1. Compilación del Master POM
```bash
# Se encarga de compilar el shared, compilar el server (fat-jar) y preparar client
mvn clean install
```

### 2. Levantar el Servidor (Consola Local)
Abre un terminal en la misma raíz y usa el plugin `exec-maven-plugin`:
```bash
mvn clean compile exec:java -pl server
```

### 🚀 Ejecución del Cliente
1. Importa el proyecto en IntelliJ.
2. Ejecuta la clase `TicTacToeApplication` en el módulo `client`.

### 🧪 Pruebas Multijugador (Local)
He configurado el proyecto para que puedas probar el multijugador fácilmente desde **IntelliJ**:

1. En la barra de herramientas de IntelliJ, selecciona la configuración de ejecución llamada **"TicTacToeClient"**.
2. Dale al botón **Play** (triángulo verde). Se abrirá el primer cliente.
3. Dale al botón **Play** otra vez. Se abrirá un segundo cliente independiente.

*Esto es posible gracias a que la configuración tiene habilitada la opción "Allow multiple instances" (Permitir ejecución en paralelo).*

---

## ⚙️ Configuración (YAML)

El sistema lee las configuraciones desde archivos `.yaml` independientes en módulos:
- **Server**: `server/src/main/resources/config.yaml`
- **Client**: `client/src/main/resources/config.yaml`

El host y puerto deben coincidir (`5555` por defecto). Modifica el archivo del cliente para introducir la dirección IP LAN local y posibilitar la jugabilidad desde dos ordenadores distintos de tu propia red.

---

## 🧪 Notas de Diseño Adicionales y Robustez

- **Gestión Avanzada de Sesiones**: Si un cliente cierra su proceso o pierde internet en mitad de una partida, no finaliza. Se congela disparando una alerta visual de desconexión en el oponente y se concede una ventana de 60 segundos `maxGraceSeconds=60` para volver.
- **Client-Sovereing Identity (SessionId)**: Al reconectar se proporciona un Token inmutable entregado en la conexión primera.
- **Protocolo Custom**: No se usa JSON para maximizar el uso de red. Para este juego sencillo serializamos en texto plano eficiente ej: `MSG_3 MOVE RoomID:142 row:0 col:1`
