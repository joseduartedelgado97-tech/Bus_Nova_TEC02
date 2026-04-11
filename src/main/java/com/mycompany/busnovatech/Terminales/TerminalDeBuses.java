/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.Terminales;

import com.mycompany.busnovatech.Estructuras.ColaBuses;

/**
 * Representa una terminal de buses con nombre, dirección y su cola de buses asignados.
 *
 * @author daniel-2405
 */
public class TerminalDeBuses {
    private String nombreDeTerminal;
    private String direccionDeTerminal;
    private ColaBuses colaBuses;

    /** @return Nombre de la terminal */
    public String getNombreDeTerminal() {
        return nombreDeTerminal;
    }

    /** @param nombreDeTerminal Nombre de la terminal */
    public void setNombreDeTerminal(String nombreDeTerminal) {
        this.nombreDeTerminal = nombreDeTerminal;
    }

    /** @return Dirección física de la terminal */
    public String getDireccionDeTerminal() {
        return direccionDeTerminal;
    }

    /** @param direccionDeTerminal Dirección física de la terminal */
    public void setDireccionDeTerminal(String direccionDeTerminal) {
        this.direccionDeTerminal = direccionDeTerminal;
    }

    /** @return Cola de buses asignados a esta terminal */
    public ColaBuses getColaBuses() {
        return colaBuses;
    }

    /** @param colaBuses Cola de buses a asignar a esta terminal */
    public void setColaBuses(ColaBuses colaBuses) {
        this.colaBuses = colaBuses;
    }
}
