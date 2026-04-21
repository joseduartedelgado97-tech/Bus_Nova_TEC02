/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Grafo;

/**
 *
 * @author duart
 */
public class GrafoRutas {
    private NodoLocalidad cabeza;

    public GrafoRutas() {
        cabeza = null;
    }

    public boolean existeLocalidad(String nombre) {
        NodoLocalidad actual = cabeza;

        while (actual != null) {
            if (actual.nombre.equalsIgnoreCase(nombre)) {
                return true;
            }
            actual = actual.siguiente;
        }

        return false;
    }

    public String agregarLocalidad(String nombre) {
        if (nombre == null || nombre.equals("")) {
            return "Nombre inválido.";
        }

        if (existeLocalidad(nombre)) {
            return "La localidad ya existe.";
        }

        NodoLocalidad nuevo = new NodoLocalidad(nombre);

        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            NodoLocalidad actual = cabeza;

            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }

            actual.siguiente = nuevo;
        }

        return "Localidad agregada correctamente.";
    }

    private NodoLocalidad buscarLocalidad(String nombre) {
        NodoLocalidad actual = cabeza;

        while (actual != null) {
            if (actual.nombre.equalsIgnoreCase(nombre)) {
                return actual;
            }
            actual = actual.siguiente;
        }

        return null;
    }

    public String conectarLocalidades(String origen, String destino, int distancia) {
        NodoLocalidad nodoOrigen = buscarLocalidad(origen);
        NodoLocalidad nodoDestino = buscarLocalidad(destino);

        if (nodoOrigen == null || nodoDestino == null) {
            return "Una o ambas localidades no existen.";
        }

        if (distancia <= 0) {
            return "La distancia debe ser mayor que 0.";
        }

        Conexion nuevaConexion = new Conexion(destino, distancia);

        if (nodoOrigen.conexiones == null) {
            nodoOrigen.conexiones = nuevaConexion;
        } else {
            Conexion actual = nodoOrigen.conexiones;

            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }

            actual.siguiente = nuevaConexion;
        }

        return "Conexión agregada correctamente.";
    }

    public String mostrarGrafo() {
        if (cabeza == null) {
            return "No hay localidades registradas.";
        }

        String texto = "=== GRAFO DE RUTAS ===\n\n";
        NodoLocalidad actual = cabeza;

        while (actual != null) {
            texto += "Localidad: " + actual.nombre + "\n";

            if (actual.conexiones == null) {
                texto += "  Sin conexiones.\n";
            } else {
                Conexion conexionActual = actual.conexiones;

                while (conexionActual != null) {
                    texto += "  -> " + conexionActual.destino + " (Distancia: " + conexionActual.peso + " km)\n";
                    conexionActual = conexionActual.siguiente;
                }
            }

            texto += "\n";
            actual = actual.siguiente;
        }

        return texto;
    }
}
