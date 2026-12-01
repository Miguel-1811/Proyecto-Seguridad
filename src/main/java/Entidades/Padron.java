/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;

/**
 *
 * @author urias
 */
public class Padron {
    private int idPadron;
    private int idUsuario;
    private int idEleccion;
    private boolean haVotado;

    public Padron() {
    }

    public Padron(int idUsuario, int idEleccion) {
        this.idUsuario = idUsuario;
        this.idEleccion = idEleccion;
        this.haVotado = false;
    }

    public int getIdPadron() {
        return idPadron;
    }

    public void setIdPadron(int idPadron) {
        this.idPadron = idPadron;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdEleccion() {
        return idEleccion;
    }

    public void setIdEleccion(int idEleccion) {
        this.idEleccion = idEleccion;
    }

    public boolean isHaVotado() {
        return haVotado;
    }

    public void setHaVotado(boolean haVotado) {
        this.haVotado = haVotado;
    }
    
    
}
