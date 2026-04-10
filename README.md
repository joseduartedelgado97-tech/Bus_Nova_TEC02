# BusNovaTech – SC-304 Estructuras de Datos

**Curso:** SC-304 Estructuras de Datos
**Profesor:** Jose Ariel Arias Mendez
**Universidad Fidélitas**

---

## Integrantes (Segundo Avance)

| Nombre | Responsabilidad |
|--------|----------------|
| Daniel Barrientos | Correcciones Módulo 1.1 + Persistencia (colas.json, atendidos.json) |
| Mario Alberto Ortega González | Módulo 1.3: Llenado de colas (asignación por menor carga) |
| John Anthony Fletcher Venegas | Módulo 1.2: Atención de tiquetes (abordar, cobro, inspector) |
| José | Integración general + menú principal |

---

## Requerimientos implementados en este avance

### Módulo 1.1 (correcciones)
- `Tickets.java` corregido con todos los campos del enunciado: `nombre`, `id`, `edad`, `monedaCuenta`, `horaCompra` (automática), `horaAbordaje` (por defecto -1), `servicio` (por defecto NA), `tipoBus`.
- `NodoTickets.java` actualizado para trabajar con el modelo corregido.

### Módulo 1.2 – Atención de tiquetes
- Auto-atención inmediata: si al crear un tiquete la cola del bus asignado está vacía y el inspector está libre, se atiende automáticamente.
- Función "Abordar" en el menú: el inspector atiende el siguiente tiquete en espera del bus seleccionado.
- Al atender: se actualiza `horaAbordaje` con la hora del sistema y se libera al inspector.
- Cobro por tipo de servicio al abordar:
  - VIP: $100 adicionales.
  - Regular: $20.
  - Carga: $20 + $10 por libra (solicita cantidad de libras).
  - Ejecutivo: $1000 adicionales.
- Si el cliente se niega a pagar, el tiquete es removido de la cola.
- Opción de menú "Ver atendidos" muestra el historial desde `atendidos.json`.
- Persistencia en `atendidos.json`: guarda bus, terminal y datos del cliente atendido.

### Módulo 1.3 – Llenado de colas
- Tiquetes de tipo Regular se asignan al bus Normal con menor cantidad de personas en fila (balanceo de carga). En caso de empate se asigna al primero encontrado.
- Tiquetes Preferencial se asignan únicamente al bus preferencial (uno solo).
- Tiquetes Directo se asignan únicamente al bus directo (uno solo).
- Estado de las colas se serializa en `colas.json` cada vez que se encola un tiquete.
- Al iniciar el sistema se carga `colas.json` para restaurar los tiquetes pendientes.

---

## Correcciones al primer avance

- Campos de `Tickets.java` corregidos (el primer avance tenía `ruta`, `dia`, `hora`, `cantidad`, `precio` incorrectos).
- Menú principal reorganizado: eliminado "Módulo Terminales" (en desarrollo), Tickets movido a opción 2, todas las opciones de salida/volver cambiadas a 0.
- Bug de selección de moneda corregido: antes siempre asignaba "colones" sin importar la elección del usuario.
- Bug de selección de tipo de bus corregido: antes siempre asignaba Regular sin importar la elección del usuario.
- Lógica de creación de tiquetes extraída del Main a la clase `ManejoCreacionTickets` para mantener el Main limpio.

---

## Requerimientos pendientes

- **Módulo 1.2 (parcial):** Integración del web service del Banco Central (BCCR) para conversión de colones a dólares al momento del cobro. Pendiente para el tercer avance.
- **Módulo 1.4:** Servicios complementarios con grafos (pendiente).
- **Módulo 1.5:** Consulta del tipo de cambio BCCR como opción de menú independiente (pendiente, se implementará junto con el cobro en módulo 1.2).

---

## Archivos de datos generados

| Archivo | Descripción |
|---------|-------------|
| `data/config.json` | Configuración de la terminal y buses. Se genera en la primera ejecución. |
| `data/usuarios.json` | Usuarios registrados con sus contraseñas. |
| `data/colas.json` | Estado actual de las colas de tiquetes por bus. Se carga al iniciar. |
| `data/atendidos.json` | Historial acumulativo de todos los tiquetes atendidos. |

---

## Cómo ejecutar el proyecto

1. Abrir el proyecto en NetBeans.
2. Click derecho sobre el proyecto → **Run**.
3. Clase principal: `com.mycompany.busnovatech.Main`
4. En la primera ejecución el sistema pedirá crear la terminal y los buses (Módulo Buses → se crea automáticamente).
5. Los archivos JSON se generan en la carpeta `data/` en la raíz del proyecto.

> Si se borra `config.json`, el sistema solicitará configurar la terminal nuevamente.
> Si se borra `colas.json`, las colas inician vacías (tiquetes pendientes se pierden).

---

## Documentación de clases y métodos principales

### `Main`
Clase principal. Contiene el menú de autenticación y el menú principal. Gestiona las referencias estáticas a `colaBuses`, `colasManager`, `configManager` y `atencion` para que sean accesibles por las demás clases.

### `Tickets` (`Modelos/`)
Modelo de tiquete. Almacena todos los datos del cliente y del servicio. `horaCompra` se asigna automáticamente al construir. `horaAbordaje` inicia en -1 y se actualiza al ser atendido.

### `NodoTickets` (`Estructuras/`)
Nodo de la cola enlazada de tiquetes. Contiene un `Tickets` y un puntero `siguiente`.

### `ColaTiquetes` (`Estructuras/`)
Cola FIFO de tiquetes para un bus. Implementada con lista enlazada propia (sin `java.util`). Métodos: `encolar()`, `desencolar()`, `getFrente()`, `getTamanio()`, `estaVacia()`.

### `ColaBuses` (`Estructuras/`)
Cola de buses del sistema. Implementada con lista enlazada propia. Incluye `buscarBusMenorCarga()` que recorre los buses de tipo Regular y retorna el de menor cantidad de tiquetes en espera.

### `Bus` (`Buses/`)
Representa un bus del sistema. Contiene su `ColaTiquetes` propia y el atributo `inspectorOcupado` (booleano) que controla si el inspector puede atender al siguiente cliente.

### `Atencion`
Gestiona la atención de tiquetes. Métodos principales:
- `atenderInmediatoSiAplica(Bus)`: auto-atención si la cola tenía un solo tiquete y el inspector está libre.
- `abordar(Bus)`: atención manual del siguiente tiquete en espera.
- `procesarPago(Tickets)`: solicita tipo de servicio, calcula monto y confirma pago.
- `verAtendidos()`: retorna el historial formateado desde `atendidos.json`.

### `ManejoCreacionTickets`
Maneja la lógica de creación de tiquetes. Separado del Main para mantenerlo limpio. `crearTicket()` solicita datos al cliente, asigna el bus según tipo y menor carga, y activa la auto-atención si aplica. `verTickets()` muestra las colas actuales por bus.

### `ColasManager` (`config/`)
Persistencia de colas y atendidos. Métodos:
- `guardarColas(ColaBuses)`: serializa el estado de todas las colas a `colas.json`.
- `cargarColas(ColaBuses)`: restaura las colas desde `colas.json` al iniciar.
- `guardarAtendido(Tickets, int, String)`: agrega un tiquete atendido al historial en `atendidos.json`.
- `cargarAtendidos()`: lee y retorna el array JSON de `atendidos.json`.

### `ConfigManager` (`config/`)
Persistencia de la configuración. Maneja `config.json` con la terminal y los buses. Valida que siempre exista un bus Preferencial, uno Directo y al menos uno Regular.

### `ManagerUsuarios`
Persistencia de usuarios en `usuarios.json`. Carga y guarda la lista enlazada de usuarios usando Gson.

### `ListaUsuarios`
Lista enlazada propia de usuarios (sin `java.util`). Métodos: `agregarUsuario()`, `buscarUsuario()`.

### `Registro`
Lógica de registro de nuevos usuarios. Valida duplicados y persiste mediante `ManagerUsuarios`.

---

*Proyecto desarrollado para SC-304 Estructuras de Datos – Universidad Fidélitas*
