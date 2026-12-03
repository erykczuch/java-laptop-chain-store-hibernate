package com.agh.app.config;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class HibernateUtil {
    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {}

    private static SessionFactory buildSessionFactory() {
        StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml")
                .build();
        try {
        return new MetadataSources(standardRegistry)
                .addAnnotatedClass(com.agh.model.Branch.class)
                .addAnnotatedClass(com.agh.model.Laptop.class)
                .buildMetadata()
                .buildSessionFactory();
        } catch (Exception e) {
            StandardServiceRegistryBuilder.destroy(standardRegistry);
            throw new ExceptionInInitializerError("SessionFactory creation failed" + e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        if(SESSION_FACTORY != null)
            SESSION_FACTORY.close();
    }
}
