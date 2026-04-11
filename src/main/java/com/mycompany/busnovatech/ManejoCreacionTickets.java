/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech;

import com.mycompany.busnovatech.Buses.Bus;
import com.mycompany.busnovatech.Buses.TipoBus;
import com.mycompany.busnovatech.Estructuras.NodoTickets;
import static com.mycompany.busnovatech.Main.colaBuses;
import static com.mycompany.busnovatech.Main.colasManager;
import com.mycompany.busnovatech.Modelos.Tickets;
import javax.swing.JOptionPane;

/**
 *  Clase que maneja la logica de la creacion de los tiquetes.
 *  Lo corrí del main para mantener Main fuera de toda logica posible y solo se encargue de ejecutar las clases.
 * @author Mario & Jonh
 */
public class ManejoCreacionTickets {

    /**
     *
     * Solicita los datos del cliente al usuario y crea un tiquete en la cola
     * del bus seleccionado. Guarda el estado en colas.json al finalizar.
     */
    public static void crearTicket() {
        if (colaBuses == null || colaBuses.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay buses disponibles. Configure la terminal primero (Módulo 1).");
            return;
        }

        // Datos del cliente
        String nombre = JOptionPane.showInputDialog("Nombre del cliente:");
        if (nombre == null || nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nombre inválido.");
            return;
        }

        String id = JOptionPane.showInputDialog("Cédula / Identificación:");
        if (id == null || id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Identificación inválida.");
            return;
        }

        int edad;
        try {
            String inputEdad = JOptionPane.showInputDialog("Edad:");
            if (inputEdad == null) return;
            edad = Integer.parseInt(inputEdad);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Edad inválida.");
            return;
        }

        // Ingresar moneda
        String monedaCuenta = null;
        while (monedaCuenta == null) {
            String monedaInput = JOptionPane.showInputDialog(
                "Moneda de cuenta:\n1. Colones\n2. Dólares");

            if (monedaInput == null) return;

            switch (monedaInput.trim()) {
                case "1":
                    monedaCuenta = "Colones";
                    break;
                case "2":
                    monedaCuenta = "Dolares";
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Opción inválida.");
                    break;
            }
        }

        // Seleccion del tipo de bus
        TipoBus tipo = null;
        while (tipo == null) {
            String tipoInput = JOptionPane.showInputDialog(
                "Tipo de tiquete:\n 1. Regular \n"
                + " 2. Preferencial\n 3. Directo");

            if (tipoInput == null) return;

            switch (tipoInput) {
                case "1":
                    tipo = TipoBus.Regular;
                    break;
                case "2":
                    tipo = TipoBus.Preferencial;
                    break;
                case "3":
                    tipo = TipoBus.Directo;
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Opción inválida.");
                    break;
            }
        }

        Tickets ticket = new Tickets(nombre, id, edad, monedaCuenta, tipo);

        // Crear tiquete y agregar a la cola del tipo de bus seleccionado
        Bus busAsignado = null;
        try {
            if (tipo == TipoBus.Regular) {
                busAsignado = colaBuses.buscarBusMenorCarga();
            } else {
                Bus actual = colaBuses.front();
                while (actual != null) {
                    if (actual.getTipoBus() == tipo) {
                        busAsignado = actual;
                        break;
                    }
                    actual = actual.getSiguiente();
                }
            }
            if (busAsignado == null) {
                JOptionPane.showMessageDialog(null,
                    "No hay buses disponibles del tipo seleccionado con asientos libres.");
                return;
            }
            if (busAsignado.getAsientosDisponibles() <= 0) {
                JOptionPane.showMessageDialog(null,
                    "El bus " + busAsignado.getIdBus() + " (" + busAsignado.getTipoBus()
                    + ") no tiene asientos disponibles.");
                return;
            }

            busAsignado.getColaTiquetes().encolar(ticket);
            busAsignado.setAsientosReservados(busAsignado.getAsientosReservados() + 1);
            colasManager.guardarColas(colaBuses);

            JOptionPane.showMessageDialog(null,
                "Tiquete creado exitosamente.\nAsignado al bus ID: "
                        + busAsignado.getIdBus()
                        + "\n\nPara atender el tiquete, vaya al Módulo Atención.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    /**
     * Muestra todos los tiquetes en espera agrupados por bus,
     * recorriendo la cola de cada bus nodo por nodo.
     */
    public static void verTickets() {
        if (colaBuses == null || colaBuses.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay buses disponibles.");
            return;
        }

        String mensaje = "======= Tiquetes por Bus =======\n\n";
        try {
            Bus bus = colaBuses.front();
            while (bus != null) {
                mensaje += "Bus ID: " + bus.getIdBus() + "  (" + bus.getTipoBus() + ")"
                        + "  | Reservados: " + bus.getAsientosReservados()
                        + "  | Abordados: " + bus.getPasajerosAbordados()
                        + "  | Disponibles: " + bus.getAsientosDisponibles() + "\n";
                NodoTickets nodo = bus.getColaTiquetes().getFrente();
                if (nodo == null) {
                    mensaje += "  Sin tiquetes en espera.\n";
                } else {
                    int num = 1;
                    while (nodo != null) {
                        Tickets t = nodo.getTicket();
                        mensaje += "  #" + num + " - " + t.getNombre()
                                + " | ID: " + t.getId()
                                + " | " + t.getMonedaCuenta() + "\n";
                        nodo = nodo.getSiguiente();
                        num++;
                    }
                }
                mensaje += "\n";
                bus = bus.getSiguiente();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al listar tiquetes: " + e.getMessage());
            return;
        }

        JOptionPane.showMessageDialog(null, mensaje);
    }
}
