package DAO;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CandidatoDAO {

    /**
     * Registra un candidato solo si la elección existe y está en estado BORRADOR.
     */
    public String registrarCandidato(int idEleccion, String nombre, String descripcion) throws SQLException {
        String sqlCheck = "SELECT estado FROM elecciones WHERE id_eleccion = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
            psCheck.setInt(1, idEleccion);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (!rs.next()) {
                    return "ERROR|ELECCION_NO_EXISTE";
                }
                String estado = rs.getString("estado");
                if (!"BORRADOR".equals(estado)) {
                    return "ERROR|SOLO_EN_BORRADOR";
                }
            }
        }

        String sql = "INSERT INTO candidatos (eleccion_id, nombre, descripcion) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEleccion);
            ps.setString(2, nombre);
            ps.setString(3, descripcion);
            return ps.executeUpdate() > 0 ? "OK" : "ERROR|NO_INSERTADO";
        }
    }

    /**
     * Devuelve filas formateadas como: idCandidato;nombre;descripcion
     */
    public List<String> listarCandidatosPorEleccion(int idEleccion) throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT id_candidato, nombre, descripcion FROM candidatos WHERE eleccion_id = ? ORDER BY id_candidato ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEleccion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_candidato");
                    String nombre = rs.getString("nombre").replace(";", ",").replace("|", "/");
                    String desc = rs.getString("descripcion");
                    desc = (desc == null) ? "" : desc.replace(";", ",").replace("|", "/").replace("\n", " ");
                    lista.add(id + ";" + nombre + ";" + desc);
                }
            }
        }
        return lista;
    }

    public String eliminarCandidato(int idCandidato) throws SQLException {
        String sqlCheck = "SELECT e.estado FROM candidatos c "
                        + "JOIN elecciones e ON c.eleccion_id = e.id_eleccion "
                        + "WHERE c.id_candidato = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
            psCheck.setInt(1, idCandidato);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (!rs.next()) {
                    return "ERROR|CANDIDATO_NO_EXISTE";
                }
                if (!"BORRADOR".equals(rs.getString("estado"))) {
                    return "ERROR|SOLO_EN_BORRADOR";
                }
            }
        }

        String sql = "DELETE FROM candidatos WHERE id_candidato = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCandidato);
            return ps.executeUpdate() > 0 ? "OK" : "ERROR|NO_ELIMINADO";
        }
    }
}
