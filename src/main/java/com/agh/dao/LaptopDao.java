package com.agh.dao;

import com.agh.model.Laptop;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class LaptopDao {
    private final SessionFactory sessionFactory;

    public LaptopDao(SessionFactory sessionFactory){
        this.sessionFactory = sessionFactory;
    }

    public Laptop findById(int laptopId){
        try (Session session = sessionFactory.openSession()){
            return session.find(Laptop.class, laptopId);
        }
    }

    public void save(Laptop laptop){
        try (Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();
            session.persist(laptop);
            transaction.commit();
        }
    }
}
