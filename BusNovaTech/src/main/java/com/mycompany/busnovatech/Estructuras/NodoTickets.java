package com.mycompany.busnovatech.Estructuras;

import com.mycompany.busnovatech.Modelos.Tickets;

/**
 * Nodo de la cola de tiquetes de cada bus.
 *
 * Cada nodo guarda un tiquete y un puntero al siguiente nodo,
 * formando la lista enlazada interna de la cola de prioridad.
 *
 * @author Daniel Barrientos
 */
public class NodoTickets {
    private Tickets ticket;
    private NodoTickets siguiente;

    /**
     * Constructor que crea un nodo con el tiquete dado.
     * El puntero siguiente queda en null por defecto.
     *
     * @param ticket El tiquete a almacenar en este nodo
     */
    public NodoTickets(Tickets ticket) {
        this.ticket = ticket;
        this.siguiente = null;
    }

    /**
     * @return El tiquete almacenado en este nodo
     */
    public Tickets getTicket() {
        return ticket;
    }

    /**
     * @param ticket El tiquete a almacenar en este nodo
     */
    public void setTicket(Tickets ticket) {
        this.ticket = ticket;
    }

    /**
     * @return El siguiente nodo en la cola, o null si es el último
     */
    public NodoTickets getSiguiente() {
        return siguiente;
    }

    /**
     * @param siguiente El nodo que sigue a este en la cola
     */
    public void setSiguiente(NodoTickets siguiente) {
        this.siguiente = siguiente;
    }
}
