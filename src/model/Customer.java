package model;

public class Customer {
    private String name;
    private int id;
    private String password;
    private java.util.Map<String, Double> holdings = new java.util.HashMap<>();
    
    public Customer(String name,int id,String password){
        this.name = name;
        this.id = id;
        this.password = password;
    }
   
    public int getId(){
        return id;
    }
    
    public String getName(){
        return name;
    }

    public String getPassword(){
        return password;
    }

    public boolean checkPassword(String inputPassword) {
        return getPassword().equals(inputPassword);
    }

   
    public void printCustomer(){
        System.out.println("Customer Name: " + name + "\nCustomer Id: " + id);
    }

    public java.util.Map<String, Double> getHoldings() {
        return holdings;
    }

    public double getHolding(String assetCode) {
        return holdings.getOrDefault(assetCode, 0.0);
    }

    public void addHolding(String assetCode, double amount) {
        holdings.put(assetCode, getHolding(assetCode) + amount);
    }

    public boolean removeHolding(String assetCode, double amount) {
        double current = getHolding(assetCode);
        if (amount <= 0 || current < amount) {
            return false;
        }
        double updated = current - amount;
        if (updated < 1e-9) {
            holdings.remove(assetCode);
        } else {
            holdings.put(assetCode, updated);
        }
        return true;
    }
}
