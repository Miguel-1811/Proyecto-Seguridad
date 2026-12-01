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
}
