package org.example.veterinario.service;

import org.example.veterinario.model.Mascota;
import org.example.veterinario.model.Visita;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class FicherosService {

    private final ObjectMapper mapper;

    public FicherosService() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    // Cargar mascotas.json en memoria
    public List<Mascota> leerMascotas(Path rutaJson) throws IOException {
        return mapper.readValue(rutaJson.toFile(), new TypeReference<List<Mascota>>() {});
    }

    // Record auxiliar interno para ordenar fácilmente por nombre de mascota
    private record LineaAgenda(String nombreMascota, String motivo) {}

    // Guardar en fichero de texto la agenda de un día concreto
    public void generarAgenda(List<Mascota> mascotas, LocalDate fecha, Path rutaSalida) throws IOException {
        List<LineaAgenda> citasDelDia = mascotas.stream()
                .flatMap(m -> m.getVisitas().stream()
                        .filter(v -> fecha.equals(v.getFecha()))
                        .map(v -> new LineaAgenda(m.getNombre(), v.getMotivo())))
                .sorted(Comparator.comparing(LineaAgenda::nombreMascota))
                .toList();

        try (BufferedWriter writer = Files.newBufferedWriter(rutaSalida, StandardCharsets.UTF_8)) {
            writer.write("AGENDA DEL DÍA: " + fecha);
            writer.newLine();
            writer.write("----------------------------------------");
            writer.newLine();

            if (citasDelDia.isEmpty()) {
                writer.write("No hay visitas programadas para esta fecha.");
                writer.newLine();
            } else {
                for (LineaAgenda cita : citasDelDia) {
                    writer.write("- " + cita.nombreMascota() + ": " + cita.motivo());
                    writer.newLine();
                }
            }
        }
    }
}