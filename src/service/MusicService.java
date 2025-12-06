package service;

import model.Artist;
import model.LibraryData;
import model.Playlist;
import model.Song;
import repository.IMusicRepository;

import java.util.List;

public class MusicService {
    private final IMusicRepository repositorio;
    private LibraryData datos;

    public MusicService(IMusicRepository repositorio) {
        this.repositorio = repositorio;
        this.datos = repositorio.cargar();
    }

    public void crearArtista(String nombre, int edad, String genero, String estilo) {
        Artist nuevo = new Artist(nombre, edad, genero, estilo);
        datos.getArtistas().add(nuevo);
        guardar();
    }

    public void crearCancion(String titulo, int duracion, long reproducciones, String album, Artist artista) {
        if (artista == null) throw new IllegalArgumentException("Artista requerido");
        Song nueva = new Song(titulo, duracion, reproducciones, album, artista.getId());
        datos.getCanciones().add(nueva);
        guardar();
    }

    public void crearLista(String nombre) {
        Playlist nueva = new Playlist(nombre);
        datos.getListas().add(nueva);
        guardar();
    }

    public void actualizarNombreLista(String id, String nuevoNombre) {
        for (Playlist p : datos.getListas()) {
            if (p.getId().equals(id)) {
                p.setNombre(nuevoNombre);
                break;
            }
        }
        guardar();
    }

    public void agregarCancionALista(Playlist lista, Song cancion) {
        if (lista != null && cancion != null) {
            for (Playlist p : datos.getListas()) {
                if (p.getId().equals(lista.getId())) {
                    p.agregarCancion(cancion.getId());
                    break;
                }
            }
            guardar();
        }
    }
    
    public void eliminarCancionDeLista(Playlist lista, String idCancion) {
        for (Playlist p : datos.getListas()) {
            if (p.getId().equals(lista.getId())) {
                p.eliminarCancion(idCancion);
                break;
            }
        }
        guardar();
    }

    public void eliminarArtista(String id) {
        datos.getArtistas().removeIf(a -> a.getId().equals(id));
        guardar();
    }

    public void eliminarCancion(String id) {
        datos.getCanciones().removeIf(s -> s.getId().equals(id));
        for (Playlist p : datos.getListas()) {
            p.getIdsCanciones().removeIf(idC -> idC.equals(id));
        }
        guardar();
    }

    public void eliminarLista(String id) {
        datos.getListas().removeIf(p -> p.getId().equals(id));
        guardar();
    }

    public List<Artist> obtenerArtistas() { return datos.getArtistas(); }
    public List<Song> obtenerCanciones() { return datos.getCanciones(); }
    public List<Playlist> obtenerListas() { return datos.getListas(); }
    
    public Song obtenerCancionPorId(String id) {
        return datos.getCanciones().stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    public Artist obtenerArtistaPorId(String id) {
         return datos.getArtistas().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void guardar() {
        repositorio.guardar(datos);
    }
}