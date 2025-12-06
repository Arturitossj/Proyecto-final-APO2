package view.panels;

import service.MusicService;
import model.Playlist;
import model.Song;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class PlaylistPanel extends JPanel {
    private MusicService servicio;
    
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private TableRowSorter<DefaultTableModel> ordenador;
    
    private JTextField campoBusqueda;
    private JTextField campoNombre;
    
    private DefaultListModel<String> modeloListaCanciones;
    private JList<String> listaCancionesVisual;

    public PlaylistPanel(MusicService servicio) {
        this.servicio = servicio;
        this.setLayout(new BorderLayout());
        iniciarInterfaz();
        cargarDatos();
    }

    private void iniciarInterfaz() {
        JPanel panelNorteCompleto = new JPanel(new BorderLayout());
        
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar Lista:"));
        campoBusqueda = new JTextField(15);
        campoBusqueda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = campoBusqueda.getText();
                if (texto.trim().length() == 0) ordenador.setRowFilter(null);
                else ordenador.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
            }
        });
        panelBusqueda.add(campoBusqueda);
        panelNorteCompleto.add(panelBusqueda, BorderLayout.NORTH);

        JPanel panelGestion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelGestion.setBorder(BorderFactory.createTitledBorder("Gestión"));
        panelGestion.add(new JLabel("Nombre:"));
        campoNombre = new JTextField(15);
        panelGestion.add(campoNombre);
        
        JButton botonCrear = new JButton("Crear Lista");
        botonCrear.addActionListener(e -> crearLista());
        panelGestion.add(botonCrear);
        
        JButton botonEditar = new JButton("Editar Nombre");
        botonEditar.setBackground(new Color(255, 255, 200)); 
        botonEditar.addActionListener(e -> editarNombreLista());
        panelGestion.add(botonEditar);
        
        JButton botonEliminar = new JButton("Eliminar Lista");
        botonEliminar.setBackground(new Color(255, 200, 200));
        botonEliminar.addActionListener(e -> eliminarLista());
        panelGestion.add(botonEliminar);
        
        panelNorteCompleto.add(panelGestion, BorderLayout.CENTER);
        
        this.add(panelNorteCompleto, BorderLayout.NORTH);

        String[] columnas = {"ID", "Nombre Lista", "Cant. Canciones"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modeloTabla);
        
        ordenador = new TableRowSorter<>(modeloTabla);
        tabla.setRowSorter(ordenador);
        
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalle();
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Mis Listas"));

        modeloListaCanciones = new DefaultListModel<>();
        listaCancionesVisual = new JList<>(modeloListaCanciones);
        JScrollPane scrollLista = new JScrollPane(listaCancionesVisual);
        scrollLista.setBorder(BorderFactory.createTitledBorder("Contenido"));

        JSplitPane panelDividido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollTabla, scrollLista);
        panelDividido.setDividerLocation(400);
        panelDividido.setResizeWeight(0.5);
        
        this.add(panelDividido, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel();
        
        JButton botonAgregar = new JButton("Agregar Canción");
        botonAgregar.setFont(new Font("Arial", Font.BOLD, 12));
        botonAgregar.addActionListener(e -> agregarCancionUI());
        panelInferior.add(botonAgregar);
        
        JButton botonQuitar = new JButton("Quitar Canción de la Lista");
        botonQuitar.setBackground(new Color(255, 220, 220));
        botonQuitar.addActionListener(e -> quitarCancionDeLista());
        panelInferior.add(botonQuitar);

        this.add(panelInferior, BorderLayout.SOUTH);
    }

    private void crearLista() {
        if (!campoNombre.getText().isEmpty()) {
            servicio.crearLista(campoNombre.getText());
            campoNombre.setText("");
            cargarDatos();
        }
    }
    
    private Playlist obtenerPlaylistSeleccionada() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista == -1) return null;
        
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        String idLista = (String) modeloTabla.getValueAt(filaModelo, 0);
        
        for (Playlist p : servicio.obtenerListas()) {
            if (p.getId().equals(idLista)) return p;
        }
        return null;
    }
    
    private void editarNombreLista() {
        Playlist p = obtenerPlaylistSeleccionada();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una lista");
            return;
        }
        
        String nuevoNombre = JOptionPane.showInputDialog(this, "Nuevo nombre:", p.getNombre());
        
        if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
            servicio.actualizarNombreLista(p.getId(), nuevoNombre.trim());
            cargarDatos();
        }
    }
    
    private void eliminarLista() {
        Playlist p = obtenerPlaylistSeleccionada();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una lista");
            return;
        }
        
        Object[] opciones = {"SI", "NO"};
        int confirmacion = JOptionPane.showOptionDialog(this, "Eliminar lista?", "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        
        if (confirmacion == 0) {
            servicio.eliminarLista(p.getId());
            cargarDatos();
            modeloListaCanciones.clear();
        }
    }

    private void agregarCancionUI() {
        Playlist p = obtenerPlaylistSeleccionada();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una lista a la izquierda");
            return;
        }
        
        List<Song> canciones = servicio.obtenerCanciones();
        if (canciones.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay canciones");
            return;
        }

        Song[] arregloCanciones = canciones.toArray(new Song[0]);
        Song seleccionada = (Song) JOptionPane.showInputDialog(
                this, "Seleccione canción:", "Agregar", 
                JOptionPane.QUESTION_MESSAGE, null, arregloCanciones, arregloCanciones[0]);

        if (seleccionada != null) {
            servicio.agregarCancionALista(p, seleccionada);
            
            int filaVista = tabla.getSelectedRow();
            cargarDatos();
            if (filaVista != -1) tabla.setRowSelectionInterval(filaVista, filaVista);
            actualizarDetalle();
        }
    }
    
    private void quitarCancionDeLista() {
        Playlist p = obtenerPlaylistSeleccionada();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una lista a la izquierda");
            return;
        }
        
        int indiceCancion = listaCancionesVisual.getSelectedIndex();
        if (indiceCancion == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una canción a la derecha");
            return;
        }
        
        if (p.getIdsCanciones().isEmpty()) return;

        String idCancionAQuitar = p.getIdsCanciones().get(indiceCancion);
        
        Object[] opciones = {"SI", "NO"};
        int confirmacion = JOptionPane.showOptionDialog(this, "Quitar canción de la lista?", "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

        if (confirmacion == 0) {
            servicio.eliminarCancionDeLista(p, idCancionAQuitar);
            
            int filaVista = tabla.getSelectedRow();
            cargarDatos();
            if (filaVista != -1) tabla.setRowSelectionInterval(filaVista, filaVista);
            actualizarDetalle();
        }
    }
    
    private void actualizarDetalle() {
        modeloListaCanciones.clear();
        Playlist p = obtenerPlaylistSeleccionada();
        
        if (p != null) {
            if (p.getIdsCanciones().isEmpty()) {
                modeloListaCanciones.addElement("(Vacía)");
            } else {
                for(String id : p.getIdsCanciones()) {
                    Song s = servicio.obtenerCancionPorId(id);
                    if(s != null) {
                        int m = s.getDuracionSegundos() / 60;
                        int seg = s.getDuracionSegundos() % 60;
                        String tiempo = String.format("%d:%02d", m, seg);
                        
                        modeloListaCanciones.addElement("♫ " + s.getTitulo() + " (" + tiempo + ")");
                    } else {
                        modeloListaCanciones.addElement("No disponible");
                    }
                }
            }
        }
    }

    public void cargarDatos() {
        int filaVistaAntes = tabla.getSelectedRow();
        modeloTabla.setRowCount(0);
        for (Playlist p : servicio.obtenerListas()) {
            modeloTabla.addRow(new Object[]{p.getId(), p.getNombre(), p.getCantidadCanciones()});
        }
        
        if (filaVistaAntes != -1 && filaVistaAntes < tabla.getRowCount()) {
            try {
                tabla.setRowSelectionInterval(filaVistaAntes, filaVistaAntes);
            } catch(Exception e) {}
        }
    }
}