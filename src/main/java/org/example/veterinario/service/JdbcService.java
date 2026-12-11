package org.example.veterinario.service;

import org.example.veterinario.config.DatabaseConfig;
import org.example.veterinario.model.Mascota;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class JdbcService {
    // Importe total facturado por cada mascota, identificada por su id
    public Map<Integer, BigDecimal> facturacionPorMascota() throws SQLException {
        String sql = """
            SELECT m.id, COALESCE(SUM(v.importe), 0.00) AS total
            FROM mascota m
            LEFT JOIN visita v ON m.id = v.mascota_id
            GROUP BY m.id
            ORDER BY m.id
            """;

        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                facturacion.put(rs.getInt("id"), rs.getBigDecimal("total"));
            }
        }
        return facturacion;
    }
    // Importar mascotas del JSON insertando solo las que no existan
    public int importarMascotas(List<Mascota> mascotas) throws SQLException {
        String sqlCheck = "SELECT COUNT(*) FROM mascota WHERE nombre = ? AND nombre_dueno = ?";
        String sqlInsert = """
                INSERT INTO mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        int insertadas = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck);
             PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {

            for (Mascota m : mascotas) {
                psCheck.setString(1, m.getNombre());
                psCheck.setString(2, m.getNombreDueno());

                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        psInsert.setString(1, m.getNombre());
                        psInsert.setString(2, m.getEspecie());
                        psInsert.setDate(3, m.getFechaNacimiento() != null ? Date.valueOf(m.getFechaNacimiento()) : null);
                        psInsert.setString(4, m.getNombreDueno());
                        psInsert.setString(5, m.getTelefonoDueno());
                        psInsert.setDate(6, m.getUltimaVisita() != null ? Date.valueOf(m.getUltimaVisita()) : null);

                        psInsert.executeUpdate();
                        insertadas++;
                    }
                }
            }
        }
        return insertadas;
    }
    // Registrar visita y actualizar ultima_visita de forma atómica
    public void registrarVisita(int mascotaId, LocalDate fecha, String motivo, BigDecimal importe) throws SQLException {
        String sqlInsertVisita = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";
        String sqlUpdateMascota = "UPDATE mascota SET ultima_visita = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psVisita = conn.prepareStatement(sqlInsertVisita);
                 PreparedStatement psMascota = conn.prepareStatement(sqlUpdateMascota)) {

                // Insertar la visita
                psVisita.setDate(1, Date.valueOf(fecha));
                psVisita.setString(2, motivo);
                psVisita.setBigDecimal(3, importe);
                psVisita.setInt(4, mascotaId);
                psVisita.executeUpdate();

                // Actualizar ultima_visita de la mascota
                psMascota.setDate(1, Date.valueOf(fecha));
                psMascota.setInt(2, mascotaId);
                int filasAfectadas = psMascota.executeUpdate();

                if (filasAfectadas == 0) {
                    throw new SQLException("No existe ninguna mascota con id: " + mascotaId);
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}