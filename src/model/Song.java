package model;

import java.io.Serializable;
import java.util.UUID;

public class Song implements Serializable {
    private String id;
    private String titulo;
    private int duracionSegundos;
    private long reproducciones;
    private String album;
    private String idArtista;

    public Song() {}

    public Song(String titulo, int duracionSegundos, long reproducciones, String album, String idArtista) {
        this.id = UUID.randomUUID().toString();
        this.titulo = titulo;
        this.duracionSegundos = duracionSegundos;
        this.reproducciones = reproducciones;
        this.album = album;
        this.idArtista = idArtista;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public int getDuracionSegundos() { return duracionSegundos; }
    public long getReproducciones() { return reproducciones; }
    public String getAlbum() { return album; }
    public String getIdArtista() { return idArtista; }

    @Override
    public String toString() {
        return titulo + " - " + album;
    }
}