package org.example.veterinario;

import org.example.veterinario.config.DatabaseConfig;
import org.example.veterinario.config.HibernateUtil;
import org.example.veterinario.model.Mascota;
import org.example.veterinario.model.Visita;
import org.example.veterinario.model.VisitaCaraDTO;
import org.example.veterinario.service.FicherosService;
import org.example.veterinario.service.HibernateService;
import org.example.veterinario.service.JdbcService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();
        JdbcService jdbcService = new JdbcService();
        HibernateService hibernateService = new HibernateService();

        try {
            // ================= SERVICIO DE FICHEROS =================
            System.out.println("=== H1: leerMascotas ===");
            List<Mascota> mascotasJson = ficherosService.leerMascotas(Path.of("mascotas.json"));
            System.out.println("Mascotas cargadas desde JSON: " + mascotasJson.size());

            System.out.println("\n=== H2: generarAgenda ===");
            // Día con visita (2026-05-18 -> Milo)
            ficherosService.generarAgenda(mascotasJson, LocalDate.of(2026, 5, 18), Path.of("agenda_2026-05-18.txt"));
            // Día sin visitas (2026-12-25)
            ficherosService.generarAgenda(mascotasJson, LocalDate.of(2026, 12, 25), Path.of("agenda_2026-12-25.txt"));
            System.out.println("Ficheros de agenda generados correctamente.");

            // ================= SERVICIO JDBC =================
            System.out.println("\n=== H3: importarMascotas ===");
            int primeraEjecucion = jdbcService.importarMascotas(mascotasJson);
            int segundaEjecucion = jdbcService.importarMascotas(mascotasJson);
            System.out.println("1ª ejecución (insertadas): " + primeraEjecucion);
            System.out.println("2ª ejecución (insertadas): " + segundaEjecucion);

            System.out.println("\n=== H4: registrarVisita ===");
            // Registramos visitas para Luna (id=1) y Milo (id=2)
            jdbcService.registrarVisita(1, LocalDate.of(2026, 10, 10), "Vacuna rabia", new BigDecimal("40.00"));
            jdbcService.registrarVisita(2, LocalDate.of(2026, 11, 15), "Analítica completa", new BigDecimal("85.50"));
            System.out.println("Visitas registradas y ultima_visita actualizada.");

            System.out.println("\n=== H5: facturacionPorMascota ===");
            Map<Integer, BigDecimal> facturacion = jdbcService.facturacionPorMascota();
            facturacion.forEach((id, total) -> System.out.println("Mascota ID " + id + " -> Total facturado: " + total + " €"));

            // ================= SERVICIO HIBERNATE =================
            System.out.println("\n=== H6: guardarMascotaConVisitas ===");
            Mascota nuevaMascota = new Mascota(
                    "Thor",
                    "Perro",
                    LocalDate.of(2024, 1, 10),
                    "Laura Sánchez",
                    "699112233",
                    LocalDate.of(2026, 12, 1)
            );
            nuevaMascota.addVisita(new Visita(LocalDate.of(2026, 6, 15), "Desparasitación", new BigDecimal("30.00")));
            nuevaMascota.addVisita(new Visita(LocalDate.of(2026, 12, 1), "Cirugía menor", new BigDecimal("150.00")));

            hibernateService.guardarMascotaConVisitas(nuevaMascota);
            System.out.println("Mascota nueva guardada con ID: " + nuevaMascota.getId());

            System.out.println("\n=== H7: buscarFichaCompleta ===");
            hibernateService.buscarFichaCompleta(nuevaMascota.getId()).ifPresent(m -> {
                System.out.println("Ficha de " + m.getNombre() + " (" + m.getEspecie() + ") - Dueño: " + m.getNombreDueno());
                m.getVisitas().forEach(v -> System.out.println("  * " + v.getFecha() + " | " + v.getMotivo() + " | " + v.getImporte() + " €"));
            });

            System.out.println("\n=== H8: moverVisita ===");
            // Movemos la visita con id=1 (que estaba en Luna, id=1) a Milo (id=2)
            hibernateService.moverVisita(1, 2);
            System.out.println("Visita ID 1 movida a la mascota ID 2.");

            System.out.println("\n=== H9: visitasCaras ===");
            List<VisitaCaraDTO> caras = hibernateService.visitasCaras(new BigDecimal("35.00"));
            caras.forEach(dto -> System.out.println(
                    dto.fecha() + " | " + dto.motivo() + " | " + dto.importe() + " € | Mascota: " + dto.nombreMascota() + " (" + dto.nombreDueno() + ")"
            ));

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            HibernateUtil.shutdown();
            DatabaseConfig.close();
        }
    }
}