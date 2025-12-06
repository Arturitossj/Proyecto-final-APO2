package model;

import java.io.Serializable;
import java.util.UUID;

public class Artist implements Serializable {
    private String id;
    private String nombre;
    private int edad;
    private String genero;
    private String estiloMusical;

    public Artist() {}

    public Artist(String nombre, int edad, String genero, String estiloMusical) {
        this.id = UUID.randomUUID().toString();
        this.nombre = nombre;
        this.edad = edad;
        this.genero = genero;
        this.estiloMusical = estiloMusical;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public int getEdad() { return edad; }
    public String getGenero() { return genero; }
    public String getEstiloMusical() { return estiloMusical; }

    @Override
    public String toString() {
        return nombre;
    }
}