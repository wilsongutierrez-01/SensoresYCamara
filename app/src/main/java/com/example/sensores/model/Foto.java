package com.example.sensores.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Foto implements Serializable {
    private int id;
    private String nombre;
    private String luz;
    private String fecha;
    private String hora;

    public Foto(int id, String nombre, float luz, LocalTime fecha, LocalDate hora) {
        this.id = id;
        this.nombre = nombre;
        this.luz = luz;
        this.fecha = fecha;
        this.hora = hora;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getLuz() {
        return luz;
    }

    public void setLuz(String luz) {
        this.luz = luz;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }
}
