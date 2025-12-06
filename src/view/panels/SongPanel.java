package view.panels;

import service.MusicService;
import model.Artist;
import model.Song;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SongPanel extends JPanel {
    private MusicService servicio;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private TableRowSorter<DefaultTableModel> ordenador;

    private JTextField campoBusqueda;
    private JTextField campoTitulo;
    private JTextField campoDuracion;
    private JTextField campoReproducciones;
    private JTextField campoAlbum;
    private JComboBox<Artist> comboArtista;

    public SongPanel(MusicService servicio) {
        this.servicio = servicio;
        this.setLayout(new BorderLayout());
        iniciarInterfaz();
        cargarDatos();
    }

    private void iniciarInterfaz() {
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Buscar Canción"));
        panelBusqueda.add(new JLabel("Filtrar:"));
        campoBusqueda = new JTextField(20);
        campoBusqueda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = campoBusqueda.getText();
                if (texto.trim().length() == 0) ordenador.setRowFilter(null);
                else ordenador.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
            }
        });
        panelBusqueda.add(campoBusqueda);

        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 5, 5));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Nueva Canción"));

        panelFormulario.add(new JLabel("Título:"));
        campoTitulo = new JTextField();
        panelFormulario.add(campoTitulo);

        panelFormulario.add(new JLabel("Duración (mm:ss):"));
        campoDuracion = new JTextField();
        campoDuracion.setToolTipText("Ej: 3:45");
        panelFormulario.add(campoDuracion);

        panelFormulario.add(new JLabel("Reproducciones:"));
        campoReproducciones = new JTextField();
        panelFormulario.add(campoReproducciones);

        panelFormulario.add(new JLabel("Álbum:"));
        campoAlbum = new JTextField();
        panelFormulario.add(campoAlbum);

        panelFormulario.add(new JLabel("Artista:"));
        comboArtista = new JComboBox<>();
        panelFormulario.add(comboArtista);

        JPanel panelBotones = new JPanel(new FlowLayout());
        
        JButton botonCrear = new JButton("Crear Canción");
        botonCrear.addActionListener(e -> crearCancion());
        panelBotones.add(botonCrear);

        JButton botonEliminar = new JButton("Eliminar Canción");
        botonEliminar.setBackground(new Color(255, 200, 200));
        botonEliminar.addActionListener(e -> eliminarCancion());
        panelBotones.add(botonEliminar);

        panelFormulario.add(new JLabel("")); 
        panelFormulario.add(panelBotones);

        JPanel contenedorNorte = new JPanel(new BorderLayout());
        contenedorNorte.add(panelBusqueda, BorderLayout.NORTH);
        contenedorNorte.add(panelFormulario, BorderLayout.CENTER);
        
        this.add(contenedorNorte, BorderLayout.NORTH);

        String[] columnas = {"ID", "Título", "Duración", "Álbum", "Artista"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        
        ordenador = new TableRowSorter<>(modeloTabla);
        tabla.setRowSorter(ordenador);
        
        this.add(new JScrollPane(tabla), BorderLayout.CENTER);
    }
    
    public void actualizarComboArtistas() {
        comboArtista.removeAllItems();
        for (Artist a : servicio.obtenerArtistas()) {
            comboArtista.addItem(a);
        }
    }

    private void crearCancion() {
        try {
            String titulo = campoTitulo.getText();
            String textoDuracion = campoDuracion.getText();
            long repro = Long.parseLong(campoReproducciones.getText());
            String album = campoAlbum.getText();
            Artist artista = (Artist) comboArtista.getSelectedItem();

            if (titulo.isEmpty() || artista == null) {
                JOptionPane.showMessageDialog(this, "Datos incompletos");
                return;
            }
            
            int segundos = convertirDuracion(textoDuracion);

            servicio.crearCancion(titulo, segundos, repro, album, artista);
            cargarDatos();
            limpiarCampos();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en datos numéricos");
        }
    }

    private void eliminarCancion() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una canción");
            return;
        }
        
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        String id = (String) modeloTabla.getValueAt(filaModelo, 0);
        
        Object[] opciones = {"SI", "NO"};
        int confirmacion = JOptionPane.showOptionDialog(
                this, "Eliminar canción?", "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);
        
        if (confirmacion == 0) {
            servicio.eliminarCancion(id);
            cargarDatos();
        }
    }

    private int convertirDuracion(String texto) {
        if (texto.contains(":")) {
            String[] partes = texto.split(":");
            int min = Integer.parseInt(partes[0]);
            int sec = Integer.parseInt(partes[1]);
            return (min * 60) + sec;
        } else {
            return Integer.parseInt(texto);
        }
    }
    
    private String formatearTiempo(int totalSegundos) {
        int minutos = totalSegundos / 60;
        int segundos = totalSegundos % 60;
        return String.format("%d:%02d", minutos, segundos);
    }

    public void cargarDatos() {
        modeloTabla.setRowCount(0);
        for (Song s : servicio.obtenerCanciones()) {
            Artist a = servicio.obtenerArtistaPorId(s.getIdArtista());
            String nombreArtista = (a != null) ? a.getNombre() : "Desconocido";
            String tiempo = formatearTiempo(s.getDuracionSegundos());
            modeloTabla.addRow(new Object[]{s.getId(), s.getTitulo(), tiempo, s.getAlbum(), nombreArtista});
        }
    }
    
    private void limpiarCampos() {
        campoTitulo.setText("");
        campoDuracion.setText("");
        campoReproducciones.setText("");
        campoAlbum.setText("");
    }
}