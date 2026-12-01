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
public class Voto {
    private int idVoto;
    private int idEleccion;
    private int idCandidato;
    private LocalDateTime fechaHora;
    private String hashAnterior;
    private String hashActual;

    public Voto() {
    }

    public Voto(int idEleccion, int idCandidato, LocalDateTime fechaHora, String hashAnterior, String hashActual) {
        this.idEleccion = idEleccion;
        this.idCandidato = idCandidato;
        this.fechaHora = fechaHora;
        this.hashAnterior = hashAnterior;
        this.hashActual = hashActual;
    }

    public int getIdVoto() {
        return idVoto;
    }

    public void setIdVoto(int idVoto) {
        this.idVoto = idVoto;
    }

    public int getIdEleccion() {
        return idEleccion;
    }

    public void setIdEleccion(int idEleccion) {
        this.idEleccion = idEleccion;
    }

    public int getIdCandidato() {
        return idCandidato;
    }

    public void setIdCandidato(int idCandidato) {
        this.idCandidato = idCandidato;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getHashAnterior() {
        return hashAnterior;
    }

    public void setHashAnterior(String hashAnterior) {
        this.hashAnterior = hashAnterior;
    }

    public String getHashActual() {
        return hashActual;
    }

    public void setHashActual(String hashActual) {
        this.hashActual = hashActual;
    }
    
    
}
