package DAO;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PadronDAO {

    /**
     * Asigna un usuario al padrón de una elección (solo si la elección no está CERRADA/PUBLICADA).
     */
    public String asignarVotante(int idEleccion, int idUsuario) throws SQLException {
        String sqlCheck = "SELECT estado FROM elecciones WHERE id_eleccion = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sqlCheck)) {
            ps.setInt(1, idEleccion);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "ERROR|ELECCION_NO_EXISTE";
                }
                String estado = rs.getString("estado");
                if ("CERRADA".equals(estado) || "PUBLICADA".equals(estado)) {
                    return "ERROR|ELECCION_FINALIZADA";
                }
            }
        }

        String sql = "INSERT INTO padron (usuario_id, eleccion_id, voto_emitido) VALUES (?, ?, FALSE)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idEleccion);
            return ps.executeUpdate() > 0 ? "OK" : "ERROR|NO_ASIGNADO";
        }
    }

    /**
     * Lista los votantes asignados a una elección: idPadron;idUsuario;usuario;correo;votoEmitido
     */
    public List<String> listarPadronPorEleccion(int idEleccion) throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT p.id_padron, u.id_usuario, u.usuario, u.correo, p.voto_emitido "
                   + "FROM padron p "
                   + "JOIN usuario u ON p.usuario_id = u.id_usuario "
                   + "WHERE p.eleccion_id = ? "
                   + "ORDER BY u.usuario ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEleccion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idPadron = rs.getInt("id_padron");
                    int idUsuario = rs.getInt("id_usuario");
                    String usuario = rs.getString("usuario");
                    String correo = rs.getString("correo");
                    boolean voto = rs.getBoolean("voto_emitido");
                    lista.add(idPadron + ";" + idUsuario + ";" + usuario + ";" + correo + ";" + (voto ? "YA VOTO" : "PENDIENTE"));
                }
            }
        }
        return lista;
    }

    /**
     * Quita a un votante del padrón solo si aún no ha votado.
     */
    public String removerDelPadron(int idPadron) throws SQLException {
        String sqlCheck = "SELECT voto_emitido FROM padron WHERE id_padron = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sqlCheck)) {
            ps.setInt(1, idPadron);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "ERROR|NO_EXISTE";
                }
                if (rs.getBoolean("voto_emitido")) {
                    return "ERROR|YA_EMITIO_VOTO";
                }
            }
        }

        String sql = "DELETE FROM padron WHERE id_padron = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPadron);
            return ps.executeUpdate() > 0 ? "OK" : "ERROR|NO_ELIMINADO";
        }
    }
}
