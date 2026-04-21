/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.config;
import com.mycompany.busnovatech.Buses.*;
import com.mycompany.busnovatech.Estructuras.*;
import com.mycompany.busnovatech.Terminales.TerminalDeBuses;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import com.google.gson.Gson;
import javax.swing.JOptionPane;

/**
 *
 * @author daniel-2405
 */
    public class ConfigManager {

    private static final String RUTA_CONFIG = "data/config.json";
    private static final Gson gsonConfig = new Gson();

    /**
     * Carga la configuración del sistema desde config.json.
     * Si el archivo no existe (primera ejecución), solicita al usuario
     * el nombre de la terminal y la cantidad de buses, y guarda el resultado.
     * En ejecuciones posteriores carga directamente sin preguntar.
     *
     * @return Configuracion cargada o creada
     * @throws Exception Si el usuario cancela el proceso inicial
     */
    public Configuracion cargarConfig() throws Exception {

        File file = new File(RUTA_CONFIG);
        Configuracion config;

        if (!file.exists()) {
            // Primera ejecución: pedir terminal y buses al usuario
            config = crearConfigInicial();
            guardarConfiguracion(config);
        } else {
            // Ejecuciones siguientes: cargar sin preguntar
            try (FileReader reader = new FileReader(file)) {
                config = gsonConfig.fromJson(reader, Configuracion.class);
            } catch (Exception e) {
                System.out.println("Configuración inválida, se recreará.");
                config = crearConfigInicial();
                guardarConfiguracion(config);
            }
        }

        return config;
    }

    /**
     * Solicita al usuario los datos de la terminal y la cantidad de buses,
     * construye y retorna la configuración inicial.
     * Solo se llama en la primera ejecución del sistema.
     *
     * @return Configuracion con terminal y cola de buses creada
     * @throws Exception Si el usuario cancela el ingreso
     */
    private Configuracion crearConfigInicial() throws Exception {

        String nombre = JOptionPane.showInputDialog(
                null,
                "Ingrese el nombre de la terminal:",
                "Crear Terminal",
                JOptionPane.QUESTION_MESSAGE
        );

        if (nombre == null || nombre.isEmpty()) {
            throw new Exception("Nombre de terminal inválido o cancelado.");
        }

        String direccion = JOptionPane.showInputDialog(
                null,
                "Ingrese la dirección de la terminal:",
                "Crear Terminal",
                JOptionPane.QUESTION_MESSAGE
        );

        if (direccion == null) {
            direccion = "";
        }

        // Pedir cantidad de buses solo en la primera ejecución
        int cantidad = solicitarCantidadBuses();
        ColaBuses colaBuses = crearColaBusesDelDia(cantidad, nombre);

        TerminalDeBuses terminal = new TerminalDeBuses();
        terminal.setNombreDeTerminal(nombre);
        terminal.setDireccionDeTerminal(direccion);
        terminal.setColaBuses(colaBuses);

        Configuracion config = new Configuracion();
        config.setTerminalBuses(terminal);

        return config;
    }

    /**
     * Solicita al usuario la cantidad total de buses mediante diálogo.
     * Valida que sea mínimo 3 (1 Directo, 1 Preferencial, al menos 1 Regular).
     *
     * @return Cantidad de buses ingresada por el usuario
     * @throws Exception Si el usuario cancela el ingreso
     */
    private int solicitarCantidadBuses() throws Exception {

        while (true) {

            String entrada = JOptionPane.showInputDialog(
                    null,
                    "Ingrese la cantidad total de buses del día (mínimo 3):",
                    "Cantidad de Buses",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (entrada == null) {
                throw new Exception("Ingreso cancelado por el usuario.");
            }

            try {
                int cantidad = Integer.parseInt(entrada);

                if (cantidad < 3) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Debe ingresar mínimo 3 buses (1 Directo, 1 Preferencial y 1 Normal).",
                            "Entrada inválida",
                            JOptionPane.WARNING_MESSAGE
                    );
                    continue;
                }

                return cantidad;

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Ingrese un número válido.",
                        "Entrada inválida",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        }
    }

    /**
     * Crea la cola de buses del sistema: bus 1 = Directo, bus 2 = Preferencial,
     * y el resto Regular.
     *
     * @param cantidad       Total de buses a crear
     * @param nombreTerminal Nombre de la terminal asignada a los buses
     * @return ColaBuses con todos los buses creados
     */
    private ColaBuses crearColaBusesDelDia(int cantidad, String nombreTerminal) {

        ColaBuses nuevaCola = new ColaBuses();

        for (int id = 1; id <= cantidad; id++) {

            if (id == 1) {
                nuevaCola.Enqueue(id, nombreTerminal, TipoBus.Directo);
            } 
            else if (id == 2) {
                nuevaCola.Enqueue(id, nombreTerminal, TipoBus.Preferencial);
            } 
            else {
                nuevaCola.Enqueue(id, nombreTerminal, TipoBus.Regular);
            }
        }

        return nuevaCola;
    }

    /**
     * Agrega un nuevo bus Regular a la cola de buses de la terminal.
     * Solo se permiten buses de tipo Regular ya que Preferencial y Directo
     * son únicos según el enunciado.
     * Asigna automáticamente el siguiente ID disponible y guarda en config.json.
     *
     * @param config La configuración actual del sistema
     * @throws Exception Si ocurre un error al guardar
     */
    public void agregarBus(Configuracion config) throws Exception {
        ColaBuses cola = config.getTerminalBuses().getColaBuses();
        String terminal = config.getTerminalBuses().getNombreDeTerminal();

        // Calcular el siguiente ID disponible recorriendo la cola
        int maxId = 0;
        try {
            Bus actual = cola.front();
            while (actual != null) {
                if (actual.getIdBus() > maxId) maxId = actual.getIdBus();
                actual = actual.getSiguiente();
            }
        } catch (Exception e) { 
            /* cola vacía */ 
        }

        int nuevoId = maxId + 1;

        // Solo se pueden agregar buses Regular (Preferencial y Directo son únicos)
        cola.Enqueue(nuevoId, terminal, TipoBus.Regular);
        guardarConfiguracion(config);

        JOptionPane.showMessageDialog(null,
                "Bus Regular agregado correctamente.\nID asignado: " + nuevoId);
    }

    /**
     * Elimina un bus Regular de la cola de buses por su ID.
     * No permite eliminar el bus Preferencial ni el Directo.
     * No permite eliminar un bus que tenga tiquetes pendientes.
     * Guarda los cambios en config.json.
     *
     * @param config La configuración actual del sistema
     * @throws Exception Si el bus no existe, es Preferencial/Directo, o tiene tiquetes
     */
    public void eliminarBus(Configuracion config) throws Exception {
        ColaBuses cola = config.getTerminalBuses().getColaBuses();

        if (cola.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay buses para eliminar.");
            return;
        }

        // Mostrar buses disponibles
        String listaBuses = "=== Buses disponibles ===\n";
        try {
            Bus actual = cola.front();
            while (actual != null) {
                listaBuses += "ID: " + actual.getIdBus()
                        + "  Tipo: " + actual.getTipoBus()
                        + "  Tiquetes: " + actual.getColaTiquetes().getTamanio() + "\n";
                actual = actual.getSiguiente();
            }
        } catch (Exception e) { /* no hace nada */ }

        String entrada = JOptionPane.showInputDialog(null,
                listaBuses + "\nIngrese el ID del bus a eliminar:",
                "Eliminar Bus",
                JOptionPane.QUESTION_MESSAGE);

        if (entrada == null) return;

        int idBus;
        try {
            idBus = Integer.parseInt(entrada.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "ID inválido.");
            return;
        }

        // Buscar el bus y validar antes de eliminar
        Bus busAEliminar = null;
        try {
            Bus actual = cola.front();
            while (actual != null) {
                if (actual.getIdBus() == idBus) {
                    busAEliminar = actual;
                    break;
                }
                actual = actual.getSiguiente();
            }
        } catch (Exception e) { /* no hace nada */ }

        if (busAEliminar == null) {
            JOptionPane.showMessageDialog(null, "No existe un bus con ID: " + idBus);
            return;
        }

        // No se puede eliminar el bus Preferencial ni el Directo
        if (busAEliminar.getTipoBus() == TipoBus.Preferencial
                || busAEliminar.getTipoBus() == TipoBus.Directo) {
            JOptionPane.showMessageDialog(null,
                    "No se puede eliminar el bus " + busAEliminar.getTipoBus()
                    + ".\nEl sistema requiere exactamente un bus de este tipo.");
            return;
        }

        // No se puede eliminar si tiene tiquetes en espera
        if (!busAEliminar.getColaTiquetes().estaVacia()) {
            JOptionPane.showMessageDialog(null,
                    "No se puede eliminar el bus ID: " + idBus
                    + " porque tiene " + busAEliminar.getColaTiquetes().getTamanio()
                    + " tiquete(s) en espera.");
            return;
        }
        
        // No se puede eliminar si el inspector esta atendiendo un tiquete
        if (busAEliminar.isInspectorOcupado()) {
            JOptionPane.showMessageDialog(null,
            "No se puede eliminar el bus ID: " + idBus
            + " porque el inspector esta ocupado atendiendo un tiquete.");
            return;
        }

        cola.eliminarPorId(idBus);
        guardarConfiguracion(config);

        JOptionPane.showMessageDialog(null,
                "Bus ID: " + idBus + " eliminado correctamente.");
    }

    /**
     * Serializa la configuración actual del sistema a config.json.
     *
     * @param config Configuración a guardar
     * @throws Exception Si ocurre un error de escritura
     */
    public void guardarConfiguracion(Configuracion config) throws Exception {

        try {

            File file = new File(RUTA_CONFIG);
            File parent = file.getParentFile();

            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            try (FileWriter writer = new FileWriter(file)) {
                gsonConfig.toJson(config, writer);
            }

            System.out.println("Archivo guardado en: " + file.getAbsolutePath());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error al guardar la configuración",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /** @return Instancia de Gson usada para serialización de la configuración */
    public static Gson getGsonconfig() {
        return gsonConfig;
    }
    /**
     * Expone la creación de terminal para ser llamada desde el menú principal
     * cuando no existe configuración previa.
     *
     * @return Configuracion con la nueva terminal creada
     * @throws Exception Si el usuario cancela el proceso
     */
    public Configuracion crearTerminal() throws Exception {
        // Llama al método privado para poder usarse en el menu - Mario.
        return crearConfigInicial();
    }
}
