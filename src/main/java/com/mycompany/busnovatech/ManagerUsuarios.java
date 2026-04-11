package com.mycompany.busnovatech;

import com.google.gson.Gson;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/**
 * Maneja la persistencia de usuarios en JSON
 * sin usar ArrayList ni List.
 */
public class ManagerUsuarios {

    private static final String RUTA = "data/usuarios.json";
    private static final Gson gson = new Gson();

    /**
     * Serializa la lista enlazada de usuarios a usuarios.json recorriendo nodo por nodo.
     *
     * @param lista Lista de usuarios a guardar
     * @throws Exception Si ocurre un error de escritura
     */
    public void guardarUsuarios(ListaUsuarios lista) throws Exception {

        File file = new File(RUTA);
        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (FileWriter writer = new FileWriter(file)) {

            writer.write("[");

            NodoUsuario actual = lista.getCabeza();
            boolean primero = true;

            while (actual != null) {

                if (!primero) {
                    writer.write(",");
                }

                writer.write(gson.toJson(actual.dato));

                primero = false;
                actual = actual.siguiente;
            }

            writer.write("]");
        }
    }

    /**
     * Carga los usuarios desde usuarios.json y los retorna como ListaUsuarios.
     * Si el archivo no existe retorna una lista vacía.
     *
     * @return ListaUsuarios con los usuarios persistidos
     */
    public ListaUsuarios cargarUsuarios() {

        ListaUsuarios lista = new ListaUsuarios();

        try (FileReader reader = new FileReader(RUTA)) {

            Usuario[] usuarios = gson.fromJson(reader, Usuario[].class);

            if (usuarios != null) {
                for (int i = 0; i < usuarios.length; i++) {
                    lista.agregarUsuario(usuarios[i]);
                }
            }

        } catch (Exception e) {
            // Si no existe archivo, retorna lista vacía
        }

        return lista;
    }
}