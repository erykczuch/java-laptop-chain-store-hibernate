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
            return session.createQuery(
                    "SELECT DISTINCT b FROM Branch b LEFT JOIN FETCH b.laptopList",
                    Branch.class
            ).list();
        }
    }

    public void delete(Branch branch){
        try(Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();
            Branch managed = session.createQuery(
                            "SELECT DISTINCT b FROM Branch b LEFT JOIN FETCH b.laptopList WHERE b.branchId = :id",
                            Branch.class)
                    .setParameter("id", branch.getBranchId())
                    .uniqueResult();
            if (managed != null)
                session.remove(managed);
            transaction.commit();
        }
    }

    public Branch update(Branch branch){
        try(Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();
            Branch merged = session.merge(branch);
            transaction.commit();
            return session.createQuery(
                            "SELECT DISTINCT b FROM Branch b LEFT JOIN FETCH b.laptopList WHERE b.branchId = :id",
                            Branch.class)
                    .setParameter("id", merged.getBranchId())
                    .uniqueResult();
        }
    }

}
