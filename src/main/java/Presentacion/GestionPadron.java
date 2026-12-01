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
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class GestionPadron extends JFrame {

    private final ClienteTCP cliente;
    private JComboBox<ItemEleccion> cmbElecciones;
    private JTable tablaDisponibles;
    private JTable tablaPadron;
    private JButton btnAsignar;
    private JButton btnRemover;
    private JButton btnActualizar;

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

    public GestionPadron(ClienteTCP cliente) {
        this.cliente = cliente;
        initUI();
        setLocationRelativeTo(null);
        cargarTodo();
    }

    private void initUI() {
        setTitle("Gestión del Padrón Electoral");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1020, 520);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(102, 102, 102));
        header.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel lblTitulo = new JLabel("Administrador - Asignación de Padrón Electoral");
        lblTitulo.setFont(new Font("Dubai Light", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        header.add(lblTitulo, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.BLACK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Selector superior
        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlTop.setBackground(new Color(51, 51, 51));
        JLabel lblSel = new JLabel("Elección:");
        lblSel.setForeground(Color.WHITE);
        lblSel.setFont(new Font("Dialog", Font.BOLD, 14));
        cmbElecciones = new JComboBox<>();
        cmbElecciones.setPreferredSize(new Dimension(430, 30));
        btnActualizar = new JButton("Refrescar Todo");
        pnlTop.add(lblSel);
        pnlTop.add(cmbElecciones);
        pnlTop.add(btnActualizar);
        mainPanel.add(pnlTop, BorderLayout.NORTH);

        // Panel dividido
        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Izquierda: Votantes Registrados
        JPanel pnlIzq = new JPanel(new BorderLayout(8, 8));
        pnlIzq.setBackground(new Color(153, 153, 153));
        pnlIzq.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Votantes Registrados en el Sistema",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 13), Color.BLACK));

        DefaultTableModel modDisp = new DefaultTableModel(
                new Object[][]{}, new String[]{"ID Usuario", "Usuario", "Correo"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaDisponibles = new JTable(modDisp);
        pnlIzq.add(new JScrollPane(tablaDisponibles), BorderLayout.CENTER);

        btnAsignar = new JButton("Asignar al Padrón >>");
        btnAsignar.setBackground(new Color(0, 51, 255));
        btnAsignar.setForeground(Color.WHITE);
        btnAsignar.setFont(new Font("Dialog", Font.BOLD, 13));
        pnlIzq.add(btnAsignar, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.weightx = 0.45;
        gbc.weighty = 1.0;
        split.add(pnlIzq, gbc);

        // Derecha: Padrón de la Elección
        JPanel pnlDer = new JPanel(new BorderLayout(8, 8));
        pnlDer.setBackground(new Color(153, 153, 153));
        pnlDer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Votantes Autorizados en esta Elección (Padrón)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 13), Color.BLACK));

        DefaultTableModel modPadron = new DefaultTableModel(
                new Object[][]{}, new String[]{"ID Padrón", "ID Usuario", "Usuario", "Correo", "Estado Voto"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPadron = new JTable(modPadron);
        pnlDer.add(new JScrollPane(tablaPadron), BorderLayout.CENTER);

        btnRemover = new JButton("<< Quitar del Padrón");
        pnlDer.add(btnRemover, BorderLayout.SOUTH);

        gbc.gridx = 1;
        gbc.weightx = 0.55;
        split.add(pnlDer, gbc);

        mainPanel.add(split, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Eventos
        cmbElecciones.addActionListener(e -> cargarPadronDeEleccion());
        btnActualizar.addActionListener(e -> cargarTodo());
        btnAsignar.addActionListener(e -> asignarVotante());
        btnRemover.addActionListener(e -> removerVotante());
    }

    private void cargarTodo() {
        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() throws IOException {
                String respElec = cliente.solicitar("LISTAR_ELECCIONES");
                String respUsr = cliente.solicitar("LISTAR_USUARIOS");
                return new String[]{respElec, respUsr};
            }

            @Override
            protected void done() {
                try {
                    String[] res = get();
                    cmbElecciones.removeAllItems();
                    if (res[0].startsWith("ELECCIONES|") && !res[0].equals("ELECCIONES|VACIO")) {
                        for (String f : res[0].substring("ELECCIONES|".length()).split("#")) {
                            String[] cols = f.split(";", 4);
                            if (cols.length == 4) {
                                cmbElecciones.addItem(new ItemEleccion(
                                        Integer.parseInt(cols[0]), cols[1], cols[3]
                                ));
                            }
                        }
                    }

                    DefaultTableModel modDisp = (DefaultTableModel) tablaDisponibles.getModel();
                    modDisp.setRowCount(0);
                    if (res[1].startsWith("USUARIOS|") && !res[1].equals("USUARIOS|VACIO")) {
                        for (String f : res[1].substring("USUARIOS|".length()).split("#")) {
                            String[] cols = f.split(";", 6);
                            if (cols.length == 6 && "VOTANTE".equals(cols[3])) {
                                modDisp.addRow(new Object[]{cols[0], cols[1], cols[2]});
                            }
                        }
                    }

                    if (cmbElecciones.getItemCount() == 0) {
                        ((DefaultTableModel) tablaPadron.getModel()).setRowCount(0);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionPadron.this, "Error al cargar datos: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void cargarPadronDeEleccion() {
        ItemEleccion sel = (ItemEleccion) cmbElecciones.getSelectedItem();
        DefaultTableModel mod = (DefaultTableModel) tablaPadron.getModel();
        if (sel == null) {
            mod.setRowCount(0);
            return;
        }

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("LISTAR_PADRON|" + sel.id);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    mod.setRowCount(0);
                    if (resp.startsWith("PADRON|") && !resp.equals("PADRON|VACIO")) {
                        for (String f : resp.substring("PADRON|".length()).split("#")) {
                            String[] cols = f.split(";", 5);
                            if (cols.length == 5) {
                                mod.addRow(cols);
                            }
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionPadron.this, "Error al cargar padrón: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void asignarVotante() {
        ItemEleccion sel = (ItemEleccion) cmbElecciones.getSelectedItem();
        int fila = tablaDisponibles.getSelectedRow();
        if (sel == null || fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una elección y un votante de la tabla izquierda.");
            return;
        }
        String idUsuario = tablaDisponibles.getValueAt(fila, 0).toString();

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("ASIGNAR_PADRON|" + sel.id + "|" + idUsuario);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        cargarPadronDeEleccion();
                    } else if ("ERROR|YA_ESTA_EN_PADRON".equals(resp)) {
                        JOptionPane.showMessageDialog(GestionPadron.this, "Ese votante ya está asignado a esta elección.", "Duplicado", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(GestionPadron.this, "No se pudo asignar: " + resp);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionPadron.this, "Error: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void removerVotante() {
        int fila = tablaPadron.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un votante del padrón (tabla derecha).");
            return;
        }
        String idPadron = tablaPadron.getValueAt(fila, 0).toString();

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("REMOVER_PADRON|" + idPadron);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        cargarPadronDeEleccion();
                    } else {
                        JOptionPane.showMessageDialog(GestionPadron.this, "No se pudo quitar: " + resp);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionPadron.this, "Error: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
