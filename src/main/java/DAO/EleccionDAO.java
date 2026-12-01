package DAO;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EleccionDAO {

    public boolean crearEleccion(String nombre, String descripcion) throws SQLException {
        String sql = "INSERT INTO elecciones (nombre, descripcion, estado) VALUES (?, ?, 'BORRADOR')";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Devuelve filas formateadas como: id;nombre;descripcion;estado
     */
    public List<String> listarElecciones() throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT id_eleccion, nombre, descripcion, estado FROM elecciones ORDER BY id_eleccion DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_eleccion");
                String nombre = rs.getString("nombre").replace(";", ",").replace("|", "/");
                String desc = rs.getString("descripcion");
                desc = (desc == null) ? "" : desc.replace(";", ",").replace("|", "/").replace("\n", " ");
                String estado = rs.getString("estado");
                lista.add(id + ";" + nombre + ";" + desc + ";" + estado);
            }
        }
        return lista;
    }

    public String obtenerEstado(int idEleccion) throws SQLException {
        String sql = "SELECT estado FROM elecciones WHERE id_eleccion = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEleccion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("estado");
                }
            }
        }
        return null;
    }

    /**
     * Valida la máquina de estados:
     * BORRADOR -> ABIERTA (asigna fecha_inicio = NOW())
     * ABIERTA  -> CERRADA (asigna fecha_fin = NOW())
     * CERRADA  -> PUBLICADA
     */
    public String cambiarEstado(int idEleccion, String nuevoEstado) throws SQLException {
        String estadoActual = obtenerEstado(idEleccion);
        if (estadoActual == null) {
            return "ERROR|ELECCION_NO_EXISTE";
        }

        boolean transicionValida =
                ("BORRADOR".equals(estadoActual) && "ABIERTA".equals(nuevoEstado)) ||
                ("ABIERTA".equals(estadoActual) && "CERRADA".equals(nuevoEstado)) ||
                ("CERRADA".equals(estadoActual) && "PUBLICADA".equals(nuevoEstado));

        if (!transicionValida) {
            return "ERROR|TRANSICION_INVALIDA_" + estadoActual + "_A_" + nuevoEstado;
        }

        String sql;
        if ("ABIERTA".equals(nuevoEstado)) {
            sql = "UPDATE elecciones SET estado = ?, fecha_inicio = NOW() WHERE id_eleccion = ?";
        } else if ("CERRADA".equals(nuevoEstado)) {
            sql = "UPDATE elecciones SET estado = ?, fecha_fin = NOW() WHERE id_eleccion = ?";
        } else {
            sql = "UPDATE elecciones SET estado = ? WHERE id_eleccion = ?";
        }

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idEleccion);
            return ps.executeUpdate() > 0 ? "OK" : "ERROR|NO_ACTUALIZADO";
        }
    }
}
