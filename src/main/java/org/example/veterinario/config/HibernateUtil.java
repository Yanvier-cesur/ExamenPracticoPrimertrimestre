package org.example.veterinario.config;

import org.example.veterinario.model.Mascota;
import org.example.veterinario.model.Visita;
import org.hibernate.SessionFactory;
import org.hibernate.jpa.HibernatePersistenceConfiguration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory;

    static {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/veterinaria");
        String user = System.getenv().getOrDefault("DB_USER", "uma");
        String pass = System.getenv().getOrDefault("DB_PASS", "uma");

        sessionFactory = new HibernatePersistenceConfiguration("VeterinariaPU")
                .managedClass(Mascota.class)
                .managedClass(Visita.class)
                .jdbcUrl(url)
                .jdbcUsername(user)
                .jdbcPassword(pass)
                .property("hibernate.current_session_context_class", "thread")
                .property("hibernate.hbm2ddl.auto", "validate")
                .property("hibernate.show_sql", "false")
                .createEntityManagerFactory()
                .unwrap(SessionFactory.class);
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}