package Presentacion;

import Entidades.ClienteTCP;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class ResultadosAdmin extends JFrame {

    private final ClienteTCP cliente;
    private JComboBox<ItemEleccion> cmbElecciones;
    private JTable tablaConteo;
    private JTable tablaHashes;
    private JTable tablaBitacora;
    private JLabel lblIntegridad;
    private JButton btnVerificarCadena;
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

    public ResultadosAdmin(ClienteTCP cliente) {
        this.cliente = cliente;
        initUI();
        setLocationRelativeTo(null);
        cargarEleccionesYBitacora();
    }

    private void initUI() {
        setTitle("Resultados, Verificación SHA-256 y Auditoría");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1050, 580);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(102, 102, 102));
        header.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel lblTitulo = new JLabel("Administrador - Resultados, Hashes y Bitácora");
        lblTitulo.setFont(new Font("Dubai Light", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        header.add(lblTitulo, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // === PESTAÑA 1: RESULTADOS Y HASHES ===
        JPanel tabResultados = new JPanel(new BorderLayout(10, 10));
        tabResultados.setBackground(Color.BLACK);
        tabResultados.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Barra superior
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setBackground(new Color(51, 51, 51));
        JLabel lblSel = new JLabel("Elección:");
        lblSel.setForeground(Color.WHITE);
        lblSel.setFont(new Font("Dialog", Font.BOLD, 14));
        cmbElecciones = new JComboBox<>();
        cmbElecciones.setPreferredSize(new Dimension(380, 30));
        btnActualizar = new JButton("Actualizar");
        btnVerificarCadena = new JButton("Verificar Integridad SHA-256");
        btnVerificarCadena.setBackground(new Color(0, 102, 51));
        btnVerificarCadena.setForeground(Color.WHITE);
        btnVerificarCadena.setFont(new Font("Dialog", Font.BOLD, 12));

        topBar.add(lblSel);
        topBar.add(cmbElecciones);
        topBar.add(btnActualizar);
        topBar.add(btnVerificarCadena);
        tabResultados.add(topBar, BorderLayout.NORTH);

        // Panel central con 2 tablas
        JPanel tablasPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        tablasPanel.setOpaque(false);

        // Izquierda: Conteo de votos
        JPanel pnlConteo = new JPanel(new BorderLayout());
        pnlConteo.setBackground(new Color(153, 153, 153));
        pnlConteo.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Conteo de Votos por Candidato",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 13), Color.BLACK));
        DefaultTableModel modConteo = new DefaultTableModel(
                new Object[][]{}, new String[]{"ID", "Candidato", "Total Votos"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaConteo = new JTable(modConteo);
        pnlConteo.add(new JScrollPane(tablaConteo), BorderLayout.CENTER);
        tablasPanel.add(pnlConteo);

        // Derecha: Lista Pública de Hashes
        JPanel pnlHashes = new JPanel(new BorderLayout());
        pnlHashes.setBackground(new Color(153, 153, 153));
        pnlHashes.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Lista Pública de Hashes (Verificación Anónima)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 13), Color.BLACK));
        DefaultTableModel modHashes = new DefaultTableModel(
                new Object[][]{}, new String[]{"ID Voto", "Fecha/Hora", "Hash Actual (SHA-256)", "Hash Anterior"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaHashes = new JTable(modHashes);
        pnlHashes.add(new JScrollPane(tablaHashes), BorderLayout.CENTER);
        tablasPanel.add(pnlHashes);

        tabResultados.add(tablasPanel, BorderLayout.CENTER);

        // Banner inferior de integridad
        lblIntegridad = new JLabel("Estado de cadena: Sin verificar", SwingConstants.CENTER);
        lblIntegridad.setOpaque(true);
        lblIntegridad.setBackground(new Color(60, 60, 60));
        lblIntegridad.setForeground(Color.WHITE);
        lblIntegridad.setFont(new Font("Dialog", Font.BOLD, 14));
        lblIntegridad.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        tabResultados.add(lblIntegridad, BorderLayout.SOUTH);

        tabs.addTab("Resultados y Verificación de Hashes", tabResultados);

        // === PESTAÑA 2: BITÁCORA DE AUDITORÍA ===
        JPanel tabBitacora = new JPanel(new BorderLayout(10, 10));
        tabBitacora.setBackground(Color.BLACK);
        tabBitacora.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        DefaultTableModel modBit = new DefaultTableModel(
                new Object[][]{}, new String[]{"ID", "Fecha / Hora", "Usuario", "Evento", "Descripción"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaBitacora = new JTable(modBit);
        tabBitacora.add(new JScrollPane(tablaBitacora), BorderLayout.CENTER);

        JButton btnRefrescarLogs = new JButton("Actualizar Bitácora");
        btnRefrescarLogs.addActionListener(e -> cargarBitacora());
        JPanel pnlLogSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlLogSur.setOpaque(false);
        pnlLogSur.add(btnRefrescarLogs);
        tabBitacora.add(pnlLogSur, BorderLayout.SOUTH);

        tabs.addTab("Bitácora de Seguridad (Logs)", tabBitacora);

        add(tabs, BorderLayout.CENTER);

        // Eventos
        cmbElecciones.addActionListener(e -> cargarResultadosDeEleccion());
        btnActualizar.addActionListener(e -> cargarEleccionesYBitacora());
        btnVerificarCadena.addActionListener(e -> verificarIntegridad());
    }

    private void cargarEleccionesYBitacora() {
        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() throws IOException {
                String rElec = cliente.solicitar("LISTAR_ELECCIONES");
                String rBit = cliente.solicitar("LISTAR_BITACORA");
                return new String[]{rElec, rBit};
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
                    llenarTablaBitacora(res[1]);
                    if (cmbElecciones.getItemCount() == 0) {
                        ((DefaultTableModel) tablaConteo.getModel()).setRowCount(0);
                        ((DefaultTableModel) tablaHashes.getModel()).setRowCount(0);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ResultadosAdmin.this, "Error al cargar datos: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void cargarResultadosDeEleccion() {
        ItemEleccion sel = (ItemEleccion) cmbElecciones.getSelectedItem();
        DefaultTableModel modC = (DefaultTableModel) tablaConteo.getModel();
        DefaultTableModel modH = (DefaultTableModel) tablaHashes.getModel();
        lblIntegridad.setBackground(new Color(60, 60, 60));
        lblIntegridad.setText("Estado de cadena: Sin verificar");

        if (sel == null) {
            modC.setRowCount(0);
            modH.setRowCount(0);
            return;
        }

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("RESULTADOS_ELECCION|" + sel.id);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    modC.setRowCount(0);
                    modH.setRowCount(0);
                    if (resp.startsWith("RESULTADOS|")) {
                        String[] partes = resp.split("\\|", 4);
                        if (partes.length == 4) {
                            if (!"VACIO".equals(partes[2])) {
                                for (String f : partes[2].split("#")) {
                                    String[] c = f.split(";", 3);
                                    if (c.length == 3) {
                                        modC.addRow(c);
                                    }
                                }
                            }
                            if (!"VACIO".equals(partes[3])) {
                                for (String f : partes[3].split("#")) {
                                    String[] c = f.split(";", 4);
                                    if (c.length == 4) {
                                        modH.addRow(c);
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ResultadosAdmin.this, "Error al obtener resultados: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void verificarIntegridad() {
        ItemEleccion sel = (ItemEleccion) cmbElecciones.getSelectedItem();
        if (sel == null) {
            return;
        }

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("VERIFICAR_CADENA|" + sel.id);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("CADENA|INTEGRA|")) {
                        lblIntegridad.setBackground(new Color(0, 128, 0));
                        lblIntegridad.setText("ÍNTEGRA: " + resp.substring("CADENA|INTEGRA|".length()));
                    } else if (resp.startsWith("CADENA|CORRUPTA|")) {
                        lblIntegridad.setBackground(new Color(180, 0, 0));
                        lblIntegridad.setText("ALERTA DE ALTERACIÓN: " + resp.substring("CADENA|CORRUPTA|".length()));
                    } else {
                        JOptionPane.showMessageDialog(ResultadosAdmin.this, "Error: " + resp);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ResultadosAdmin.this, "Error de red: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void cargarBitacora() {
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("LISTAR_BITACORA");
            }

            @Override
            protected void done() {
                try {
                    llenarTablaBitacora(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ResultadosAdmin.this, "Error: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void llenarTablaBitacora(String resp) {
        DefaultTableModel mod = (DefaultTableModel) tablaBitacora.getModel();
        mod.setRowCount(0);
        if (resp.startsWith("BITACORA|") && !resp.equals("BITACORA|VACIO")) {
            for (String f : resp.substring("BITACORA|".length()).split("#")) {
                String[] c = f.split(";", 5);
                if (c.length == 5) {
                    mod.addRow(c);
                }
            }
        }
    }
}
