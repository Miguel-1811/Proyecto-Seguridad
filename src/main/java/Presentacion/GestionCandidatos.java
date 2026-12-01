package Presentacion;

import Entidades.ClienteTCP;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class GestionCandidatos extends JFrame {

    private final ClienteTCP cliente;
    private JComboBox<ItemEleccion> cmbElecciones;
    private JTextField txtNombre;
    private JTextArea txtDescripcion;
    private JButton btnAgregar;
    private JButton btnEliminar;
    private JButton btnActualizar;
    private JTable tablaCandidatos;

    private static class ItemEleccion {
        int id;
        String texto;

        ItemEleccion(int id, String nombre, String estado) {
            this.id = id;
            this.texto = id + " - " + nombre + " [" + estado + "]";
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    public GestionCandidatos(ClienteTCP cliente) {
        this.cliente = cliente;
        initUI();
        setLocationRelativeTo(null);
        cargarElecciones();
    }

    private void initUI() {
        setTitle("Gestión de Candidatos");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(950, 500);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(102, 102, 102));
        header.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel lblTitulo = new JLabel("Administrador - Gestión de Candidatos");
        lblTitulo.setFont(new Font("Dubai Light", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        header.add(lblTitulo, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Panel Central
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.BLACK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Selector de Elección arriba
        JPanel pnlSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlSelector.setBackground(new Color(51, 51, 51));
        JLabel lblElec = new JLabel("Seleccionar Elección:");
        lblElec.setForeground(Color.WHITE);
        lblElec.setFont(new Font("Dialog", Font.BOLD, 14));
        cmbElecciones = new JComboBox<>();
        cmbElecciones.setPreferredSize(new Dimension(420, 30));
        btnActualizar = new JButton("Refrescar");
        pnlSelector.add(lblElec);
        pnlSelector.add(cmbElecciones);
        pnlSelector.add(btnActualizar);
        mainPanel.add(pnlSelector, BorderLayout.NORTH);

        // Contenido dividido
        JPanel centerSplit = new JPanel(new GridBagLayout());
        centerSplit.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Izquierda: Nuevo Candidato
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(new Color(153, 153, 153));
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Nuevo Candidato",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 14), Color.BLACK));

        GridBagConstraints fGbc = new GridBagConstraints();
        fGbc.fill = GridBagConstraints.HORIZONTAL;
        fGbc.insets = new Insets(6, 10, 6, 10);
        fGbc.gridx = 0;

        JLabel lblNom = new JLabel("Nombre del Candidato:");
        lblNom.setForeground(Color.BLACK);
        lblNom.setFont(new Font("Dialog", Font.BOLD, 13));
        fGbc.gridy = 0;
        pnlForm.add(lblNom, fGbc);

        txtNombre = new JTextField();
        txtNombre.setPreferredSize(new Dimension(260, 32));
        fGbc.gridy = 1;
        pnlForm.add(txtNombre, fGbc);

        JLabel lblDesc = new JLabel("Propuesta / Partido / Descripción:");
        lblDesc.setForeground(Color.BLACK);
        lblDesc.setFont(new Font("Dialog", Font.BOLD, 13));
        fGbc.gridy = 2;
        pnlForm.add(lblDesc, fGbc);

        txtDescripcion = new JTextArea(5, 20);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        fGbc.gridy = 3;
        pnlForm.add(new JScrollPane(txtDescripcion), fGbc);

        btnAgregar = new JButton("Agregar Candidato");
        btnAgregar.setBackground(new Color(0, 51, 255));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFont(new Font("Dialog", Font.BOLD, 14));
        btnAgregar.setPreferredSize(new Dimension(180, 38));
        fGbc.gridy = 4;
        fGbc.insets = new Insets(15, 10, 10, 10);
        pnlForm.add(btnAgregar, fGbc);

        gbc.gridx = 0;
        gbc.weightx = 0.38;
        gbc.weighty = 1.0;
        centerSplit.add(pnlForm, gbc);

        // Derecha: Tabla de Candidatos
        JPanel pnlTabla = new JPanel(new BorderLayout(10, 10));
        pnlTabla.setBackground(new Color(153, 153, 153));
        pnlTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Candidatos Registrados en la Elección",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 14), Color.BLACK));

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Nombre", "Descripción"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCandidatos = new JTable(modelo);
        pnlTabla.add(new JScrollPane(tablaCandidatos), BorderLayout.CENTER);

        JPanel pnlSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlSur.setOpaque(false);
        btnEliminar = new JButton("Eliminar Candidato Seleccionado");
        pnlSur.add(btnEliminar);
        pnlTabla.add(pnlSur, BorderLayout.SOUTH);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        centerSplit.add(pnlTabla, gbc);

        mainPanel.add(centerSplit, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Eventos
        cmbElecciones.addActionListener(e -> cargarCandidatosDeEleccion());
        btnActualizar.addActionListener(e -> cargarElecciones());
        btnAgregar.addActionListener(e -> agregarCandidato());
        btnEliminar.addActionListener(e -> eliminarCandidato());
    }

    private void cargarElecciones() {
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("LISTAR_ELECCIONES");
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    cmbElecciones.removeAllItems();
                    if (resp.startsWith("ELECCIONES|") && !resp.equals("ELECCIONES|VACIO")) {
                        String[] filas = resp.substring("ELECCIONES|".length()).split("#");
                        for (String f : filas) {
                            String[] cols = f.split(";", 4);
                            if (cols.length == 4) {
                                cmbElecciones.addItem(new ItemEleccion(
                                        Integer.parseInt(cols[0]), cols[1], cols[3]
                                ));
                            }
                        }
                    }
                    if (cmbElecciones.getItemCount() == 0) {
                        ((DefaultTableModel) tablaCandidatos.getModel()).setRowCount(0);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionCandidatos.this, "Error al cargar elecciones: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void cargarCandidatosDeEleccion() {
        ItemEleccion sel = (ItemEleccion) cmbElecciones.getSelectedItem();
        DefaultTableModel modelo = (DefaultTableModel) tablaCandidatos.getModel();
        if (sel == null) {
            modelo.setRowCount(0);
            return;
        }

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("LISTAR_CANDIDATOS|" + sel.id);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    modelo.setRowCount(0);
                    if (resp.startsWith("CANDIDATOS|") && !resp.equals("CANDIDATOS|VACIO")) {
                        String[] filas = resp.substring("CANDIDATOS|".length()).split("#");
                        for (String f : filas) {
                            String[] cols = f.split(";", 3);
                            if (cols.length == 3) {
                                modelo.addRow(cols);
                            }
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionCandidatos.this, "Error al listar candidatos: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void agregarCandidato() {
        ItemEleccion sel = (ItemEleccion) cmbElecciones.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Primero crea o selecciona una elección.");
            return;
        }
        String nombre = txtNombre.getText().trim();
        String desc = txtDescripcion.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el nombre del candidato.");
            return;
        }

        btnAgregar.setEnabled(false);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("CREAR_CANDIDATO|" + sel.id + "|" + nombre + "|" + desc);
            }

            @Override
            protected void done() {
                btnAgregar.setEnabled(true);
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        JOptionPane.showMessageDialog(GestionCandidatos.this, "Candidato registrado.");
                        txtNombre.setText("");
                        txtDescripcion.setText("");
                        cargarCandidatosDeEleccion();
                    } else if ("ERROR|SOLO_EN_BORRADOR".equals(resp)) {
                        JOptionPane.showMessageDialog(GestionCandidatos.this,
                                "Solo se pueden agregar candidatos cuando la elección está en estado BORRADOR.",
                                "Acción bloqueada", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(GestionCandidatos.this, "Error: " + resp);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionCandidatos.this, "Error de red: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void eliminarCandidato() {
        int fila = tablaCandidatos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un candidato de la tabla.");
            return;
        }
        String idCand = tablaCandidatos.getValueAt(fila, 0).toString();
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("ELIMINAR_CANDIDATO|" + idCand);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        JOptionPane.showMessageDialog(GestionCandidatos.this, "Candidato eliminado.");
                        cargarCandidatosDeEleccion();
                    } else {
                        JOptionPane.showMessageDialog(GestionCandidatos.this, "No se pudo eliminar: " + resp);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionCandidatos.this, "Error: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
