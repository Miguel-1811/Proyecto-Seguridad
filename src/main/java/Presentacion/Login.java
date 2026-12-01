/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Control.Validaciones;
import Entidades.ClienteTCP;

import com.mycompany.avanceseguridad.ServerTCP;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 *
 * @author urias
 */
public class Login extends javax.swing.JFrame {

    private final String host = "Localhost";
    private final int puertoFinal = ServerTCP.PORT;

    /**
     * Creates new form Login
     */
    public Login() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void Eventos() {
        btnValUsuario.addActionListener(e -> validarUsuario());
        btnValCorreo.addActionListener(e -> validarCorreo());
        btnValClave.addActionListener(e -> validarClave());
        btnConectar.addActionListener(e -> conectar());
    }
    //----------------------------------------------------------------------------------------

    private boolean validarUsuario() {
        String usuario = txtUsuario.getText().trim();

        boolean valido = Validaciones.usuarioValido(usuario);

        if (valido) {

            JOptionPane.showMessageDialog(
                    this,
                    "Usuario válido.",
                    "Validación",
                    JOptionPane.INFORMATION_MESSAGE);

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    Validaciones.MsgUsuario,
                    "Error",
                    JOptionPane.WARNING_MESSAGE);
        }

        return valido;
    }

    private boolean validarCorreo() {
        String correo = txtCorreo.getText().trim();

        boolean valido = Validaciones.correoValido(correo);

        if (valido) {

            JOptionPane.showMessageDialog(
                    this,
                    "Correo válido.",
                    "Validación",
                    JOptionPane.INFORMATION_MESSAGE);

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    Validaciones.MsgCorreo,
                    "Error",
                    JOptionPane.WARNING_MESSAGE);
        }

        return valido;
    }

    private boolean validarClave() {
        String clave = new String(txtClave.getPassword());

        boolean valido = Validaciones.claveValido(clave);

        if (valido) {

            JOptionPane.showMessageDialog(
                    this,
                    "Clave válido.",
                    "Validación",
                    JOptionPane.INFORMATION_MESSAGE);

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    Validaciones.MsgClave,
                    "Error",
                    JOptionPane.WARNING_MESSAGE);
        }

        return valido;
    }

    private void conectar() {

        final String usuario = txtUsuario.getText().trim();
        final String correo = txtCorreo.getText().trim();
        final String clave = new String(txtClave.getPassword());

        StringBuilder errores = new StringBuilder();

        if (!Validaciones.usuarioValido(usuario)) {
            errores.append("- ").append(Validaciones.MsgUsuario).append("\n");
        }

        if (!Validaciones.correoValido(correo)) {
            errores.append("- ").append(Validaciones.MsgCorreo).append("\n");
        }

        if (!Validaciones.claveValido(clave)) {
            errores.append("- ").append(Validaciones.MsgClave).append("\n");
        }

        if (errores.length() > 0) {

            JOptionPane.showMessageDialog(
                    this,
                    errores.toString(),
                    "Revise los datos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        btnConectar.setEnabled(false);
        lblEstado.setText("Conectando con el servidor...");

        final ClienteTCP cliente = new ClienteTCP();

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() throws IOException {

                return cliente.conectar(
                        host,
                        puertoFinal,
                        usuario,
                        correo,
                        clave
                );
            }

            @Override
            protected void done() {

                btnConectar.setEnabled(true);

                try {

                    String respuesta = get();

                    System.out.println("================================");
                    System.out.println("RESPUESTA RECIBIDA:");
                    System.out.println("[" + respuesta + "]");

                    String[] datos = respuesta.split("\\|", 3);

                    System.out.println("CANTIDAD DE CAMPOS: " + datos.length);

                    for (int i = 0; i < datos.length; i++) {
                        System.out.println("Campo " + i + ": [" + datos[i] + "]");
                    }

                    System.out.println("================================");

//                    if (respuesta.startsWith("OK|")) {
//                        //CAMBIAR ESTO POR SI NO FUNCIONA
//                        System.out.println("RESPUESTA DEL SERVIDOR: [" + respuesta + "]");
//
//                        String[] datos = respuesta.split("\\|", 3);
//
//                        System.out.println("CANTIDAD DE DATOS: " + datos.length);
//                        // HASTA AQUI
//
//                        if (datos.length != 3) {
//                            JOptionPane.showMessageDialog(Login.this, "Respuesta inválida del servidor.");
//                            cliente.salir();
//                            return;
//                        }
//
//                        String usuarioServidor = datos[1];
//                        String rol = datos[2];
//
//                        lblEstado.setText("Acceso autorizado");
//                        txtClave.setText("");
//
//                        if (rol.equals("ADMINISTRADOR")) {
//                            PanelAdministrador panel = new PanelAdministrador(cliente, usuarioServidor);
//                            panel.setVisible(true);
//                        } else if (rol.equals("VOTANTE")) {
//                            PanelVotante panel = new PanelVotante(cliente, usuarioServidor);
//                            panel.setVisible(true);
//                        } else {
//                            JOptionPane.showMessageDialog(Login.this, "Rol no reconocido.");
//                            cliente.salir();
//                            return;
//                        }
//
//                        dispose();
//                    } else {
//                        mostrarError(respuesta);
//                        lblEstado.setText("Conexión rechazada");
//                        cliente.salir();
//                    }
                } catch (Exception ex) {

                    cliente.salir();

                    lblEstado.setText("Error de conexión");

                    JOptionPane.showMessageDialog(
                            Login.this,
                            "No se pudo conectar con el servidor.\n"
                            + "Verifica que esté iniciado.\n\n"
                            + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();

    }

    private void mostrarError(String respuesta) {
        String mensaje;

        if (respuesta.equals("ERROR|SERVIDOR_LLENO")) {

            mensaje = "El servidor alcanzó el límite de "
                    + ServerTCP.MAX_CLIENTS
                    + " conexiones.";

        } else if (respuesta.equals("ERROR|USUARIO_EN_USO")) {

            mensaje = "Ese usuario ya está conectado.";

        } else if (respuesta.equals("ERROR|DATOS_INVALIDOS")) {

            mensaje = "Los datos fueron rechazados por el servidor.";

            // por si no funciona mover esto para mostrar el error de la credenciales en la base de datos    
        } else if (respuesta.equals("ERROR|CREDENCIALES_INCORRECTAS")) {

            mensaje = "El usuario, correo o contraseña son incorrectos.";

        } else if (respuesta.equals("ERROR|ERROR_BASE_DATOS")) {

            mensaje = "No fue posible consultar la base de datos.";

            //-------------------------------------------------------------------------------------------|
        } else if (respuesta.equals("ERROR|ACCESO_DENEGADO")) {

            mensaje = "No tienes permisos para realizar esta operación.";

        } else if (respuesta.equals("ERROR|USUARIO_CORREO_EXISTENTE")) {

            mensaje = "El usuario o correo ya se encuentran registrados.";
            // tambien modificar esto por si no funciona correctamente por si no los reconocen bien
        } else {

            mensaje = "Respuesta inesperada: " + respuesta;
        }

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Conexión rechazada",
                JOptionPane.WARNING_MESSAGE
        );
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        txtCorreo = new javax.swing.JTextField();
        txtClave = new javax.swing.JPasswordField();
        btnValUsuario = new javax.swing.JButton();
        btnValCorreo = new javax.swing.JButton();
        btnValClave = new javax.swing.JButton();
        btnConectar = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));

        jPanel2.setBackground(new java.awt.Color(102, 102, 102));

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Dubai Light", 1, 24)); // NOI18N
        jLabel1.setText("Login");

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setFont(new java.awt.Font("Dubai Light", 1, 18)); // NOI18N
        jLabel2.setText("Votaciones");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addGap(0, 2, Short.MAX_VALUE))
        );

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setFont(new java.awt.Font("Dubai Medium", 0, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Usuario:");

        jLabel4.setBackground(new java.awt.Color(255, 255, 255));
        jLabel4.setFont(new java.awt.Font("Dubai Medium", 0, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Correo:");

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("Dubai Medium", 0, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Contraseña:");

        txtUsuario.setBackground(new java.awt.Color(255, 255, 255));

        txtCorreo.setBackground(new java.awt.Color(255, 255, 255));

        txtClave.setBackground(new java.awt.Color(255, 255, 255));
        txtClave.setForeground(new java.awt.Color(0, 0, 0));

        btnValUsuario.setBackground(new java.awt.Color(153, 153, 153));
        btnValUsuario.setText("Validar");
        btnValUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnValUsuarioActionPerformed(evt);
            }
        });

        btnValCorreo.setBackground(new java.awt.Color(153, 153, 153));
        btnValCorreo.setText("Validar");
        btnValCorreo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnValCorreoActionPerformed(evt);
            }
        });

        btnValClave.setBackground(new java.awt.Color(153, 153, 153));
        btnValClave.setText("Validar");
        btnValClave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnValClaveActionPerformed(evt);
            }
        });

        btnConectar.setBackground(new java.awt.Color(0, 51, 153));
        btnConectar.setForeground(new java.awt.Color(255, 255, 255));
        btnConectar.setText("Conectar");
        btnConectar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConectarActionPerformed(evt);
            }
        });

        lblEstado.setForeground(new java.awt.Color(255, 255, 255));
        lblEstado.setText("Ingrese sus datos");

        jButton1.setBackground(new java.awt.Color(153, 153, 153));
        jButton1.setForeground(new java.awt.Color(0, 0, 0));
        jButton1.setText("Registrarse");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtClave, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(40, 40, 40)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnValUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnValCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnValClave, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(223, 223, 223)
                        .addComponent(btnConectar, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(253, 253, 253)
                        .addComponent(lblEstado)))
                .addContainerGap(42, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(79, 79, 79)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnValUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(btnValCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtClave, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnValClave, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addComponent(btnConectar, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblEstado)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 20, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnValUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnValUsuarioActionPerformed
        // TODO add your handling code here:
        validarUsuario();
    }//GEN-LAST:event_btnValUsuarioActionPerformed

    private void btnValCorreoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnValCorreoActionPerformed
        // TODO add your handling code here:
        validarCorreo();
    }//GEN-LAST:event_btnValCorreoActionPerformed

    private void btnValClaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnValClaveActionPerformed
        // TODO add your handling code here:
        validarClave();
    }//GEN-LAST:event_btnValClaveActionPerformed

    private void btnConectarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConectarActionPerformed
        // TODO add your handling code here:
        conectar();
    }//GEN-LAST:event_btnConectarActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        Registro registro = new Registro();
        registro.setVisible(true);
        dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Login().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConectar;
    private javax.swing.JButton btnValClave;
    private javax.swing.JButton btnValCorreo;
    private javax.swing.JButton btnValUsuario;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
