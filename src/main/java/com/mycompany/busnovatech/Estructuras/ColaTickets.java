/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Estructuras;

import com.mycompany.busnovatech.Modelos.Tickets;

/**
 * Cola general de tiquetes del sistema (primer avance).
 *
 * Implementada como lista enlazada usando NodoTickets.
 * No usa estructuras de java.util.
 *
 * @author Admin_User
 */
public class ColaTickets {
    private NodoTickets frente;
    private NodoTickets fin;

    /**
     * Constructor que inicializa la cola vacía.
     */
    public ColaTickets() {
        this.frente = null;
        this.fin = null;
    }

    /**
     * Agrega un tiquete al final de la cola.
     *
     * @param dato El tiquete a encolar
     */
    public void encolar(Tickets dato) {
        NodoTickets nuevo = new NodoTickets(dato);
        if (fin != null) {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        if (frente == null) {
            frente = nuevo;
        }
    }
    
    /**
     * Retira y retorna el tiquete del frente de la cola.
     *
     * @return El tiquete en el frente
     * @throws Exception Si la cola está vacía
     */
    public Tickets desencolar() throws Exception {
        if (frente == null) throw new Exception("La cola esta vacia");
        Tickets dato = frente.getTicket();
        frente = frente.getSiguiente();
        if (frente == null) fin = null;
        return dato;
    }

    /**
     * Retorna el tiquete del frente sin retirarlo.
     *
     * @return El tiquete en el frente
     * @throws Exception Si la cola está vacía
     */
    public Tickets frente() throws Exception {
        if (frente == null) throw new Exception("La cola esta vacia");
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
}
