/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author urias
 */
public class ConexionBD {
    private static final String URL =
            "jdbc:mysql://localhost:3306/votacion"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City";

    private static final String USUARIO = "root";

    // Coloca aquí la contraseña de tu MySQL
    private static final String CLAVE = "contra";

    public static Connection conectar() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USUARIO,
                CLAVE
        );
    }

    public static void probarConexion() {

        try (Connection conexion = conectar()) {

            System.out.println("================================");
            System.out.println("CONEXION MYSQL EXITOSA");
            System.out.println("Base de datos: votacion");
            System.out.println("================================");

        } catch (SQLException ex) {

            System.out.println("ERROR AL CONECTAR CON MYSQL");
            System.out.println(ex.getMessage());
        }
    }
}
