package model;

public class Customer {
    private String name;
    private int id;
    private String password;
    private java.util.Map<String, Double> holdings = new java.util.HashMap<>();
    private java.util.List<Bill> bills = new java.util.ArrayList<>();
    
    public Customer(String name,int id,String password){
        this.name = name;
        this.id = id;
        this.password = password;
        generateDefaultBills();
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

    public java.util.List<Bill> getBills() {
        if (bills.isEmpty()) {
            generateDefaultBills();
        }
        return bills;
    }

    public void generateDefaultBills() {
        java.util.Random rnd = new java.util.Random();
        bills.add(new Bill("BL-" + (1000 + rnd.nextInt(9000)), "Electricity", 450 + rnd.nextInt(400), java.time.LocalDate.now().plusDays(5)));
        bills.add(new Bill("BL-" + (1000 + rnd.nextInt(9000)), "Water", 180 + rnd.nextInt(200), java.time.LocalDate.now().plusDays(8)));
        bills.add(new Bill("BL-" + (1000 + rnd.nextInt(9000)), "Internet", 349.90, java.time.LocalDate.now().plusDays(12)));
        bills.add(new Bill("BL-" + (1000 + rnd.nextInt(9000)), "Natural Gas", 600 + rnd.nextInt(700), java.time.LocalDate.now().plusDays(3)));
        bills.add(new Bill("BL-" + (1000 + rnd.nextInt(9000)), "Mobile Phone", 275.00, java.time.LocalDate.now().plusDays(10)));
    }
}
