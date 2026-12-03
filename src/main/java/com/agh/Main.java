package com.agh;

import com.agh.app.DataGenerator;
import com.agh.app.StoreFacade;
import com.agh.app.config.HibernateUtil;
import com.agh.dao.BranchDao;
import com.agh.dao.LaptopDao;
import com.agh.model.StoreManager;
import com.agh.model.exception.BranchFullException;
import com.agh.model.exception.DuplicateLaptopException;
import com.agh.ui.StoreFrame;
import org.hibernate.SessionFactory;

import javax.swing.*;
import java.awt.*;

public class Main {
    static void main() throws BranchFullException, DuplicateLaptopException {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        BranchDao branchDao = new BranchDao(sessionFactory);
        //LaptopDao laptopDao = new LaptopDao(sessionFactory);

        StoreManager storeManager = new StoreManager(branchDao);
        if(storeManager.branches.isEmpty())
            new DataGenerator(storeManager);

        StoreFacade store = new StoreFacade(storeManager);
        StoreFrame frame = new StoreFrame(store);
        frame.setVisible(true);
    }
}
