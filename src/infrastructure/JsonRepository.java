package infrastructure;

import model.*;
import repository.IMusicRepository;
import java.io.*;

public class JsonRepository implements IMusicRepository {
    private final String rutaArchivo;

    public JsonRepository(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    @Override
    public void guardar(LibraryData datos) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        
        json.append("  \"artistas\": [\n");
        if (datos.getArtistas() != null) {
            for (int i = 0; i < datos.getArtistas().size(); i++) {
                Artist a = datos.getArtistas().get(i);
                json.append("    {\"id\":\"").append(a.getId()).append("\", ")
                    .append("\"nombre\":\"").append(a.getNombre()).append("\", ")
                    .append("\"edad\":").append(a.getEdad()).append(", ")
                    .append("\"genero\":\"").append(a.getGenero()).append("\", ")
                    .append("\"estilo\":\"").append(a.getEstiloMusical()).append("\"}");
                if (i < datos.getArtistas().size() - 1) json.append(",");
                json.append("\n");
            }
        }
        json.append("  ],\n");

        json.append("  \"canciones\": [\n");
        if (datos.getCanciones() != null) {
            for (int i = 0; i < datos.getCanciones().size(); i++) {
                Song s = datos.getCanciones().get(i);
                json.append("    {\"id\":\"").append(s.getId()).append("\", ")
                    .append("\"titulo\":\"").append(s.getTitulo()).append("\", ")
                    .append("\"duracion\":").append(s.getDuracionSegundos()).append(", ")
                    .append("\"reproducciones\":").append(s.getReproducciones()).append(", ")
                    .append("\"album\":\"").append(s.getAlbum()).append("\", ")
                    .append("\"artistId\":\"").append(s.getIdArtista()).append("\"}");
                if (i < datos.getCanciones().size() - 1) json.append(",");
                json.append("\n");
            }
        }
        json.append("  ],\n");

        json.append("  \"playlists\": [\n");
        if (datos.getListas() != null) {
            for (int i = 0; i < datos.getListas().size(); i++) {
                Playlist p = datos.getListas().get(i);
                json.append("    {\"id\":\"").append(p.getId()).append("\", ")
                    .append("\"nombre\":\"").append(p.getNombre()).append("\", ")
                    .append("\"songs\":[");
                
                if (p.getIdsCanciones() != null) {
                    for (int j = 0; j < p.getIdsCanciones().size(); j++) {
                        json.append("\"").append(p.getIdsCanciones().get(j)).append("\"");
                        if (j < p.getIdsCanciones().size() - 1) json.append(",");
                    }
                }
                json.append("]}");
                if (i < datos.getListas().size() - 1) json.append(",");
                json.append("\n");
            }
        }
        json.append("  ]\n");
        json.append("}");

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(rutaArchivo))) {
            escritor.write(json.toString());
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    @Override
    public LibraryData cargar() {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return new LibraryData();
        }
        
        LibraryData datos = new LibraryData();
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;
            String seccionActual = "";
            while ((linea = lector.readLine()) != null) {
                linea = linea.trim();
                
                if (linea.startsWith("\"artistas\"")) seccionActual = "ARTISTA";
                else if (linea.startsWith("\"canciones\"")) seccionActual = "CANCION";
                else if (linea.startsWith("\"playlists\"")) seccionActual = "LISTA";
                
                if (linea.startsWith("{")) {
                    interpretarLinea(linea, seccionActual, datos);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return datos;
    }

    private void interpretarLinea(String linea, String seccion, LibraryData datos) {
        try {
            linea = linea.replace("},", "}").replace("\"", ""); 
            
            if ("ARTISTA".equals(seccion)) {
                String id = extraer(linea, "id:", ",");
                String nombre = extraer(linea, "nombre:", ",");
                int edad = 0;
                try { edad = Integer.parseInt(extraer(linea, "edad:", ",")); } catch(Exception e){}
                String genero = extraer(linea, "genero:", ",");
                String estilo = extraer(linea, "estilo:", "}");
                
                Artist a = new Artist(nombre, edad, genero, estilo);
                if (!id.isEmpty()) a.setId(id);
                datos.getArtistas().add(a);

            } else if ("CANCION".equals(seccion)) {
                 String id = extraer(linea, "id:", ",");
                 String titulo = extraer(linea, "titulo:", ",");
                 int duracion = 0;
                 long repro = 0;
                 try {
                     duracion = Integer.parseInt(extraer(linea, "duracion:", ","));
                     repro = Long.parseLong(extraer(linea, "reproducciones:", ","));
                 } catch(Exception e){}
                 String album = extraer(linea, "album:", ",");
                 String idArtista = extraer(linea, "artistId:", "}");
                 
                 Song s = new Song(titulo, duracion, repro, album, idArtista);
                 if (!id.isEmpty()) s.setId(id);
                 datos.getCanciones().add(s);

            } else if ("LISTA".equals(seccion)) {
                String id = extraer(linea, "id:", ",");
                String nombre = extraer(linea, "nombre:", ",");
                Playlist p = new Playlist(nombre);
                if (!id.isEmpty()) p.setId(id);
                
                int inicioCanciones = linea.indexOf("songs:[") + 7;
                int finCanciones = linea.indexOf("]", inicioCanciones);
                if (inicioCanciones < finCanciones && inicioCanciones > 6) {
                    String parteCanciones = linea.substring(inicioCanciones, finCanciones);
                    String[] ids = parteCanciones.split(",");
                    for(String idC : ids) {
                        if(!idC.isEmpty() && !idC.equals("null")) p.agregarCancion(idC.trim());
                    }
                }
                datos.getListas().add(p);
            }
        } catch (Exception e) {
        }
    }
    
    private String extraer(String fuente, String clave, String finDelimitador) {
        int inicio = fuente.indexOf(clave);
        if (inicio == -1) return "";
        inicio += clave.length();
        int fin = fuente.indexOf(finDelimitador, inicio);
        if (fin == -1) return "";
        return fuente.substring(inicio, fin).trim();
    }
}