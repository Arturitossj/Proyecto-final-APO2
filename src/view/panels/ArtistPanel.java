package view.panels;

import service.MusicService;
import model.Artist;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class ArtistPanel extends JPanel {
    private MusicService servicio;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private TableRowSorter<DefaultTableModel> ordenador;
    
    private JTextField campoBusqueda;
    private JTextField campoNombre;
    private JTextField campoEdad;
    private JComboBox<String> comboGenero;
    private JTextField campoEstilo;

    public ArtistPanel(MusicService servicio) {
        this.servicio = servicio;
        this.setLayout(new BorderLayout());
        iniciarInterfaz();
        cargarDatos();
    }

    private void iniciarInterfaz() {
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Búsqueda y Filtros"));
        
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar:"));
        campoBusqueda = new JTextField(20);
        
        campoBusqueda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = campoBusqueda.getText();
                if (texto.trim().length() == 0) {
                    ordenador.setRowFilter(null);
                } else {
                    ordenador.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
                }
            }
        });
        panelBusqueda.add(campoBusqueda);
        panelSuperior.add(panelBusqueda, BorderLayout.NORTH);
        
        JPanel panelFormulario = new JPanel(new GridLayout(5, 2, 5, 5));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Nuevo Artista"));

        panelFormulario.add(new JLabel("Nombre:"));
        campoNombre = new JTextField();
        panelFormulario.add(campoNombre);

        panelFormulario.add(new JLabel("Edad:"));
        campoEdad = new JTextField();
        panelFormulario.add(campoEdad);

        panelFormulario.add(new JLabel("Género:"));
        comboGenero = new JComboBox<>(new String[]{"Masculino", "Femenino", "Otro"});
        panelFormulario.add(comboGenero);

        panelFormulario.add(new JLabel("Estilo Musical:"));
        campoEstilo = new JTextField();
        panelFormulario.add(campoEstilo);

        JPanel panelBotones = new JPanel(new FlowLayout());
        
        JButton botonCrear = new JButton("Crear Artista");
        botonCrear.addActionListener(e -> crearArtista());
        panelBotones.add(botonCrear);

        JButton botonEliminar = new JButton("Eliminar Artista");
        botonEliminar.setBackground(new Color(255, 200, 200));
        botonEliminar.addActionListener(e -> eliminarArtista());
        panelBotones.add(botonEliminar);

        panelFormulario.add(new JLabel("")); 
        panelFormulario.add(panelBotones);

        JPanel contenedorNorte = new JPanel(new BorderLayout());
        contenedorNorte.add(panelSuperior, BorderLayout.NORTH);
        contenedorNorte.add(panelFormulario, BorderLayout.CENTER);
        
        this.add(contenedorNorte, BorderLayout.NORTH);

        String[] columnas = {"ID", "Nombre", "Edad", "Género", "Estilo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modeloTabla);
        
        ordenador = new TableRowSorter<>(modeloTabla);
        tabla.setRowSorter(ordenador);
        
        this.add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    private void crearArtista() {
        try {
            String nombre = campoNombre.getText();
            int edad = Integer.parseInt(campoEdad.getText());
            String genero = (String) comboGenero.getSelectedItem();
            String estilo = campoEstilo.getText();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nombre obligatorio");
                return;
            }

            servicio.crearArtista(nombre, edad, genero, estilo);
            cargarDatos();
            limpiarCampos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La edad debe ser un número");
        }
    }
    
    private void eliminarArtista() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un artista");
            return;
        }
        
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        String id = (String) modeloTabla.getValueAt(filaModelo, 0);
        
        Object[] opciones = {"SI", "NO"};
        int confirmacion = JOptionPane.showOptionDialog(
                this, "Eliminar artista?", "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);
        
        if (confirmacion == 0) {
            servicio.eliminarArtista(id);
            cargarDatos();
        }
    }

    public void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Artist> artistas = servicio.obtenerArtistas();
        for (Artist a : artistas) {
            modeloTabla.addRow(new Object[]{a.getId(), a.getNombre(), a.getEdad(), a.getGenero(), a.getEstiloMusical()});
        }
    }
    
    private void limpiarCampos() {
        campoNombre.setText("");
        campoEdad.setText("");
        campoEstilo.setText("");
    }
}