/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech;

import javax.swing.JOptionPane;
import com.mycompany.busnovatech.config.Configuracion;
import com.mycompany.busnovatech.Buses.Bus;
import com.mycompany.busnovatech.Estructuras.ColaBuses;

/**
 * Módulo de reportes del sistema. Muestra información de usuarios registrados.
 *
 * @author duart
 */
public class Modulo4Aportes {
    /**
     * muestra el menu del modulo 4.
     * 
     * @param listaUsuarios
     * @param configuracion Configuracion actual del sistema
     */
  

    public static void mostrar(ListaUsuarios listaUsuarios, Configuracion configuracion) {
        int opcion;

        do {
            String menu = """
                === MODULO 4 - REPORTES ===

                1. Ver usuarios registrados
                2. Ver resumen del sistema
                3. Ver tiquetes atendidos
                0. Volver

                Digite una opción:
                """;

            String entrada = JOptionPane.showInputDialog(menu);

            if (entrada == null) {
                return; // Usuario canceló
            }

            try {
                opcion = Integer.parseInt(entrada);

                switch (opcion) {
                    case 1 -> mostrarUsuarios(listaUsuarios);
                    case 2 -> mostrarResumenSistema(configuracion);
                    case 3 -> mostrarAtendidos();
                    case 0 -> JOptionPane.showMessageDialog(null, "Volviendo al menú anterior...");
                    default -> JOptionPane.showMessageDialog(null, "Opción inválida.");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Debe ingresar un número válido.");
                opcion = -1; // Reinicia para continuar el ciclo
            }

        } while (opcion != 0);
    }

    /**
     * Muestra la lista de usuarios registrados.
     */
    public static void mostrarUsuarios(ListaUsuarios listaUsuarios) {
        StringBuilder mensaje = new StringBuilder("=== LISTA DE USUARIOS ===\n\n");

        NodoUsuario actual = listaUsuarios.getCabeza();
        int total = 0;

        if (actual == null) {
            mensaje.append("No hay usuarios registrados.\n");
        } else {
            while (actual != null) {
                total++;
                mensaje.append(total).append(". ").append(actual.dato.getNombreUsuario()).append("\n");
                actual = actual.siguiente;
            }
        }

        mensaje.append("\nTotal de usuarios: ").append(total);
        JOptionPane.showMessageDialog(null, mensaje.toString());
    }

    /**
     * Muestra un resumen general del sistema.
     */
    public static void mostrarResumenSistema(Configuracion configuracion) {
        if (configuracion == null || configuracion.getTerminalBuses() == null) {
            JOptionPane.showMessageDialog(null, "No hay configuración cargada.");
            return;
        }

        ColaBuses colaBuses = configuracion.getTerminalBuses().getColaBuses();

        if (colaBuses == null || colaBuses.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay buses registrados.");
            return;
        }

        StringBuilder mensaje = new StringBuilder("=== RESUMEN DEL SISTEMA ===\n\n");

Bus actual;

try {
    actual = colaBuses.front();
} catch (Exception e) {
    JOptionPane.showMessageDialog(null, "No hay buses registrados.");
    return;
}

int totalBuses = 0, totalPendientes = 0, totalInspectoresOcupados = 0, totalAbordados = 0;

        while (actual != null) {
            totalBuses++;
            int pendientesBus = actual.getColaTiquetes().getTamanio();
            totalPendientes += pendientesBus;
            totalAbordados += actual.getPasajerosAbordados();

            mensaje.append("Bus ID: ").append(actual.getIdBus()).append("\n")
                   .append("Terminal: ").append(actual.getTerminal()).append("\n")
                   .append("Tipo: ").append(actual.getTipoBus()).append("\n")
                   .append("Capacidad: ").append(actual.getCapacidad()).append("\n")
                   .append("Asientos reservados: ").append(actual.getAsientosReservados()).append("\n")
                   .append("Pasajeros abordados: ").append(actual.getPasajerosAbordados()).append("\n")
                   .append("Asientos disponibles: ").append(actual.getAsientosDisponibles()).append("\n")
                   .append("Tiquetes pendientes: ").append(pendientesBus).append("\n");

            if (actual.isInspectorOcupado()) {
                totalInspectoresOcupados++;
                mensaje.append("Inspector: OCUPADO\n");

                if (actual.getTicketEnAtencion() != null) {
                    mensaje.append("Cliente en atención: ").append(actual.getTicketEnAtencion().getNombre()).append("\n")
                           .append("Hora de compra: ").append(actual.getTicketEnAtencion().getHoraCompra()).append("\n");
                }
            } else {
                mensaje.append("Inspector: LIBRE\n");
            }

            mensaje.append("----------------------------------\n");
            actual = actual.getSiguiente();
        }

        mensaje.append("\n=== TOTALES ===\n")
               .append("Total de buses: ").append(totalBuses).append("\n")
               .append("Total de tiquetes pendientes: ").append(totalPendientes).append("\n")
               .append("Buses con inspector ocupado: ").append(totalInspectoresOcupados).append("\n")
               .append("Total de pasajeros abordados: ").append(totalAbordados).append("\n");

        JOptionPane.showMessageDialog(null, mensaje.toString());
    }

    /**
     * Muestra el historial de tiquetes atendidos.
     */
    public static void mostrarAtendidos() {
        try {
            String mensaje = Main.atencion.verAtendidos();
            JOptionPane.showMessageDialog(null, mensaje);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No hay tiquetes atendidos.");
        }
    }
}