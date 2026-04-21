/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mycompany.busnovatech.BCCR.ServicioBCCR;
import com.mycompany.busnovatech.Buses.Bus;
import com.mycompany.busnovatech.Estructuras.ColaBuses;
import com.mycompany.busnovatech.Modelos.TipoServicio;
import com.mycompany.busnovatech.Modelos.Tickets;
import com.mycompany.busnovatech.config.ColasManager;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;

/**
 * Gestiona la atención y abordaje de clientes en los buses del sistema BusNovaTech.
 *
 * Esta clase se encarga de atender tiquetes en espera, procesar el pago según
 * el tipo de servicio seleccionado, registrar los tiquetes atendidos y mostrar
 * el historial de atención.
 *
 * También controla el estado del inspector de cada bus para evitar que se
 * atiendan varios clientes al mismo tiempo en el mismo bus.
 */
public class Atencion {

    /**
     * Cola principal de buses del sistema.
     */
    private ColaBuses colaBuses;

    /**
     * Administrador de colas y persistencia de datos.
     */
    private ColasManager colasManager;

    /**
     * Crea la conexion con el servicio del BCCR para obtener el tipo de cambio.
     */
    private ServicioBCCR servicioBCCR = new ServicioBCCR();

    /**
     * Constructor principal de la clase Atencion.
     *
     * @param colaBuses    Cola general de buses del sistema
     * @param colasManager Administrador encargado de guardar y cargar colas
     */
    public Atencion(ColaBuses colaBuses, ColasManager colasManager) {
        this.colaBuses = colaBuses;
        this.colasManager = colasManager;
    }

    /**
     * Inicia la atención manual de un tiquete: desencola al siguiente cliente
     * y marca al inspector como ocupado. El proceso de pago se realiza después
     * mediante finalizarAtencion().
     *
     * @param bus Bus cuyo inspector iniciará la atención
     * @throws Exception Si el bus es nulo, el inspector ya está ocupado o no hay tiquetes
     */
    public void atenderTicketManual(Bus bus) throws Exception {
    iniciarAtencion(bus);
    }
    
    public void iniciarAtencion(Bus bus) throws Exception {
        if (bus == null) {
            throw new Exception("Bus invalido.");
        }

        if (bus.isInspectorOcupado()) {
            throw new Exception("El inspector de este bus ya esta ocupado atendiendo a: "
                    + bus.getTicketEnAtencion().getNombre());
        }

        if (bus.getColaTiquetes().estaVacia()) {
            throw new Exception("Este bus no tiene tiquetes en espera.");
        }

        Tickets ticket = bus.getColaTiquetes().desencolar();
        ticket.iniciarProceso();
        bus.setInspectorOcupado(true);
        bus.setTicketEnAtencion(ticket);
        colasManager.guardarColas(colaBuses);

        JOptionPane.showMessageDialog(null,
                "Inspector OCUPADO. Atendiendo a:\n"
                + "  Cliente : " + ticket.getNombre() + "\n"
                + "  ID      : " + ticket.getId() + "\n"
                + "  Bus     : " + bus.getIdBus() + " (" + bus.getTipoBus() + ")\n\n"
                + "Use 'Finalizar atencion' para procesar el pago.");
    }

    /**
     * Finaliza la atención del tiquete en curso: procesa el pago, registra el
     * tiquete como atendido y libera al inspector.
     *
     * Si el proceso se interrumpe, el tiquete regresa al frente de la cola.
     *
     * @param bus Bus cuyo inspector finalizará la atención
     * @throws Exception Si el bus es nulo o el inspector no está atendiendo a nadie
     */
    public void finalizarAtencion(Bus bus) throws Exception {
        if (bus == null) {
            throw new Exception("Bus invalido.");
        }

        if (!bus.isInspectorOcupado()) {
            throw new Exception("El inspector de este bus no esta atendiendo a nadie.");
        }

        Tickets ticket = bus.getTicketEnAtencion();
        if (ticket == null) {
            throw new Exception("No hay tiquete en atencion para este bus.");
        }
        
        if (!ticket.getEstado().equals("en proceso")) {
            JOptionPane.showMessageDialog(null, "El ticket no esta en proceso.");
            return;
        }
        
        try {
            
            ticket.atender();
            boolean pagoRealizado = procesarPago(ticket);

            // El asiento reservado se libera siempre (pagó o no)
            bus.setAsientosReservados(bus.getAsientosReservados() - 1);

            if (pagoRealizado) {
                bus.setPasajerosAbordados(bus.getPasajerosAbordados() + 1);
                marcarComoAtendido(ticket, bus);
            } else {
                JOptionPane.showMessageDialog(null,
                        "El cliente no pago. El tiquete fue removido de la cola.");
            }

            colasManager.guardarColas(colaBuses);
            bus.setInspectorOcupado(false);
            bus.setTicketEnAtencion(null);

        } catch (Exception e) {
            // Si el proceso se interrumpió, devolver el tiquete a la cola y restaurar reserva
            bus.getColaTiquetes().encolar(ticket);
            bus.setInspectorOcupado(false);
            bus.setTicketEnAtencion(null);
            colasManager.guardarColas(colaBuses);
            JOptionPane.showMessageDialog(null,
                    "Proceso interrumpido: " + e.getMessage()
                    + "\nEl tiquete fue devuelto a la cola.");
        }
    }

    /**
     * Procesa el pago de un tiquete según el servicio seleccionado.
     *
     * Solicita al usuario el tipo de servicio, calcula el monto correspondiente
     * y pregunta si el cliente desea pagar o no.
     *
     * Para el servicio de carga, también solicita la cantidad de libras.
     *
     * @param ticket Tiquete al que se le procesará el pago
     * @return true si el cliente paga, false si decide no pagar
     * @throws Exception Si el tiquete es nulo, los datos ingresados son inválidos
     *                   o el pago no se confirma correctamente
     */
    private boolean procesarPago(Tickets ticket) throws Exception {
        if (ticket == null) {
            throw new Exception("El tiquete es nulo.");
        }

        String opcionServicio = JOptionPane.showInputDialog(
                "Seleccione el tipo de servicio:\n"
                + "1. VIP\n"
                + "2. Regular\n"
                + "3. Carga\n"
                + "4. Ejecutivo"
        );

        if (opcionServicio == null) {
            throw new Exception("No se selecciono un tipo de servicio.");
        }

        int servicio;
        try {
            servicio = Integer.parseInt(opcionServicio);
        } catch (NumberFormatException e) {
            throw new Exception("La opcion del servicio debe ser numerica.");
        }

        TipoServicio servicioDeseado;
        double libras = 0;

        switch (servicio) {
            case 1:
                servicioDeseado = TipoServicio.VIP;
                break;

            case 2:
                servicioDeseado = TipoServicio.Regular;
                break;

            case 3:
                servicioDeseado = TipoServicio.Carga;

                String cantidadLibras = JOptionPane.showInputDialog("Ingrese la cantidad de libras:");
                if (cantidadLibras == null) {
                    throw new Exception("No se ingreso la cantidad de libras.");
                }

                try {
                    libras = Double.parseDouble(cantidadLibras);
                } catch (NumberFormatException e) {
                    throw new Exception("La cantidad de libras no es valida.");
                }

                if (libras < 0) {
                    throw new Exception("La cantidad de libras no puede ser negativa.");
                }
                break;

            case 4:
                servicioDeseado = TipoServicio.Ejecutivo;
                break;

            default:
                throw new Exception("Servicio invalido.");
        }

        ticket.setServicio(servicioDeseado);

        double montoEnDolares = calcularMonto(servicioDeseado, libras);

        double montoFinal;
        String monedaDisplay;

        if ("Colones".equalsIgnoreCase(ticket.getMonedaCuenta())) {
            double tipoCambio = servicioBCCR.obtenerTipoCambioActual();
            if (tipoCambio <= 0) {
                // Fallback si el BCCR no responde
                JOptionPane.showMessageDialog(null, 
                    "No se pudo obtener el tipo de cambio del BCCR.\nSe usará un valor por defecto (₡500).");
                tipoCambio = 500.0;
            }
            montoFinal = montoEnDolares * tipoCambio;
            monedaDisplay = String.format("₡%.2f colones (TC: ₡%.2f por $1)", montoFinal, tipoCambio);
        } else {
            montoFinal = montoEnDolares;
            monedaDisplay = String.format("$%.2f dólares", montoFinal);
        }

        String opcionPagar = JOptionPane.showInputDialog(
            "Monto a pagar: " + monedaDisplay + "\n"
            + "Moneda del cliente: " + ticket.getMonedaCuenta() + "\n"
            + "Digite 1 para pagar\n"
            + "Digite 2 para no pagar"
        );

        if (opcionPagar == null) {
            throw new Exception("No se confirmo el pago.");
        }

        int respuestaPago;
        try {
            respuestaPago = Integer.parseInt(opcionPagar);
        } catch (NumberFormatException e) {
            throw new Exception("Opcion de pago invalida. ");
        }

        switch (respuestaPago) {
            case 1:
                return true;
            case 2:
                return false;
            default:
                throw new Exception("Opcion de pago invalida.");
        }
    }

    /**
     * Calcula el monto a pagar según el tipo de servicio.
     *
     * En el caso del servicio de carga, el monto depende de la cantidad
     * de libras ingresadas.
     *
     * @param servicio Tipo de servicio seleccionado
     * @param libras   Cantidad de libras, solo usada en servicio de carga
     * @return Monto total que debe pagar el cliente
     * @throws Exception Si el servicio es nulo o no se puede calcular el monto
     */
    private double calcularMonto(TipoServicio servicio, double libras) throws Exception {
        if (servicio == null) {
            throw new Exception("El servicio es nulo.");
        }

        switch (servicio) {
            case VIP:
                return 100;
            case Regular:
                return 20;
            case Carga:
                return 20 + (10 * libras);
            case Ejecutivo:
                return 1000;
            default:
                throw new Exception("No se pudo calcular el monto.");
        }
    }

    /**
     * Registra un tiquete como atendido en el sistema.
     *
     * Guarda la información del tiquete junto con el bus y terminal donde
     * fue atendido.
     *
     * @param ticket Tiquete atendido
     * @param bus    Bus en el que fue atendido el cliente
     * @throws Exception Si el tiquete o el bus son nulos
     */
    private void marcarComoAtendido(Tickets ticket, Bus bus) throws Exception {
        if (ticket == null) {
            throw new Exception("El tiquete es nulo.");
        }

        if (bus == null) {
            throw new Exception("El bus es nulo.");
        }

        colasManager.guardarAtendido(ticket, bus.getIdBus(), bus.getTerminal());

        JOptionPane.showMessageDialog(null,
                "✔ Tiquete atendido.\n"
                + "Cliente: " + ticket.getNombre() + "\n"
                + "Servicio: " + ticket.getServicio() + "\n"
                + "Bus ID: " + bus.getIdBus() + " (" + bus.getTipoBus() + ")\n"
                + "Terminal: " + bus.getTerminal());
    }

    /**
     * Muestra todos los tiquetes atendidos registrados en el sistema.
     *
     * Recorre el archivo o estructura de atendidos y genera un texto con
     * la información de cada cliente atendido.
     *
     * @return String con el listado completo de tiquetes atendidos
     * @throws Exception Si no existen tiquetes atendidos registrados
     */
    public String verAtendidos() throws Exception {
        JsonArray atendidos = colasManager.cargarAtendidos();

        if (atendidos == null || atendidos.size() == 0) {
            throw new Exception("No hay tiquetes atendidos.");
        }

        String mensajeAtendidos = "======= TIQUETES ATENDIDOS =======\n\n";

        for (int i = 0; i < atendidos.size(); i++) {
            try {
                JsonObject obj = atendidos.get(i).getAsJsonObject();

                mensajeAtendidos += "Nombre: " + obj.get("nombre").getAsString() + "\n";
                mensajeAtendidos += "ID: " + obj.get("id").getAsString() + "\n";
                mensajeAtendidos += "Edad: " + obj.get("edad").getAsInt() + "\n";
                mensajeAtendidos += "Moneda: " + obj.get("monedaCuenta").getAsString() + "\n";
                mensajeAtendidos += "Hora compra: " + obj.get("horaCompra").getAsString() + "\n";
                mensajeAtendidos += "Hora abordaje: " + obj.get("horaAbordaje").getAsString() + "\n";
                mensajeAtendidos += "Servicio: " + obj.get("servicio").getAsString() + "\n";
                mensajeAtendidos += "Tipo bus: " + obj.get("tipoBus").getAsString() + "\n";
                mensajeAtendidos += "Bus: " + obj.get("idBus").getAsInt() + "\n";
                mensajeAtendidos += "Terminal: " + obj.get("terminal").getAsString() + "\n";
            } catch (Exception e) {
                mensajeAtendidos += "[Registro " + (i + 1) + " con datos incompletos]\n";
            }
            mensajeAtendidos += "------------------------------\n";
        }

        return mensajeAtendidos;
    }

}