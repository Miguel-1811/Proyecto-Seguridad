/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import static java.util.Objects.hash;

import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author urias
 */
public class UsuarioDAO {

    public String autenticar(
            String usuario,
            String correo,
            String clave) throws SQLException {

        String sql = "SELECT clave_hash, rol "
                + "FROM usuario "
                + "WHERE usuario = ? AND correo = ?";

        try (Connection conexion = ConexionBD.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, correo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String hashGuardado
                            = rs.getString("clave_hash");

                    String rol
                            = rs.getString("rol");

                    if (hashGuardado != null
                            && BCrypt.checkpw(clave, hashGuardado)) {

                        return rol;
                    }
                }
            }
        }

        return null;
    }

    public boolean registrar(
            String usuario,
            String correo,
            String clave) throws SQLException {

        String sql = "INSERT INTO usuario "
                + "(usuario, correo, clave_hash, rol) "
                + "VALUES (?, ?, ?, 'VOTANTE')";

        String hash = BCrypt.hashpw(
                clave,
                BCrypt.gensalt(12)
        );

        try (Connection conexion = ConexionBD.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, correo);
            ps.setString(3, hash);

            return ps.executeUpdate() > 0;
        }
    }
    
    /**
     * Devuelve filas formateadas como: id;usuario;correo;rol;intentos;bloqueado
     */
    public java.util.List<String> listarUsuarios() throws SQLException {
        java.util.List<String> lista = new java.util.ArrayList<>();
        String sql = "SELECT id_usuario, usuario, correo, rol, intentos_fallidos, bloqueo_hasta "
                   + "FROM usuario ORDER BY id_usuario ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_usuario");
                String usr = rs.getString("usuario");
                String cor = rs.getString("correo");
                String rol = rs.getString("rol");
                int intentos = rs.getInt("intentos_fallidos");
                java.sql.Timestamp blq = rs.getTimestamp("bloqueo_hasta");
                String estadoBloqueo = (blq != null && blq.toLocalDateTime().isAfter(java.time.LocalDateTime.now()))
                        ? "BLOQUEADO" : "ACTIVO";
                lista.add(id + ";" + usr + ";" + cor + ";" + rol + ";" + intentos + ";" + estadoBloqueo);
            }
        }
        return lista;
    }

    public boolean desbloquearUsuario(int idUsuario) throws SQLException {
        String sql = "UPDATE usuario SET intentos_fallidos = 0, bloqueo_hasta = NULL WHERE id_usuario = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }
}
