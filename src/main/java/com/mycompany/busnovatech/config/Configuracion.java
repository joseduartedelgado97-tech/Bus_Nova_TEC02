/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech.config;

import com.mycompany.busnovatech.Estructuras.*;
import com.mycompany.busnovatech.Terminales.TerminalDeBuses;

/**
 * Modelo de configuración del sistema. Contiene la referencia a la terminal
 * de buses activa. Se serializa y deserializa desde config.json.
 *
 * @author daniel-2405
 */
public class Configuracion {
    private TerminalDeBuses terminalBuses;

    /** @return Terminal de buses configurada en el sistema */
    public TerminalDeBuses getTerminalBuses() {
        return terminalBuses;
    }

    /** @param terminalBuses Terminal de buses a asignar en la configuración */
    public void setTerminalBuses(TerminalDeBuses terminalBuses) {
        this.terminalBuses = terminalBuses;
    }

    
}
