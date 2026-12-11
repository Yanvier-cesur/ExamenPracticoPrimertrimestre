package org.example.veterinario.service;

import org.example.veterinario.config.HibernateUtil;
import org.example.veterinario.model.Mascota;
import org.example.veterinario.model.Visita;
import org.hibernate.Session;
import org.hibernate.Transaction;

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
}