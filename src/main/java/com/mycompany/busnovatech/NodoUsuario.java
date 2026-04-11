/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech;

/**
 * Nodo de la lista enlazada de usuarios.
 * Contiene un Usuario y un puntero al siguiente nodo.
 *
 * @author Mario
 */
public class NodoUsuario {


    Usuario dato;
    NodoUsuario siguiente;
        
    
    /**
     * Crea un nodo con el usuario dado y siguiente en null.
     *
     * @param dato Usuario que almacena este nodo
     */
    public NodoUsuario(Usuario dato) {
        this.dato = dato;
        this.siguiente = null;
    }
    
}
