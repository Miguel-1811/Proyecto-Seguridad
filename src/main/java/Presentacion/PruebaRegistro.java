/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Presentacion;
import DAO.UsuarioDAO;
import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import org.mindrot.jbcrypt.BCrypt;
/**
 *
 * @author urias
 */
public class PruebaRegistro {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        String usuario = "AdminVotaciones";
        String correo = "admin@potros.itson.edu.mx";

        // Cambiar por una contraseña segura de prueba
        String clave = "AdminSeguridad123!";

        String sql = "INSERT INTO usuario "
                + "(usuario, correo, clave_hash, rol) "
                + "VALUES (?, ?, ?, 'ADMINISTRADOR')";

        String hash = BCrypt.hashpw(
                clave,
                BCrypt.gensalt(12)
        );

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, correo);
            ps.setString(3, hash);

            ps.executeUpdate();

            System.out.println(
                    "ADMINISTRADOR CREADO CORRECTAMENTE"
            );

        } catch (Exception ex) {
            System.out.println("No fue posible crear el administrador: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
}
