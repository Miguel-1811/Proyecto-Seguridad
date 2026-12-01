package DAO;

import conexion.ConexionBD;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VotoDAO {

    public static final String HASH_GENESIS = "0000000000000000000000000000000000000000000000000000000000000000";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Genera el SHA-256 encadenado de un voto anónimo.
     * Fórmula: SHA256(idEleccion + "|" + idCandidato + "|" + fechaHoraStr + "|" + hashAnterior)
     */
    public static String calcularHashVoto(int idEleccion, int idCandidato, String fechaHoraStr, String hashAnterior) {
        try {
            String base = idEleccion + "|" + idCandidato + "|" + fechaHoraStr + "|" + hashAnterior;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(base.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error al calcular SHA-256", e);
        }
    }

    /**
     * Conteo de votos por candidato: idCandidato;nombreCandidato;totalVotos
     * (Incluye candidatos con 0 votos mediante LEFT JOIN)
     */
    public List<String> obtenerConteoPorEleccion(int idEleccion) throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT c.id_candidato, c.nombre, COUNT(v.id_voto) AS total "
                   + "FROM candidatos c "
                   + "LEFT JOIN votos v ON c.id_candidato = v.candidato_id AND v.eleccion_id = c.eleccion_id "
                   + "WHERE c.eleccion_id = ? "
                   + "GROUP BY c.id_candidato, c.nombre "
                   + "ORDER BY total DESC, c.id_candidato ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEleccion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(rs.getInt("id_candidato") + ";"
                            + rs.getString("nombre").replace(";", ",") + ";"
                            + rs.getInt("total"));
                }
            }
        }
        return lista;
    }

    /**
     * Lista pública de hashes emitidos: idVoto;fechaHora;hashVoto;hashAnterior
     */
    public List<String> listarHashesPorEleccion(int idEleccion) throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT id_voto, fecha_hora, hash_voto, hash_anterior "
                   + "FROM votos WHERE eleccion_id = ? ORDER BY id_voto ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEleccion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String fh = rs.getTimestamp("fecha_hora").toLocalDateTime().format(FMT);
                    lista.add(rs.getLong("id_voto") + ";"
                            + fh + ";"
                            + rs.getString("hash_voto") + ";"
                            + rs.getString("hash_anterior"));
                }
            }
        }
        return lista;
    }

    /**
     * Recorre toda la cadena de votos de una elección recalculando los SHA-256
     * para detectar si algún registro fue alterado o borrado en la base de datos.
     */
    public String verificarIntegridadCadena(int idEleccion) throws SQLException {
        String sql = "SELECT id_voto, candidato_id, fecha_hora, hash_voto, hash_anterior "
                   + "FROM votos WHERE eleccion_id = ? ORDER BY id_voto ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEleccion);
            try (ResultSet rs = ps.executeQuery()) {
                String hashEsperadoAnterior = HASH_GENESIS;
                int contador = 0;

                while (rs.next()) {
                    contador++;
                    long idVoto = rs.getLong("id_voto");
                    int idCandidato = rs.getInt("candidato_id");
                    String fh = rs.getTimestamp("fecha_hora").toLocalDateTime().format(FMT);
                    String hashGuardado = rs.getString("hash_voto");
                    String hashAnteriorGuardado = rs.getString("hash_anterior");

                    // 1. Verificar enlace con el voto previo
                    if (!hashEsperadoAnterior.equals(hashAnteriorGuardado)) {
                        return "CORRUPTA|Ruptura de enlace en voto ID " + idVoto;
                    }

                    // 2. Recalcular el SHA-256 del voto actual
                    String hashRecalculado = calcularHashVoto(idEleccion, idCandidato, fh, hashAnteriorGuardado);
                    if (!hashRecalculado.equals(hashGuardado)) {
                        return "CORRUPTA|Alteracion detectada en voto ID " + idVoto;
                    }

                    hashEsperadoAnterior = hashGuardado;
                }

                if (contador == 0) {
                    return "INTEGRA|Sin votos registrados aun (0 registros verificados).";
                }
                return "INTEGRA|Cadena verificada correctamente (" + contador + " votos integros).";
            }
        }
    }

    /**
     * Consulta los últimos 100 eventos de la tabla bitacora: idEvento;fechaHora;usuario;evento;descripcion
     */
    public List<String> listarBitacora() throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT id_evento, fecha_hora, usuario, evento, descripcion "
                   + "FROM bitacora ORDER BY id_evento DESC LIMIT 100";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String fh = rs.getTimestamp("fecha_hora").toLocalDateTime().format(FMT);
                String usr = rs.getString("usuario");
                usr = (usr == null) ? "SISTEMA" : usr;
                String ev = rs.getString("evento").replace(";", ",");
                String desc = rs.getString("descripcion");
                desc = (desc == null) ? "" : desc.replace(";", ",").replace("|", "/").replace("\n", " ");
                lista.add(rs.getLong("id_evento") + ";" + fh + ";" + usr + ";" + ev + ";" + desc);
            }
        }
        return lista;
    }
}
