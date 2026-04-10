package com.mycompany.busnovatech.Modelos;

/**
 * Tipos de servicio disponibles para un tiquete de BusNovaTech.
 *
 * - VIP:      Paga $100 adicionales, con derecho a comer y beber.
 * - Regular:  Cobro normal de $20.
 * - Carga:    Paga $20 más $10 por cada libra de carga.
 * - Ejecutivo: Paga $1000 adicionales, con derecho a manejar el bus.
 * - NA:       Valor por defecto al crear el tiquete, se asigna al abordar.
 */
public enum TipoServicio {
    VIP,
    Regular,
    Carga,
    Ejecutivo,
    NA
}
