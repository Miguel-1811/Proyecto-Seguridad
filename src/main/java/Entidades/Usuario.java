/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;

import java.time.LocalDateTime;

/**
 *
 * @author urias
 */
public class Usuario {
    private int idUusario;
    private String usuario;
    private String correo;
    private String passwordHash;
    private Rol rol;
    private int intentosFallidos;
    private LocalDateTime bloqueo;

    public Usuario() {
    }

    public Usuario(String usuario, String correo, String passwordHash, Rol rol) {
        this.usuario = usuario;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.intentosFallidos = 0;
    }

    public int getIdUusario() {
        return idUusario;
    }

    public void setIdUusario(int idUusario) {
        this.idUusario = idUusario;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public void setIntentosFallidos(int intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public LocalDateTime getBloqueo() {
        return bloqueo;
    }

    public void setBloqueo(LocalDateTime bloqueo) {
        this.bloqueo = bloqueo;
    }

    @Override
    public String toString() {
        return "Usuario{" + "idUusario=" + idUusario + ", usuario=" + usuario + ", correo=" + correo + ", rol=" + rol + '}';
    }
    
    
    
    
}
