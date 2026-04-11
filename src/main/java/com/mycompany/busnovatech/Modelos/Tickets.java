package com.mycompany.busnovatech.Modelos;

import com.mycompany.busnovatech.Buses.TipoBus;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa un tiquete de abordaje para un bus en el sistema BusNovaTech.
 *
 * Cada tiquete contiene la información del cliente y del servicio solicitado.
 * La hora de compra se asigna automáticamente al momento de crear el tiquete.
 * La hora de abordaje permanece en -1 hasta que el inspector atiende al cliente.
 */
public class Tickets {

    private String nombre;
    private String id;
    private int edad;
    private String monedaCuenta;
    private String horaCompra;
    private String horaAbordaje;
    private String estado;
    /**
     * Tipo de servicio solicitado.
     * Valores posibles: VIP, Regular, Carga, Ejecutivo.
     * Por defecto: NA (se asigna al abordar).
     */
    private TipoServicio servicio;

    /**
     * Tipo de bus asignado al tiquete.
     * Preferencial, Directo o Regular.
     */
    private TipoBus tipoBus;

    /**
     * Constructor principal. La hora de compra se asigna automáticamente del sistema.
     *
     * @param nombre       Nombre del cliente
     * @param id           Cédula o identificación del cliente
     * @param edad         Edad del cliente
     * @param monedaCuenta "dolares" o "colones"
     * @param tipoBus      Tipo de bus: Preferencial, Directo o Regular
     */
    public Tickets(String nombre, String id, int edad, String monedaCuenta, TipoBus tipoBus) {
        this.nombre = nombre;
        this.estado = "pendiente";
        this.id = id;
        this.edad = edad;
        this.monedaCuenta = monedaCuenta;
        this.tipoBus = tipoBus;
        this.horaCompra = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        this.horaAbordaje = "Pendiente";
        this.servicio = TipoServicio.NA;
    }

    // ──────────────── Getters y Setters ────────────────

    /**
     * @return Nombre del cliente
     */
    public String getNombre() {
        return nombre;
    }
    /**
     * @param nombre Nombre del cliente
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @return Cédula o identificación del cliente
     */
    public String getId() {
        return id;
    }
    /**
     * @param id Cédula o identificación del cliente
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return Edad del cliente
     */
    public int getEdad() {
        return edad;
    }
    /**
     * @param edad Edad del cliente
     */
    public void setEdad(int edad) {
        this.edad = edad;
    }

    /**
     * @return Moneda de la cuenta: "dolares" o "colones"
     */
    public String getMonedaCuenta() {
        return monedaCuenta;
    }
    /**
     * @param monedaCuenta Moneda de la cuenta: "dolares" o "colones"
     */
    public void setMonedaCuenta(String monedaCuenta) {
        this.monedaCuenta = monedaCuenta;
    }

    /**
     * @return Hora en que se generó el tiquete (asignada automáticamente)
     */
    public String getHoraCompra() {
        return horaCompra;
    }
    /**
     * Asigna la hora de compra. Solo debe usarse para deserialización JSON.
     *
     * @param horaCompra Hora de compra en formato de texto
     */
    public void setHoraCompra(String horaCompra) {
        this.horaCompra = horaCompra;
    }

    /**
     * Retorna la hora de abordaje asignada por el inspector.
     *
     * @return Hora de abordaje en formato HH:mm:ss, o "Pendiente" si aún no fue atendido
     */
    public String getHoraAbordaje() {
        return horaAbordaje;
    }
    /**
     * Asigna la hora de abordaje cuando el inspector atiende al cliente.
     *
     * @param horaAbordaje Hora de abordaje en formato HH:mm:ss
     */
    public void setHoraAbordaje(String horaAbordaje) {
        this.horaAbordaje = horaAbordaje;
    }

    /**
     * @return Tipo de servicio del tiquete (VIP, Regular, Carga, Ejecutivo, NA)
     */
    public TipoServicio getServicio() {
        return servicio;
    }
    /**
     * Asigna el tipo de servicio al momento de abordar.
     *
     * @param servicio Tipo de servicio: VIP, Regular, Carga, Ejecutivo o NA
     */
    public void setServicio(TipoServicio servicio) {
        this.servicio = servicio;
    }

    /**
     * @return Tipo de bus asignado al tiquete (Preferencial, Directo, Regular)
     */
    public TipoBus getTipoBus() {
        return tipoBus;
    }
    /**
     * Asigna el tipo de bus del tiquete.
     *
     * @param tipoBus Tipo de bus: Preferencial, Directo o Regular
     */
    public void setTipoBus(TipoBus tipoBus) {
        this.tipoBus = tipoBus;
    }
    
    public String getEstado() {
        return estado;
    }

    public void iniciarProceso() {
        this.estado = "en proceso";
    }

    public void atender() {
        this.estado = "atendido";
        this.horaAbordaje = LocalTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    /**
     * Representación en texto del tiquete para mostrar al usuario.
     *
     * @return String con todos los campos del tiquete
     */
    @Override
    public String toString() {
        return "=== Tiquete ===\n"
                + "Nombre:        " + nombre + "\n"
                + "ID:            " + id + "\n"
                + "Edad:          " + edad + "\n"
                + "Moneda:        " + monedaCuenta + "\n"
                + "Hora compra:   " + horaCompra + "\n"
                + "Hora abordaje: " + horaAbordaje + "\n"
                + "Estado: " + estado + "\n"
                + "Servicio:      " + servicio + "\n"
                + "Tipo bus:      " + tipoBus;
    }
}
