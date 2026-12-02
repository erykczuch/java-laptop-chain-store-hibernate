package com.agh.model;

import com.agh.dao.BranchDao;
import com.agh.model.exception.BranchFullException;
import com.agh.model.exception.LaptopNotFoundException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StoreManager {
    private final BranchDao branchDao;
    public Map<String, Branch> branches = new HashMap<>();

    public StoreManager(BranchDao branchDao) {
        this.branchDao = branchDao;
        List<Branch> branchList = branchDao.findAll();
        for (Branch branch : branchList){
            branches.put(branch.branchName, branch);
        }
    }

    public void addBranch(String name, int capacity){
        Branch branch = new Branch(name, capacity);
        branches.put(name, branch);
        branchDao.save(branch);
    }
    public void removeBranch(String name){
        Branch branch = branches.get(name);
        if(branch == null)
            return;
        branches.remove(name);
        branchDao.delete(branch);
    }
    List<Branch> findEmpty(){
        List<Branch> emptyBranches = new ArrayList<>();
        for (Branch b : branches.values()){
            if(b.laptopList.size() == 0)
                emptyBranches.add(b);
        }
        return emptyBranches;
    }
    public void summary(){
        for (Branch b : branches.values()){
            System.out.println("Branch name: " + b.branchName);
            System.out.println("Current capacity: " + ((double) b.laptopList.size() / b.maxCapacity) * 100 + "%");
        }
    }
    public void transferLaptop(Laptop laptop, String fromBranch, String toBranch)
            throws BranchFullException, LaptopNotFoundException {
        Branch from = branches.get(fromBranch);
        Branch to = branches.get(toBranch);
        if(from == null || to == null)
            return;
        boolean found = false;

        if(to.laptopList.size() >= to.maxCapacity)
            throw new BranchFullException("Branch is full");
        for (Laptop l : from.laptopList){
            if(l.serialNumber == laptop.serialNumber){
                found = true;
                break;
            }
        }
        if(!found)
            throw new LaptopNotFoundException("Laptop not found in the source branch");

        from.laptopList.remove(laptop);
        to.laptopList.add(laptop);
        laptop.setBranch(to);
        branchDao.update(from);
        branchDao.update(to);
    }
}
