package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Playlist implements Serializable {
    private String id;
    private String nombre;
    private List<String> idsCanciones;

    public Playlist() {}

    public Playlist(String nombre) {
        this.id = UUID.randomUUID().toString();
        this.nombre = nombre;
        this.idsCanciones = new ArrayList<>();
    }

    public void agregarCancion(String idCancion) {
        if (!idsCanciones.contains(idCancion)) {
            idsCanciones.add(idCancion);
        }
    }

    public void eliminarCancion(String idCancion) {
        idsCanciones.remove(idCancion);
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public List<String> getIdsCanciones() { return idsCanciones; }
    
    public int getCantidadCanciones() {
        return idsCanciones.size();
    }
}