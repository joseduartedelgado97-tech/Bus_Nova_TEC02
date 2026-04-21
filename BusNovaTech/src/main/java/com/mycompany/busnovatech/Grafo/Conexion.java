/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Grafo;

/**
 *
 * @author duart
 */
public class Conexion {
    String destino;
    int peso;
    Conexion siguiente;

    public Conexion(String destino, int peso) {
        this.destino = destino;
        this.peso = peso;
        this.siguiente = null;
    }
}