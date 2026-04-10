package com.mycompany.busnovatech.Estructuras;

import com.mycompany.busnovatech.Modelos.Tickets;

/**
 * Cola de tiquetes de un bus individual.
 *
 * Implementada como lista enlazada propia usando NodoTickets.
 * Cada bus tiene su propia instancia de esta cola.
 * No usa estructuras de java.util.
 *
 * @author Daniel Barrientos
 */
public class ColaTiquetes {
    private NodoTickets frente;
    private NodoTickets ultimo;
    private int tamanio;

    /**
     * Constructor que inicializa la cola vacía.
     */
    public ColaTiquetes() {
        this.frente = null;
        this.ultimo = null;
        this.tamanio = 0;
    }

    /**
     * Agrega un tiquete al final de la cola.
     *
     * @param ticket El tiquete a encolar
     */
    public void encolar(Tickets ticket) {
        NodoTickets nuevo = new NodoTickets(ticket);
        if (ultimo != null) {
            ultimo.setSiguiente(nuevo);
        }
        ultimo = nuevo;
        if (frente == null) {
            frente = nuevo;
        }
        tamanio++;
    }

    /**
     * Retira y retorna el tiquete del frente de la cola.
     *
     * @return El tiquete en el frente
     * @throws Exception Si la cola está vacía
     */
    public Tickets desencolar() throws Exception {
        if (frente == null) {
            throw new Exception("La cola de tiquetes está vacía.");
        }
        Tickets tiquete = frente.getTicket();
        frente = frente.getSiguiente();
        if (frente == null) {
            ultimo = null;
        }
        tamanio--;
        return tiquete;
    }

    /**
     * Retorna el tiquete del frente sin retirarlo.
     *
     * @return El tiquete en el frente
     * @throws Exception Si la cola está vacía
     */
    public Tickets verFrente() throws Exception {
        if (frente == null) {
            throw new Exception("La cola de tiquetes está vacía.");
        }
        return frente.getTicket();
    }

    /**
     * Indica si la cola no tiene tiquetes.
     *
     * @return true si está vacía, false si tiene al menos uno
     */
    public boolean estaVacia() {
        return frente == null;
    }

    /**
     * Retorna la cantidad de tiquetes en la cola.
     *
     * @return Número de tiquetes en espera
     */
    public int getTamanio() {
        return tamanio;
    }

    /**
     * Retorna el nodo del frente para recorrer la cola externamente.
     * Usado para serialización JSON.
     *
     * @return NodoTickets del frente, o null si está vacía
     */
    public NodoTickets getFrente() {
        return frente;
    }
}
