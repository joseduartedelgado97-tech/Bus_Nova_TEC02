package com.mycompany.busnovatech.config;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mycompany.busnovatech.Buses.Bus;
import com.mycompany.busnovatech.Estructuras.ColaBuses;
import com.mycompany.busnovatech.Estructuras.NodoTickets;
import com.mycompany.busnovatech.Modelos.Tickets;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/**
 * Maneja la persistencia de las colas de tiquetes y el historial de atendidos.
 *
 * Archivos que gestiona:
 *   - data/colas.json     : estado actual de las colas por bus (tiquetes pendientes)
 *   - data/atendidos.json : historial de todos los tiquetes ya atendidos
 *
 * No usa estructuras de java.util. Recorre los nodos directamente.
 *
 * @author Daniel Barrientos
 */
public class ColasManager {

    private static final String RUTA_COLAS = "data/colas.json";
    private static final String RUTA_ATENDIDOS = "data/atendidos.json";
    private static final Gson gson = new Gson();

    // ──────────────────────────────────────────────────
    //  COLAS.JSON — tiquetes pendientes por bus
    // ──────────────────────────────────────────────────

    /**
     * Guarda el estado actual de las colas de todos los buses en colas.json.
     *
     * Recorre la lista de buses nodo por nodo (sin java.util) y por cada bus
     * recorre su cola de tiquetes para armar el JSON.
     *
     * Debe llamarse cada vez que se crea un tiquete nuevo.
     *
     * @param colaBuses La cola de buses con sus respectivas colas de tiquetes
     */
    public void guardarColas(ColaBuses colaBuses) {
        try {
            JsonArray arregloBuses = new JsonArray();

            // Recorrer la lista de buses nodo por nodo
            Bus busActual;
            try { busActual = colaBuses.front(); } catch (Exception e) { return; }
            while (busActual != null) {

                JsonObject objBus = new JsonObject();
                objBus.addProperty("idBus", busActual.getIdBus());
                objBus.addProperty("tipoBus", String.valueOf(busActual.getTipoBus()));
                objBus.addProperty("pasajerosAbordados", busActual.getPasajerosAbordados());

                // Recorrer la cola de tiquetes de este bus nodo por nodo
                JsonArray arregloTiquetes = new JsonArray();
                NodoTickets nodo = busActual.getColaTiquetes().getFrente();
                while (nodo != null) {
                    JsonElement tiqueteJson = gson.toJsonTree(nodo.getTicket());
                    arregloTiquetes.add(tiqueteJson);
                    nodo = nodo.getSiguiente();
                }

                objBus.add("tiquetes", arregloTiquetes);
                arregloBuses.add(objBus);

                busActual = busActual.getSiguiente();
            }

            escribirArchivo(RUTA_COLAS, arregloBuses.toString());

        } catch (Exception e) {
            System.out.println("Error al guardar colas.json: " + e.getMessage());
        }
    }

    /**
     * Carga los tiquetes pendientes desde colas.json y los restaura en cada bus.
     *
     * Si el archivo no existe, no hace nada (las colas quedan vacías).
     * Debe llamarse en Main al iniciar el sistema, después de cargar la configuración.
     *
     * @param colaBuses La cola de buses donde se restaurarán los tiquetes
     */
    public void cargarColas(ColaBuses colaBuses) {
        File archivo = new File(RUTA_COLAS);
        if (!archivo.exists()) {
            return;
        }

        try (FileReader reader = new FileReader(archivo)) {

            JsonArray arregloBuses = gson.fromJson(reader, JsonArray.class);
            if (arregloBuses == null) return;

            // Para cada entrada del JSON buscar el bus correspondiente y encolarlo
            for (int i = 0; i < arregloBuses.size(); i++) {
                try {
                    JsonObject objBus = arregloBuses.get(i).getAsJsonObject();
                    if (!objBus.has("idBus") || objBus.get("idBus").isJsonNull()) continue;
                    int idBus = objBus.get("idBus").getAsInt();

                    // Buscar el bus en la cola por su ID (recorrido nodo por nodo)
                    Bus bus = buscarBusPorId(colaBuses, idBus);
                    if (bus == null) continue;

                    // Restaurar pasajeros abordados persistidos
                    if (objBus.has("pasajerosAbordados") && !objBus.get("pasajerosAbordados").isJsonNull()) {
                        bus.setPasajerosAbordados(objBus.get("pasajerosAbordados").getAsInt());
                    }

                    JsonArray arregloTiquetes = objBus.getAsJsonArray("tiquetes");
                    if (arregloTiquetes == null) continue;

                    for (int j = 0; j < arregloTiquetes.size(); j++) {
                        try {
                            Tickets ticket = gson.fromJson(arregloTiquetes.get(j), Tickets.class);
                            if (ticket != null) {
                                bus.getColaTiquetes().encolar(ticket);
                            }
                        } catch (Exception e) {
                            System.out.println("Error al cargar tiquete " + j + " del bus " + idBus + ": " + e.getMessage());
                        }
                    }

                    // Recalcular asientos reservados desde el tamaño actual de la cola
                    bus.setAsientosReservados(bus.getColaTiquetes().getTamanio());
                } catch (Exception e) {
                    System.out.println("Error al cargar bus " + i + " desde colas.json: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.out.println("Error al cargar colas.json: " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────
    //  ATENDIDOS.JSON — historial de tiquetes atendidos
    // ──────────────────────────────────────────────────

    /**
     * Agrega un tiquete atendido al historial en atendidos.json.
     *
     * Lee el JSON existente, agrega el nuevo registro y lo guarda.
     * Si el archivo no existe, lo crea con el primer tiquete.
     *
     * Debe llamarse desde el módulo de atención (John) al marcar un tiquete como atendido.
     *
     * @param ticket   El tiquete que fue atendido
     * @param idBus    ID del bus en que abordó el cliente
     * @param terminal Nombre de la terminal donde se compró el tiquete
     */
    public void guardarAtendido(Tickets ticket, int idBus, String terminal) {
        try {
            JsonArray historial = cargarArregloAtendidos();

            JsonObject registro = gson.toJsonTree(ticket).getAsJsonObject();
            registro.addProperty("idBus", idBus);
            registro.addProperty("terminal", terminal);

            historial.add(registro);

            escribirArchivo(RUTA_ATENDIDOS, historial.toString());

        } catch (Exception e) {
            System.out.println("Error al guardar en atendidos.json: " + e.getMessage());
        }
    }

    /**
     * Carga y retorna el historial completo de tiquetes atendidos desde atendidos.json.
     *
     * Retorna un JsonArray vacío si el archivo no existe o está vacío.
     * Usado por la opción de menú "Ver tiquetes atendidos".
     *
     * @return JsonArray con todos los registros de tiquetes atendidos
     */
    public JsonArray cargarAtendidos() {
        return cargarArregloAtendidos();
    }

    // ──────────────────────────────────────────────────
    //  Métodos privados de apoyo
    // ──────────────────────────────────────────────────

    /**
     * Lee atendidos.json y retorna su contenido como JsonArray.
     * Si no existe o está vacío, retorna un JsonArray vacío.
     */
    private JsonArray cargarArregloAtendidos() {
        File archivo = new File(RUTA_ATENDIDOS);
        if (!archivo.exists()) {
            return new JsonArray();
        }
        try (FileReader reader = new FileReader(archivo)) {
            JsonArray arreglo = gson.fromJson(reader, JsonArray.class);
            return arreglo != null ? arreglo : new JsonArray();
        } catch (Exception e) {
            System.out.println("Error al leer atendidos.json: " + e.getMessage());
            return new JsonArray();
        }
    }

    /**
     * Recorre la cola de buses nodo por nodo buscando el bus con el ID dado.
     *
     * @param colaBuses Cola de buses donde buscar
     * @param idBus     ID del bus buscado
     * @return El Bus encontrado, o null si no existe
     */
    private Bus buscarBusPorId(ColaBuses colaBuses, int idBus) {
        try {
            Bus actual = colaBuses.front();
            while (actual != null) {
                if (actual.getIdBus() == idBus) {
                    return actual;
                }
                actual = actual.getSiguiente();
            }
        } catch (Exception e) {
            // Cola vacía, no hay buses que recorrer
        }
        return null;
    }

    /**
     * Escribe contenido de texto en un archivo, creando la carpeta si no existe.
     *
     * @param ruta      Ruta del archivo a escribir
     * @param contenido Texto a escribir en el archivo
     * @throws Exception Si ocurre un error de escritura
     */
    private void escribirArchivo(String ruta, String contenido) throws Exception {
        File archivo = new File(ruta);
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write(contenido);
        }
    }
}
