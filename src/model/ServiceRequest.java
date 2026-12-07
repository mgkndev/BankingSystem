package model;

import java.time.LocalDateTime;

public class ServiceRequest {
    private Customer customer;
    private String description;
    private Urgency urgency;
    private LocalDateTime requestTime;

    public ServiceRequest(Customer customer, String description, Urgency urgency)
    {
        this.customer = customer;
        this.description = description;
        this.urgency = urgency;
        requestTime = LocalDateTime.now();
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public void setUrgency(Urgency urgency) {
        this.urgency = urgency;
    }

    public LocalDateTime getRequestTime() {
        return requestTime;
    }

    public void printRequestInfo() {
        customer.printCustomer();
        System.out.println("Description   : " + description + "\nUrgency Level : " + urgency + "\nRequest Time  : " + requestTime);
    }
}
