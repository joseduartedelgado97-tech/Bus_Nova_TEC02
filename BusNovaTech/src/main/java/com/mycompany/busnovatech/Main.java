package com.mycompany.busnovatech;
import javax.swing.JOptionPane;
import com.mycompany.busnovatech.Grafo.ModuloGrafo;
import com.mycompany.busnovatech.config.*;
import com.mycompany.busnovatech.Buses.*;
import com.mycompany.busnovatech.Estructuras.*;
import com.mycompany.busnovatech.Modelos.*;
import com.mycompany.busnovatech.config.ColasManager;

public class Main {
    public static ColaBuses colaBuses;
    public static ConfigManager configManager = new ConfigManager();
    public static ColasManager colasManager = new ColasManager();
    public static Configuracion configuracion;

    public static Atencion atencion;

    public static ListaUsuarios listaUsuarios;
    public static ManagerUsuarios managerUsuarios;

    public static void main(String[] args) {
        
        managerUsuarios = new ManagerUsuarios();

        listaUsuarios = managerUsuarios.cargarUsuarios();
        int opcion = 0;

        do { 
            try {

                String input = JOptionPane.showInputDialog(
                        "1. Registrar\n2. Iniciar sesión\n0. Salir"
                );

                if (input == null) {
                    opcion = 0;
                } else {
                    opcion = Integer.parseInt(input);
                }

                switch (opcion) {

                    case 1:
                        Registro.registrar(listaUsuarios, managerUsuarios);
                        break;

                    case 2:
                        login(listaUsuarios);
                        break;

                    case 0:
                        JOptionPane.showMessageDialog(null, "Saliendo...");
                        break;

                    default:
                        JOptionPane.showMessageDialog(null, "Opción inválida");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, 
                    "Error: Debe ingresar un número válido.");
            }

        } while (opcion != 0);
    }
    
    /**
     * Solicita credenciales al usuario y abre el menú principal si son correctas.
     *
     * @param lista Lista de usuarios registrados para validar el login
     */
    public static void login(ListaUsuarios lista) {

        String nombre = JOptionPane.showInputDialog("Usuario:");
        if (nombre == null) return;

        String pass = JOptionPane.showInputDialog("Contraseña:");
        if (pass == null) return;

        Usuario usuario = lista.buscarUsuario(nombre);

        if (usuario != null && usuario.validarContrasena(pass)) {
            JOptionPane.showMessageDialog(null, "Bienvenido " + nombre);
            menuPrincipal();
        } else {
            JOptionPane.showMessageDialog(null, "Credenciales incorrectas.");
        }
    }

    /**
     * Carga la configuración del sistema y muestra el menú principal con acceso
     * a todos los módulos: Buses, Tickets, Atención y Reportes.
     */
    public static void menuPrincipal() {

        try {
            configuracion = configManager.cargarConfig();

            if (configuracion != null && configuracion.getTerminalBuses() != null) {
                colaBuses = configuracion.getTerminalBuses().getColaBuses();
                // Restaurar tiquetes pendientes del cierre anterior
                colasManager.cargarColas(colaBuses);
                atencion = new Atencion(colaBuses, colasManager);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al cargar/crear la configuración: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        int opcionMenu = 0;

        do {
            try {
                String texto = "========= BusNovaTech =========\n"
                        + "1. Módulo Buses\n"
                        + "2. Módulo Tickets\n"
                        + "3. Módulo Atención / Cola\n"
                        + "4. MÓDULO 4 (Reportes / Historial)\n"
                        + "0. Cerrar Sesión\n\n"
                        + "5. Módulo Grafo / Rutas\n"
                        + "Digite una opción:";

                String input = JOptionPane.showInputDialog(texto);
                if (input == null) return;

                opcionMenu = Integer.parseInt(input);

                switch (opcionMenu) {

                    case 1:
                        // Si no hay configuración aún, crearla antes de entrar al módulo
                        if (configuracion == null || configuracion.getTerminalBuses() == null) {
                            try {
                                configuracion = configManager.crearTerminal();
                                colaBuses = configuracion.getTerminalBuses().getColaBuses();
                                atencion = new Atencion(colaBuses, colasManager);
                                JOptionPane.showMessageDialog(null, "Terminal y buses creados correctamente.");
                            } catch (Exception e) {
                                JOptionPane.showMessageDialog(null, "Error al crear la terminal: " + e.getMessage());
                                break;
                            }
                        }
                        menuBuses();
                        break;

                    case 2:
                        menuTickets();
                        break;

                    case 3:
                        menuAtencion();
                        break;

                    case 4:
                        Modulo4Aportes.mostrar(listaUsuarios, configuracion);
                        break;
                        
                    case 5:
                        ModuloGrafo.mostrarMenu();
                        break;

                    case 0:
                        JOptionPane.showMessageDialog(null, "Cerrando sesión...");
                        break;

                    default:
                        JOptionPane.showMessageDialog(null, "Opción inválida");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Debe ingresar un número válido.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error inesperado: " + e.getMessage());
            }

        } while (opcionMenu != 0);
    }

    // ─── MÓDULO BUSES ─────────────────────────────────────────────────────────

    /**
     * Muestra el submenú del módulo de buses con opciones para ver,
     * agregar y eliminar buses de forma dinámica.
     * Es llamado desde menuPrincipal() en la opción 1.
     */
    public static void menuBuses() {
        int opcion = 0;
        do {
            try {
                String input = JOptionPane.showInputDialog(
                        "=== Módulo Buses ===\n"
                        + "1. Ver buses\n"
                        + "2. Agregar bus\n"
                        + "3. Eliminar bus\n"
                        + "0. Volver\n\n"
                        + "Digite una opción:"
                );
                if (input == null) return;
                opcion = Integer.parseInt(input);

                switch (opcion) {
                    case 1:
                        verBuses();
                        break;
                    case 2:
                        try {
                            configManager.agregarBus(configuracion);
                            // Refrescar referencia local de la cola
                            colaBuses = configuracion.getTerminalBuses().getColaBuses();
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
                        }
                        break;
                    case 3:
                        try {
                            configManager.eliminarBus(configuracion);
                            // Refrescar referencia local de la cola
                            colaBuses = configuracion.getTerminalBuses().getColaBuses();
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
                        }
                        break;
                    case 0:
                        break;
                    default:
                        JOptionPane.showMessageDialog(null, "Opción inválida.");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Debe ingresar un número válido.");
            }
        } while (opcion != 0);
    }

    /**
     * Muestra en pantalla la lista de todos los buses registrados con su ID,
     * terminal, tipo y cantidad de tiquetes en espera.
     */
    public static void verBuses() {
        if (colaBuses == null || colaBuses.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay buses disponibles.");
            return;
        }
        try {
            String mensaje = "=== Lista de Buses ===\n";
            Bus actual = colaBuses.front();
            while (actual != null) {
                mensaje += "Bus ID: " + actual.getIdBus()
                        + "  (" + actual.getTipoBus() + ")"
                        + "  Terminal: " + actual.getTerminal() + "\n"
                        + "  Capacidad total  : " + actual.getCapacidad() + "\n"
                        + "  Asientos reserv. : " + actual.getAsientosReservados() + "\n"
                        + "  Ya abordaron     : " + actual.getPasajerosAbordados() + "\n"
                        + "  Disponibles      : " + actual.getAsientosDisponibles() + "\n"
                        + "------------------------------\n";
                actual = actual.getSiguiente();
            }
            JOptionPane.showMessageDialog(null, mensaje);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al listar buses: " + e.getMessage());
        }
    }

    // ─── MÓDULO ATENCIÓN ──────────────────────────────────────────────────────

    /**
     * Muestra el submenú del módulo de atención. Presenta el estado actual de cada
     * inspector (libre/ocupado) y permite iniciar o finalizar la atención manualmente.
     */
    public static void menuAtencion() {
        if (atencion == null || colaBuses == null || colaBuses.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay buses disponibles. Configure la terminal primero (Módulo 1).");
            return;
        }

        int opcion = 0;
        do {
            try {
                // Construir encabezado con estado de cada inspector
                String estadoBuses = "=== Estado de Inspectores ===\n";
                try {
                    Bus busActual = colaBuses.front();
                    while (busActual != null) {
                        String estado = busActual.isInspectorOcupado()
                                ? "OCUPADO (atendiendo: " + busActual.getTicketEnAtencion().getNombre() + ")"
                                : "LIBRE";
                        estadoBuses += "Bus " + busActual.getIdBus()
                                + " (" + busActual.getTipoBus() + ")"
                                + " | Inspector: " + estado
                                + " | En espera: " + busActual.getColaTiquetes().getTamanio()
                                + " | Abordados: " + busActual.getPasajerosAbordados()
                                + " | Disponibles: " + busActual.getAsientosDisponibles() + "\n";
                        busActual = busActual.getSiguiente();
                    }
                } catch (Exception ignored) { }

                String input = JOptionPane.showInputDialog(
                        estadoBuses
                        + "\n=== Módulo Atención ===\n"
                        + "1. Atender Ticket\n"
                        + "2. Finalizar atencion\n"
                        + "3. Ver atendidos\n"
                        + "0. Volver\n\n"
                        + "Digite una opción:"
                );
                if (input == null) return;
                opcion = Integer.parseInt(input);

                switch (opcion) {
                    case 1:
                        iniciarAtencionTiquete();
                        break;
                    case 2:
                        finalizarAtencionTiquete();
                        break;
                    case 3:
                        try {
                            JOptionPane.showMessageDialog(null, atencion.verAtendidos());
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(null, e.getMessage());
                        }
                        break;
                    case 0:
                        break;
                    default:
                        JOptionPane.showMessageDialog(null, "Opción inválida.");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Debe ingresar un número válido.");
            }
        } while (opcion != 0);
    }

    /**
     * Solicita al usuario un bus con inspector libre y tiquetes en espera,
     * luego inicia la atención del primer tiquete en su cola.
     */
    private static void iniciarAtencionTiquete() {
        String listaBuses = "=== Buses con inspector LIBRE y tiquetes en espera ===\n";
        boolean hay = false;
        try {
            Bus busActual = colaBuses.front();
            while (busActual != null) {
                if (!busActual.isInspectorOcupado() && busActual.getColaTiquetes().getTamanio() > 0) {
                    listaBuses += "ID: " + busActual.getIdBus()
                            + "  Tipo: " + busActual.getTipoBus()
                            + "  En espera: " + busActual.getColaTiquetes().getTamanio() + "\n";
                    hay = true;
                }
                busActual = busActual.getSiguiente();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al listar buses: " + e.getMessage());
            return;
        }

        if (!hay) {
            JOptionPane.showMessageDialog(null, "No hay buses con inspector libre y tiquetes pendientes.");
            return;
        }

        Bus busSeleccionado = seleccionarBusPorId(listaBuses);
        if (busSeleccionado == null) return;

        try {
            atencion.atenderTicketManual(busSeleccionado);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    /**
     * Solicita al usuario un bus con inspector ocupado y procesa el pago
     * del tiquete que está siendo atendido.
     */
    private static void finalizarAtencionTiquete() {
        String listaBuses = "=== Buses con inspector OCUPADO ===\n";
        boolean hay = false;
        try {
            Bus busActual = colaBuses.front();
            while (busActual != null) {
                if (busActual.isInspectorOcupado()) {
                    listaBuses += "ID: " + busActual.getIdBus()
                            + "  Tipo: " + busActual.getTipoBus()
                            + "  Atendiendo: " + busActual.getTicketEnAtencion().getNombre() + "\n";
                    hay = true;
                }
                busActual = busActual.getSiguiente();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al listar buses: " + e.getMessage());
            return;
        }

        if (!hay) {
            JOptionPane.showMessageDialog(null, "No hay inspectores ocupados en este momento.");
            return;
        }

        Bus busSeleccionado = seleccionarBusPorId(listaBuses);
        if (busSeleccionado == null) return;

        try {
            atencion.finalizarAtencion(busSeleccionado);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    /**
     * Muestra un listado de buses y solicita al usuario que ingrese un ID.
     * Retorna el Bus encontrado o null si no existe.
     *
     * @param listaBuses Texto descriptivo con los buses disponibles para mostrar
     * @return Bus seleccionado o null si el ID no es válido
     */
    private static Bus seleccionarBusPorId(String listaBuses) {
        String inputBus = JOptionPane.showInputDialog(listaBuses + "\nIngrese el ID del bus:");
        if (inputBus == null) return null;

        int idBus;
        try {
            idBus = Integer.parseInt(inputBus);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "ID inválido.");
            return null;
        }

        try {
            Bus busActual = colaBuses.front();
            while (busActual != null) {
                if (busActual.getIdBus() == idBus) return busActual;
                busActual = busActual.getSiguiente();
            }
        } catch (Exception ignored) { }

        JOptionPane.showMessageDialog(null, "No existe un bus con ese ID.");
        return null;
    }

    // ─── MÓDULO TICKETS ───────────────────────────────────────────────────────

    /**
     * Muestra el menú del módulo de tiquetes con opciones para crear y consultar.
     */
    public static void menuTickets() {
        int opcion = 0;

        do {
            try {
                String input = JOptionPane.showInputDialog(
                        "======= Módulo Tickets =======\n"
                        + "1. Crear ticket\n"
                        + "2. Ver tickets guardados\n"
                        + "0. Volver\n\n"
                        + "Digite una opción:"
                );

                if (input == null) return;

                opcion = Integer.parseInt(input);

                switch (opcion) {
                    case 1:
                        ManejoCreacionTickets.crearTicket();
                        break;
                    case 2:
                        ManejoCreacionTickets.verTickets();
                        break;
                    case 0:
                        break;
                    default:
                        JOptionPane.showMessageDialog(null, "Opción inválida.");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Debe ingresar un número válido.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error inesperado: " + e.getMessage());
            }

        } while (opcion != 0);
    }

}
