package com.agh.model;

import com.agh.dao.BranchDao;
import com.agh.model.exception.BranchFullException;
import com.agh.model.exception.DuplicateLaptopException;
import com.agh.model.exception.InvalidPriceException;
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

    public void addLaptop(Branch branch, Laptop laptop)
            throws BranchFullException, DuplicateLaptopException {
        Branch current = branches.get(branch.branchName);
        current.addLaptop(laptop);
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }

    public void removeLaptop(Branch branch, Laptop laptop) {
        Branch current = branches.get(branch.branchName);
        Laptop target = findLaptop(current, laptop);
        if (target == null)
            return;
        current.removeLaptop(target);
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }

    public void sellLaptop(Branch branch, Laptop laptop) {
        Branch current = branches.get(branch.branchName);
        Laptop target = findLaptop(current, laptop);
        if (target == null)
            return;
        current.sellLaptop(target);
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }
    public void changeCondition(Branch branch, Laptop laptop, LaptopCondition condition) {
        Branch current = branches.get(branch.branchName);
        Laptop target = findLaptop(current, laptop);
        if (target == null)
            return;
        current.changeCondition(target, condition);
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }
    public void changeYear(Branch branch, Laptop laptop, int year) {
        Branch current = branches.get(branch.branchName);
        Laptop target = findLaptop(current, laptop);
        if (target == null)
            return;
        current.changeYear(target, year);
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }

    public void changePrice(Branch branch, Laptop laptop, double price) throws InvalidPriceException {
        if (price < 0)
            throw new InvalidPriceException("Price cannot be negative");
        Branch current = branches.get(branch.branchName);
        Laptop target = findLaptop(current, laptop);
        if (target == null)
            return;
        target.price = price;
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }

    public void reserveLaptop(Branch branch, Laptop laptop) {
        Branch current = branches.get(branch.branchName);
        Laptop target = findLaptop(current, laptop);
        if (target == null)
            return;
        target.reserved = true;
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }

    public void cancelReservation(Branch branch, Laptop laptop) {
        Branch current = branches.get(branch.branchName);
        Laptop target = findLaptop(current, laptop);
        if (target == null)
            return;
        target.reserved = false;
        Branch updated = branchDao.update(current);
        branches.put(updated.branchName, updated);
    }

    private Laptop findLaptop(Branch branch, Laptop laptop) {
        for (Laptop candidate : branch.laptopList) {
            if (candidate.serialNumber == laptop.serialNumber)
                return candidate;
        }
        return null;
    }
}
