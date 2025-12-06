package view;

import infrastructure.JsonRepository;
import service.MusicService;
import view.panels.ArtistPanel;
import view.panels.PlaylistPanel;
import view.panels.SongPanel;

import javax.swing.*;

public class MainFrame extends JFrame {
    private MusicService servicio;

    public MainFrame() {
        String rutaArchivo = "music_library_data.json";
        JsonRepository repositorio = new JsonRepository(rutaArchivo);
        this.servicio = new MusicService(repositorio);

        iniciarInterfaz();
    }

    private void iniciarInterfaz() {
        this.setTitle("Gestor de Música-Arturito");
        this.setSize(900, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        JTabbedPane pestañas = new JTabbedPane();

        ArtistPanel panelArtista = new ArtistPanel(servicio);
        SongPanel panelCancion = new SongPanel(servicio);
        PlaylistPanel panelLista = new PlaylistPanel(servicio);

        pestañas.addTab("Listas de Reproducción", panelLista);
        pestañas.addTab("Artistas", panelArtista);
        pestañas.addTab("Canciones", panelCancion);

        pestañas.addChangeListener(e -> {
            panelArtista.cargarDatos();
            panelCancion.actualizarComboArtistas();
            panelCancion.cargarDatos();
            panelLista.cargarDatos();
        });

        this.add(pestañas);
    }
    
    public void mostrar() {
        this.setVisible(true);
    }
}