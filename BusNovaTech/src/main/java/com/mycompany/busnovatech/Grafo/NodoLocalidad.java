/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Grafo;

/**
 *
 * @author duart
 */
public class NodoLocalidad {
    String nombre;
    Conexion conexiones;
    NodoLocalidad siguiente;

    public NodoLocalidad(String nombre) {
        this.nombre = nombre;
        this.conexiones = null;
        this.siguiente = null;
    }
}
