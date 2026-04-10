/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Estructuras;
import com.mycompany.busnovatech.Buses.*;

/**
 *
 * @author daniel-2405
 */
public class ColaBuses {
    private Bus frente;
    private Bus ultimo;
    public ColaBuses() {
        this.frente = null;
        this.ultimo = null;
    }
    /**
     * Crea un nuevo bus y lo agrega al final de la cola.
     *
     * @param idBus    ID del bus
     * @param terminal Nombre de la terminal a la que pertenece
     * @param tipoBus  Tipo del bus (Directo, Preferencial, Regular)
     */
    public void Enqueue(int idBus, String terminal, TipoBus tipoBus){
        Bus nuevoBus = new Bus(idBus, terminal, tipoBus, 25);
        if (ultimo != null) {
            ultimo.setSiguiente(nuevoBus);
        }
        ultimo = nuevoBus;
        if (frente == null) {
            frente = nuevoBus;
        }
    }

    /**
     * Elimina y retorna el bus al frente de la cola.
     *
     * @return Bus removido del frente
     * @throws Exception Si la cola está vacía
     */
    public Bus Dequeue() throws Exception{
        if (frente == null) {
            throw new Exception("La cola esta Vacia");
        }
        Bus busEliminado = frente;
        frente = frente.getSiguiente();
        if (frente == null) {
            ultimo = null;
        }
        return busEliminado;
    }

    /**
     * Retorna el bus al frente de la cola sin removerlo.
     *
     * @return Bus al frente
     * @throws Exception Si la cola está vacía
     */
    public Bus front() throws Exception{
        if (frente == null) {
            throw new Exception("La cola esta Vacia");
        }
        return frente;
    }

    /** @return true si la cola no tiene buses */
    public boolean isEmpty(){
        return frente == null;
    }

    /**
     * Elimina el bus con el ID dado de la cola.
     * Recorre nodo por nodo sin usar java.util.
     *
     * @param idBus ID del bus a eliminar
     * @return true si se eliminó, false si no se encontró
     */
    public boolean eliminarPorId(int idBus) {
        if (frente == null) return false;

        // Caso: el bus a eliminar es el frente
        if (frente.getIdBus() == idBus) {
            frente = frente.getSiguiente();
            if (frente == null) ultimo = null;
            return true;
        }

        // Buscar en el resto de la cola
        Bus actual = frente;
        while (actual.getSiguiente() != null) {
            if (actual.getSiguiente().getIdBus() == idBus) {
                if (actual.getSiguiente() == ultimo) {
                    ultimo = actual;
                }
                actual.setSiguiente(actual.getSiguiente().getSiguiente());
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /**
     * Busca y retorna el bus Regular con menor carga que aún tenga asientos disponibles.
     *
     * Descarta buses llenos (asientosDisponibles <= 0) y entre los restantes
     * elige el que tenga menos tiquetes en cola. Retorna null si todos los
     * buses Regular están llenos o no existen.
     *
     * @return Bus Regular con menor carga y espacio disponible, o null si no hay ninguno
     * @throws Exception si la cola de buses está vacía
     */
    public Bus buscarBusMenorCarga() throws Exception {
        if (frente == null) {
            throw new Exception("No hay buses disponibles");
        }
        Bus actual = frente;
        Bus mejor = null;
        while (actual != null) {
            if (actual.getTipoBus() == TipoBus.Regular && actual.getAsientosDisponibles() > 0) {
                if (mejor == null) {
                    mejor = actual;
                } else {
                    if (actual.getColaTiquetes().getTamanio() < mejor.getColaTiquetes().getTamanio()) {
                        mejor = actual;
                    }
                }
            }
            actual = actual.getSiguiente();
        }
        return mejor;
    }
}
