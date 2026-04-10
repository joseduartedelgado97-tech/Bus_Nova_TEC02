/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.busnovatech;

/**
 * Representa un usuario del sistema con nombre y contraseña.
 * Los datos se persisten en usuarios.json mediante ManagerUsuarios.
 *
 * @author Mario
 */
public class Usuario {

    private String nombreUsuario;
    private String contrasena;


    /** Constructor vacío requerido para deserialización JSON con Gson. */
    public Usuario() {
    }

    /**
     * Crea un usuario con nombre y contraseña.
     *
     * @param nombreUsuario Nombre de usuario
     * @param contrasena    Contraseña del usuario
     */
    public Usuario(String nombreUsuario, String contrasena) {
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
    }

    /** @return Nombre de usuario */
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    /** @return Contraseña almacenada */
    public String getContrasena() {
        return contrasena;
    }

    /**
     * Compara la contraseña ingresada con la almacenada.
     *
     * @param contrasenaIngresada Contraseña a validar
     * @return true si coinciden, false si no
     */
    public boolean validarContrasena(String contrasenaIngresada) {
        return this.contrasena.equals(contrasenaIngresada);
    }
}