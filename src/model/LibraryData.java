package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class LibraryData implements Serializable {
    private List<Artist> artistas;
    private List<Song> canciones;
    private List<Playlist> listas;

    public LibraryData() {
        this.artistas = new ArrayList<>();
        this.canciones = new ArrayList<>();
        this.listas = new ArrayList<>();
    }

    public List<Artist> getArtistas() { return artistas; }
    public void setArtistas(List<Artist> artistas) { this.artistas = artistas; }

    public List<Song> getCanciones() { return canciones; }
    public void setCanciones(List<Song> canciones) { this.canciones = canciones; }

    public List<Playlist> getListas() { return listas; }
    public void setListas(List<Playlist> listas) { this.listas = listas; }
}