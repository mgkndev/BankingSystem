package service;
import java.util.HashMap;
import model.Customer;

public class CreateCustomer {
    private static HashMap<Integer, Customer> customers = new HashMap<>();
    int customerCount = 0;

    public void create(String name, int id, String password){
        if(customers.containsKey(id)){
            System.out.println("Nice try (for real this time)");
            return;
        }
        Customer newCustomer = new Customer(name, id, password);
        customers.put(id, newCustomer);
        System.out.println("added customer with id: " + id);
        customerCount++;
    }

    public void deleteCustomer(int id){
        if(customers.containsKey(id)){
            customers.remove(id);
            System.out.println("Deleted customer with id: " + id);
            customerCount--;
            return;
        }
        System.out.println("No customer with such id found nice try man");
    }

    public static HashMap<Integer, Customer> getCustomers(){
        return customers;
    }
}
