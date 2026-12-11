package org.example.veterinario.service;

import org.example.veterinario.config.DatabaseConfig;
import org.example.veterinario.model.Mascota;

import java.sql.*;
import java.util.List;

public class JdbcService {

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
}