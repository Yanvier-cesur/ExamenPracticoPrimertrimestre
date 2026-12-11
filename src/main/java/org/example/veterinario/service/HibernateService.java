package org.example.veterinario.service;

import org.example.veterinario.config.HibernateUtil;
import org.example.veterinario.model.Mascota;
import org.example.veterinario.model.Visita;
import org.example.veterinario.model.VisitaCaraDTO;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HibernateService {

    // Guardar una mascota nueva junto con sus visitas en una sola operación
    public void guardarMascotaConVisitas(Mascota mascota) {
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            // Aseguramos la relación bidireccional antes de persistir
            if (mascota.getVisitas() != null) {
                for (Visita v : mascota.getVisitas()) {
                    v.setMascota(mascota);
                }
            }
            session.persist(mascota);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
    // Ver la ficha completa de una mascota con todas sus visitas (evitando N+1 con JOIN FETCH)
    public Optional<Mascota> buscarFichaCompleta(int mascotaId) {
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Mascota mascota = session.createQuery(
                            "SELECT m FROM Mascota m LEFT JOIN FETCH m.visitas WHERE m.id = :id",
                            Mascota.class)
                    .setParameter("id", mascotaId)
                    .uniqueResult();
            tx.commit();
            return Optional.ofNullable(mascota);
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
    // Mover una visita de su mascota original a otra mascota conservando fecha, motivo e importe
    public void moverVisita(int visitaId, int nuevaMascotaId) {
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Visita visita = session.find(Visita.class, visitaId);
            if (visita == null) {
                throw new IllegalArgumentException("No existe la visita con id: " + visitaId);
            }

            Mascota nuevaMascota = session.find(Mascota.class, nuevaMascotaId);
            if (nuevaMascota == null) {
                throw new IllegalArgumentException("No existe la mascota destino con id: " + nuevaMascotaId);
            }

            Mascota mascotaOriginal = visita.getMascota();
            if (mascotaOriginal != null) {
                mascotaOriginal.removeVisita(visita);
            }
            nuevaMascota.addVisita(visita);

            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
    // Listar visitas cuyo importe supere un importe dado, ordenadas de mayor a menor importe
    public List<VisitaCaraDTO> visitasCaras(BigDecimal importeMinimo) {
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            List<VisitaCaraDTO> resultado = session.createQuery("""
                            SELECT new org.example.veterinario.model.VisitaCaraDTO(
                                v.fecha, v.motivo, v.importe, m.nombre, m.nombreDueno
                            )
                            FROM Visita v
                            JOIN v.mascota m
                            WHERE v.importe > :minimo
                            ORDER BY v.importe DESC
                            """, VisitaCaraDTO.class)
                    .setParameter("minimo", importeMinimo)
                    .getResultList();
            tx.commit();
            return resultado;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}