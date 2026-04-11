/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Buses;

import com.mycompany.busnovatech.Estructuras.ColaTiquetes;
import com.mycompany.busnovatech.Modelos.Tickets;

/**
 * Representa un bus del sistema BusNovaTech.
 *
 * Cada bus tiene su propia cola de tiquetes (ColaTiquetes) y un inspector
 * cuyo estado (ocupado/libre) determina si puede atender al siguiente cliente.
 */
public class Bus {
    private int idBus;
    private String terminal;
    private TipoBus tipoBus;
    private Bus siguiente;
    private int capacidad;

    /** Cola de tiquetes de los clientes en espera de abordar este bus */
    private ColaTiquetes colaTiquetes;

    /**
     * Indica si el inspector del bus está atendiendo a alguien.
     * true = ocupado, false = disponible para el siguiente tiquete.
     */
    private boolean inspectorOcupado;

    /**
     * Tiquete que está siendo atendido actualmente por el inspector.
     * Es null cuando el inspector está libre.
     */
    private transient Tickets ticketEnAtencion;

    /**
     * Asientos reservados por tiquetes en espera o en atención activa.
     * Aumenta al crear un tiquete, disminuye al finalizar la atención (con o sin pago).
     */
    private int asientosReservados;

    /**
     * Pasajeros que ya abordaron el bus (pagaron y fueron atendidos exitosamente).
     */
    private int pasajerosAbordados;

    /**
     * Crea un bus con su cola de tiquetes vacía e inspector libre.
     *
     * @param idBus    Identificador único del bus
     * @param terminal Nombre de la terminal a la que pertenece
     * @param tipoBus  Tipo del bus (Directo, Preferencial, Regular)
     * @param capacidad Cantidad máxima de pasajeros
     */
    public Bus(int idBus, String terminal, TipoBus tipoBus, int capacidad) {
        this.idBus = idBus;
        this.terminal = terminal;
        this.tipoBus = tipoBus;
        this.capacidad = capacidad; // Nota Mario: Añadí capacidad de la clase bus que creó
        //Jonh para evitar duplicaciones de clases pero manteniendo lo mejor de ambas.
        this.siguiente = null;
        this.colaTiquetes = new ColaTiquetes();
        this.inspectorOcupado = false;
    }
    /** @return ID del bus */
    public int getIdBus() {
        return idBus;
    }
    /** @param idBus Nuevo ID del bus */
    public void setIdBus(int idBus) {
        this.idBus = idBus;
    }
    /** @return Nombre de la terminal a la que pertenece el bus */
    public String getTerminal() {
        return terminal;
    }
    /** @param terminal Nombre de la terminal */
    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }
    /** @return Tipo del bus (Directo, Preferencial, Regular) */
    public TipoBus getTipoBus() {
        return tipoBus;
    }
    /** @param tipoBus Tipo del bus */
    public void setTipoBus(TipoBus tipoBus) {
        this.tipoBus = tipoBus;
    }
    /** @return Siguiente bus en la cola enlazada */
    public Bus getSiguiente() {
        return siguiente;
    }
    /** @param siguiente Siguiente bus en la cola enlazada */
    public void setSiguiente(Bus siguiente) {
        this.siguiente = siguiente;
    }
    /** @return Capacidad máxima de pasajeros del bus */
    public int getCapacidad() {
        return capacidad;
    }

    /** Retorna la cola de tiquetes de este bus */
    public ColaTiquetes getColaTiquetes() {
        return colaTiquetes;
    }

    /** Asigna la cola de tiquetes (usado al cargar desde colas.json) */
    public void setColaTiquetes(ColaTiquetes colaTiquetes) {
        this.colaTiquetes = colaTiquetes;
    }

    /** Retorna true si el inspector está ocupado atendiendo a alguien */
    public boolean isInspectorOcupado() {
        return inspectorOcupado;
    }

    /** Marca al inspector como ocupado o libre */
    public void setInspectorOcupado(boolean inspectorOcupado) {
        this.inspectorOcupado = inspectorOcupado;
    }

    /** @return Tiquete actualmente en atención, o null si el inspector está libre */
    public Tickets getTicketEnAtencion() {
        return ticketEnAtencion;
    }

    /** Asigna el tiquete que está siendo atendido por el inspector */
    public void setTicketEnAtencion(Tickets ticketEnAtencion) {
        this.ticketEnAtencion = ticketEnAtencion;
    }

    /** @return Asientos reservados por tiquetes en espera o en atención activa */
    public int getAsientosReservados() {
        return asientosReservados;
    }

    /** @param asientosReservados Nuevo valor de asientos reservados */
    public void setAsientosReservados(int asientosReservados) {
        this.asientosReservados = asientosReservados;
    }

    /** @return Cantidad de pasajeros que ya abordaron y pagaron */
    public int getPasajerosAbordados() {
        return pasajerosAbordados;
    }

    /** @param pasajerosAbordados Nuevo conteo de pasajeros abordados */
    public void setPasajerosAbordados(int pasajerosAbordados) {
        this.pasajerosAbordados = pasajerosAbordados;
    }

    /** @return Asientos disponibles restantes (capacidad - reservados - abordados) */
    public int getAsientosDisponibles() {
        return capacidad - asientosReservados - pasajerosAbordados;
    }

    /** @return Representación en texto del bus con sus datos principales */
    @Override
    public String toString() {
        return "Bus [idBus=" + idBus + ", terminal=" + terminal + ", tipoBus=" + tipoBus + ", capacidad=" + capacidad + "]";
    }
    
}

