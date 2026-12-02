package com.agh.dao;

import com.agh.model.Branch;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class BranchDao {
    private final SessionFactory sessionFactory;

    public BranchDao(SessionFactory sessionFactory){
        this.sessionFactory = sessionFactory;
    }

    public Branch findById(int branchId){
        try (Session session = sessionFactory.openSession()) {
            return session.find(Branch.class, branchId);
        }
    }

    public void save(Branch branch){
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(branch);
            transaction.commit();
        }
    }

    public List<Branch> findAll(){
        try(Session session = sessionFactory.openSession()){
            return session.createQuery("FROM Branch", Branch.class).list();
        }
    }

    public void delete(Branch branch){
        try(Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();
            session.remove(branch);
            transaction.commit();
        }
    }

    public void update(Branch branch){
        try(Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();
            session.merge(branch);
            transaction.commit();
        }
    }

}
