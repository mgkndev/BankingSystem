package service;

import model.Admin;
import model.Customer;

public class AuthService {
    private static final Admin admin = new Admin();
    private static Customer currentCustomer = null;
    private static boolean isAdmin = false;

    public boolean login(int customerid, String password) {
        logout();
        Customer c = CreateCustomer.getCustomers().get(customerid);
        if (c == null || !c.checkPassword(password)) {
            System.out.println("no");
            return false;
        }
        currentCustomer = c;
        return true;
    }

    public boolean login(String adminName, String adminPassword) {
        logout();
        if (admin.getName().equals(adminName) && admin.getPassword().equals(adminPassword)) {
            isAdmin = true;
            return true;
        }
        System.out.println("no");
        return false;
    }

    public void logout() {
        currentCustomer = null;
        isAdmin = false;
    }

    public static Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public static boolean isAdmin() {
        return isAdmin;
    }
}
