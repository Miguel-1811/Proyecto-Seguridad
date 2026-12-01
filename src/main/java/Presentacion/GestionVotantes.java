package Presentacion;

import Control.Validaciones;
import Entidades.ClienteTCP;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class GestionVotantes extends JFrame {

    private final ClienteTCP cliente;
    private JTextField txtUsuario;
    private JTextField txtCorreo;
    private JPasswordField txtClave;
    private JPasswordField txtConfirmar;
    private JButton btnRegistrar;
    private JButton btnActualizar;
    private JButton btnDesbloquear;
    private JTable tablaUsuarios;

    public GestionVotantes(ClienteTCP cliente) {
        this.cliente = cliente;
        initUI();
        setLocationRelativeTo(null);
        cargarUsuarios();
    }

    private void initUI() {
        setTitle("Gestión de Votantes");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 520);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(102, 102, 102));
        header.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel lblTitulo = new JLabel("Administrador - Gestión de Votantes");
        lblTitulo.setFont(new Font("Dubai Light", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        header.add(lblTitulo, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Contenedor principal
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.BLACK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Panel Izquierdo: Formulario de Registro
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(new Color(153, 153, 153));
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Registrar Nuevo Votante",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 14), Color.BLACK));
        pnlForm.setPreferredSize(new Dimension(350, 400));

        GridBagConstraints fGbc = new GridBagConstraints();
        fGbc.fill = GridBagConstraints.HORIZONTAL;
        fGbc.insets = new Insets(6, 10, 6, 10);
        fGbc.gridx = 0;

        txtUsuario = new JTextField();
        txtCorreo = new JTextField();
        txtClave = new JPasswordField();
        txtConfirmar = new JPasswordField();

        agregarCampo(pnlForm, fGbc, 0, "Usuario (4-16 caracteres):", txtUsuario);
        agregarCampo(pnlForm, fGbc, 2, "Correo Institucional (@potros.itson.edu.mx):", txtCorreo);
        agregarCampo(pnlForm, fGbc, 4, "Contraseña:", txtClave);
        agregarCampo(pnlForm, fGbc, 6, "Confirmar Contraseña:", txtConfirmar);

        btnRegistrar = new JButton("Registrar Votante");
        btnRegistrar.setBackground(new Color(0, 51, 255));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("Dialog", Font.BOLD, 14));
        btnRegistrar.setPreferredSize(new Dimension(180, 38));
        fGbc.gridy = 8;
        fGbc.insets = new Insets(15, 10, 10, 10);
        pnlForm.add(btnRegistrar, fGbc);

        gbc.gridx = 0;
        gbc.weightx = 0.35;
        gbc.weighty = 1.0;
        mainPanel.add(pnlForm, gbc);

        // Panel Derecho: Tabla de Usuarios
        JPanel pnlTabla = new JPanel(new BorderLayout(10, 10));
        pnlTabla.setBackground(new Color(153, 153, 153));
        pnlTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Padrón General de Usuarios",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Dialog", Font.BOLD, 14), Color.BLACK));

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Usuario", "Correo", "Rol", "Intentos", "Estado"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaUsuarios = new JTable(modelo);
        pnlTabla.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel();
        pnlBotones.setOpaque(false);
        btnActualizar = new JButton("Actualizar Lista");
        btnDesbloquear = new JButton("Desbloquear Usuario");
        pnlBotones.add(btnActualizar);
        pnlBotones.add(btnDesbloquear);
        pnlTabla.add(pnlBotones, BorderLayout.SOUTH);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        mainPanel.add(pnlTabla, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Eventos
        btnRegistrar.addActionListener(e -> registrarVotante());
        btnActualizar.addActionListener(e -> cargarUsuarios());
        btnDesbloquear.addActionListener(e -> desbloquearSeleccionado());
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int row, String texto, JTextField campo) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(Color.BLACK);
        lbl.setFont(new Font("Dialog", Font.BOLD, 12));
        gbc.gridy = row;
        panel.add(lbl, gbc);

        campo.setPreferredSize(new Dimension(250, 30));
        gbc.gridy = row + 1;
        panel.add(campo, gbc);
    }

    private void registrarVotante() {
        String usuario = txtUsuario.getText().trim();
        String correo = txtCorreo.getText().trim();
        char[] clave = txtClave.getPassword();
        char[] confirm = txtConfirmar.getPassword();
        String passStr = new String(clave);

        if (!Validaciones.usuarioValido(usuario)) {
            JOptionPane.showMessageDialog(this, Validaciones.MsgUsuario, "Usuario inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validaciones.correoValido(correo)) {
            JOptionPane.showMessageDialog(this, Validaciones.MsgCorreo, "Correo inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validaciones.claveValido(passStr)) {
            JOptionPane.showMessageDialog(this, Validaciones.MsgClave, "Contraseña inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Arrays.equals(clave, confirm)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Arrays.fill(clave, '\0');
        Arrays.fill(confirm, '\0');
        btnRegistrar.setEnabled(false);

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("REGISTRAR_VOTANTE|" + usuario + "|" + correo + "|" + passStr);
            }

            @Override
            protected void done() {
                btnRegistrar.setEnabled(true);
                try {
                    String resp = get();
                    if ("REGISTRO|OK".equals(resp)) {
                        JOptionPane.showMessageDialog(GestionVotantes.this, "Votante registrado correctamente.");
                        txtUsuario.setText("");
                        txtCorreo.setText("");
                        txtClave.setText("");
                        txtConfirmar.setText("");
                        cargarUsuarios();
                    } else if ("ERROR|USUARIO_CORREO_EXISTENTE".equals(resp)) {
                        JOptionPane.showMessageDialog(GestionVotantes.this, "El usuario o correo ya existe.", "Duplicado", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(GestionVotantes.this, "Error del servidor: " + resp, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionVotantes.this, "Error de comunicación: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void cargarUsuarios() {
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("LISTAR_USUARIOS");
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    DefaultTableModel modelo = (DefaultTableModel) tablaUsuarios.getModel();
                    modelo.setRowCount(0);
                    if (resp.startsWith("USUARIOS|") && !resp.equals("USUARIOS|VACIO")) {
                        String[] filas = resp.substring("USUARIOS|".length()).split("#");
                        for (String f : filas) {
                            String[] cols = f.split(";", 6);
                            if (cols.length == 6) {
                                modelo.addRow(cols);
                            }
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionVotantes.this, "Error al cargar usuarios: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void desbloquearSeleccionado() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario de la tabla.");
            return;
        }
        String id = tablaUsuarios.getValueAt(fila, 0).toString();
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                return cliente.solicitar("DESBLOQUEAR_USUARIO|" + id);
            }

            @Override
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        JOptionPane.showMessageDialog(GestionVotantes.this, "Usuario desbloqueado.");
                        cargarUsuarios();
                    } else {
                        JOptionPane.showMessageDialog(GestionVotantes.this, "Error: " + resp);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GestionVotantes.this, "Error: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
