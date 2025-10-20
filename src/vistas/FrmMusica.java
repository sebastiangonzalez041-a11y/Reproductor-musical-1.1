package vistas;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entidades.Artista;
import entidades.Cancion;
import utilidades.ReproductorAudio;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class FrmMusica extends JFrame {

    private JTree arbolMusica;
    private JLabel lblFoto;
    private JButton btnReproducir;
    private List<Artista> listaArtistas;

    public FrmMusica() {
        setTitle("Mi Música");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel izquierdo con el árbol
        arbolMusica = new JTree();
        JScrollPane scroll = new JScrollPane(arbolMusica);
        scroll.setPreferredSize(new Dimension(250, 400));
        add(scroll, BorderLayout.WEST);

        // Panel derecho con la foto y botón
        JPanel panelDerecho = new JPanel(new BorderLayout());
        lblFoto = new JLabel("Foto", JLabel.CENTER);
        lblFoto.setPreferredSize(new Dimension(400, 350));
        panelDerecho.add(lblFoto, BorderLayout.CENTER);

        btnReproducir = new JButton("Reproducir canción");
        panelDerecho.add(btnReproducir, BorderLayout.SOUTH);
        add(panelDerecho, BorderLayout.CENTER);

        cargarJSON();
        llenarArbol();

        // Evento al seleccionar un nodo del árbol
        arbolMusica.addTreeSelectionListener(e -> {
            Object nodo = arbolMusica.getLastSelectedPathComponent();
            if (nodo == null) return;

            DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) nodo;
            if (selectedNode.getLevel() == 1) {
                mostrarFoto(selectedNode.toString());
            }
        });

        // Evento del botón reproducir
        btnReproducir.addActionListener(e -> reproducirSeleccion());
    }

    private void cargarJSON() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File("src/datos/Musica.json"));
            listaArtistas = new ArrayList<>();

            for (JsonNode artistaNode : root.get("artistas")) {
                Artista artista = new Artista();
                artista.setNombre(artistaNode.get("nombre").asText());
                artista.setTipo(artistaNode.get("tipo").asText());
                artista.setPais(artistaNode.get("pais").asText());

                List<Cancion> canciones = new ArrayList<>();
                for (JsonNode cancionNode : artistaNode.get("canciones")) {
                    Cancion c = new Cancion();
                    c.setTitulo(cancionNode.get("titulo").asText());
                    c.setDuracion(cancionNode.get("duracion").asText());
                    c.setAño(cancionNode.get("año").asInt());
                    c.setGenero(cancionNode.get("genero").asText());
                    canciones.add(c);
                }
                artista.setCanciones(canciones);
                listaArtistas.add(artista);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar JSON: " + e.getMessage());
        }
    }

    private void llenarArbol() {
        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode("Artistas");

        for (Artista artista : listaArtistas) {
            DefaultMutableTreeNode nodoArtista = new DefaultMutableTreeNode(artista.getNombre());
            for (Cancion cancion : artista.getCanciones()) {
                nodoArtista.add(new DefaultMutableTreeNode(cancion.getTitulo()));
            }
            raiz.add(nodoArtista);
        }

        arbolMusica.setModel(new DefaultTreeModel(raiz));
    }

    private void mostrarFoto(String nombreArtista) {
        try {
            String ruta = "imagenes/" + nombreArtista + ".jpg";
            ImageIcon icon = new ImageIcon(ruta);
            Image img = icon.getImage().getScaledInstance(400, 350, Image.SCALE_SMOOTH);
            lblFoto.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            lblFoto.setIcon(null);
            lblFoto.setText("Sin imagen");
        }
    }

    private void reproducirSeleccion() {
        try {
            DefaultMutableTreeNode nodo = (DefaultMutableTreeNode) arbolMusica.getLastSelectedPathComponent();
            if (nodo == null || nodo.getLevel() != 2) {
                JOptionPane.showMessageDialog(this, "Selecciona una canción para reproducir.");
                return;
            }
            String nombreCancion = nodo.toString();
            String ruta = "canciones/" + nombreCancion + ".mp3";
            ReproductorAudio.reproducir(ruta);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al reproducir: " + e.getMessage());
        }
    }
}
