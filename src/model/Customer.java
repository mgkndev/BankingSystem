package model;

public class Customer {
    private String name;
    private int id;
    private String password;
    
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

    private String getPassword(){
        return password;
    }

    public boolean checkPassword(String inputPassword) {
        return getPassword().equals(inputPassword);
    }

   
    public void printCustomer(){
        System.out.println("Customer Name: " + name + "\nCustomer Id: " + id);
    }
}
