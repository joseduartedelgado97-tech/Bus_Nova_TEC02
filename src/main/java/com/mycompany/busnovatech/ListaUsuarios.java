/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech;

/**
 *
 * @author Mario
 */
public class ListaUsuarios {

    NodoUsuario cabeza;

    public ListaUsuarios() {
        cabeza = null;
    }

    /**
     * Agrega un usuario al final de la lista.
     *
     * @param usuario Usuario a agregar
     */
    public void agregarUsuario(Usuario usuario) {

        NodoUsuario nuevo = new NodoUsuario(usuario);

        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            NodoUsuario actual = cabeza;

            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }

            actual.siguiente = nuevo;
        }
    }

    /**
     * Busca un usuario por nombre recorriendo la lista.
     *
     * @param nombre Nombre del usuario a buscar
     * @return El Usuario encontrado, o null si no existe
     */
    public Usuario buscarUsuario(String nombre) {

        NodoUsuario actual = cabeza;

        while (actual != null) {

            if (actual.dato.getNombreUsuario().equals(nombre)) {
                return actual.dato;
            }

            actual = actual.siguiente;
        }

        return null;
    }

    /** Retorna el primer nodo de la lista para permitir recorrido externo. */
    public NodoUsuario getCabeza() {
        return cabeza;
    }
}
