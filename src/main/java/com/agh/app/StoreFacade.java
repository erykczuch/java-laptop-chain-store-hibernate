package com.agh.app;

import com.agh.model.Branch;
import com.agh.model.Laptop;
import com.agh.model.LaptopCondition;
import com.agh.model.StoreManager;
import com.agh.model.exception.BranchFullException;
import com.agh.model.exception.DuplicateLaptopException;
import com.agh.model.exception.InvalidPriceException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StoreFacade {
    StoreManager store;

    public StoreFacade(StoreManager store){
        this.store = store;
    }
    public Map<String, Branch> branches(){
        return store.branches;
    }
    public List<Laptop> laptops(Branch branch){
        return branch.laptopList;
    }
    public void addBranch(String name, int capacity){
        store.addBranch(name, capacity);
    }
    public void removeBranch(String branch){
        store.removeBranch(branch);
    }
    public void addLaptop(Branch branch, Laptop laptop) throws BranchFullException, DuplicateLaptopException {
        store.addLaptop(branch, laptop);
    }
    public void removeLaptop(Branch branch, Laptop laptop){
        store.removeLaptop(branch, laptop);
    }
    public void changeCondition(Branch branch, Laptop laptop, LaptopCondition condition){
        store.changeCondition(branch, laptop, condition);
    }
    public void changePrice(Branch branch, Laptop laptop, double price) throws InvalidPriceException {
        store.changePrice(branch, laptop, price);
    }
    public List<Branch> sortBranchesByLoad(boolean descending){
        List<Branch> sortedBranches = new ArrayList<>(store.branches.values());;
        boolean sorted = false;

        while(!sorted){
            sorted = true;
            for( int i = 0; i < sortedBranches.size() - 1; i++){
                if(descending){
                    if(sortedBranches.get(i).laptopList.size()/ (double) sortedBranches.get(i).maxCapacity <
                            sortedBranches.get(i+1).laptopList.size()/ (double) sortedBranches.get(i+1).maxCapacity){
                        Branch tempBranch = sortedBranches.get(i);
                        sortedBranches.set(i, sortedBranches.get(i+1));
                        sortedBranches.set(i+1, tempBranch);
                        sorted = false;
                    }
                }
                else{
                    if(sortedBranches.get(i).laptopList.size()/ (double) sortedBranches.get(i).maxCapacity >
                            sortedBranches.get(i+1).laptopList.size()/ (double) sortedBranches.get(i+1).maxCapacity){
                        Branch tempBranch = sortedBranches.get(i);
                        sortedBranches.set(i, sortedBranches.get(i+1));
                        sortedBranches.set(i+1, tempBranch);
                        sorted = false;
                    }
                }
            }
        }
        return sortedBranches;
    }
    public List<Laptop> filter(Branch branch, String text, LaptopCondition condition){
        List<Laptop> filteredLaptops = branch.searchPartial(text);

        for( int i = 0; i < filteredLaptops.size(); i++){
            if (condition != null && filteredLaptops.get(i).laptopCondition != condition) {
                filteredLaptops.remove(i);
                i--;
            }
        }
        return filteredLaptops;
    }
    public void reserveLaptop(Branch branch, Laptop laptop){
        store.reserveLaptop(branch, laptop);
    }
    public void cancelReservation(Branch branch, Laptop laptop){
        store.cancelReservation(branch, laptop);
    }
}
