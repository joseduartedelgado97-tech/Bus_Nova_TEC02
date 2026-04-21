/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Grafo;
import javax.swing.JOptionPane;

/**
 *
 * @author duart
 */
public class ModuloGrafo {
    private static GrafoRutas grafo = new GrafoRutas();

    public static void mostrarMenu() {
        int opcion = -1;

        do {
            String menu = ""
                    + "=== MODULO GRAFO / RUTAS ===\n\n"
                    + "1. Agregar localidad\n"
                    + "2. Conectar localidades\n"
                    + "3. Mostrar grafo\n"
                    + "0. Volver\n\n"
                    + "Digite una opción:";

            String entrada = JOptionPane.showInputDialog(null, menu);

            if (entrada == null) {
                opcion = 0;
            } else {
                try {
                    opcion = Integer.parseInt(entrada);
                } catch (Exception e) {
                    opcion = -1;
                }
            }

            switch (opcion) {
                case 1:
                    agregarLocalidad();
                    break;

                case 2:
                    conectarLocalidades();
                    break;

                case 3:
                    JOptionPane.showMessageDialog(null, grafo.mostrarGrafo());
                    break;

                case 0:
                    break;

                default:
                    JOptionPane.showMessageDialog(null, "Opción inválida.");
                    break;
            }

        } while (opcion != 0);
    }

    private static void agregarLocalidad() {
        String nombre = JOptionPane.showInputDialog(null, "Digite el nombre de la localidad:");

        if (nombre == null) {
            return;
        }

        JOptionPane.showMessageDialog(null, grafo.agregarLocalidad(nombre));
    }

    private static void conectarLocalidades() {
        String origen = JOptionPane.showInputDialog(null, "Digite la localidad de origen:");

        if (origen == null) {
            return;
        }

        String destino = JOptionPane.showInputDialog(null, "Digite la localidad de destino:");

        if (destino == null) {
            return;
        }

        String pesoTexto = JOptionPane.showInputDialog(null, "Digite la distancia en km:");

        if (pesoTexto == null) {
            return;
        }

        try {
            int peso = Integer.parseInt(pesoTexto);
            JOptionPane.showMessageDialog(null, grafo.conectarLocalidades(origen, destino, peso));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Peso inválido.");
        }
    }
}
