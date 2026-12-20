package structure;
import model.ServiceRequest;

public class ServiceRequestQueue {
    private static class Node
    {
        private ServiceRequest serviceRequest;
        private Node next;

        Node(ServiceRequest serviceRequest)
        {
            this.serviceRequest = serviceRequest;
            next = null;
        }
    }

    private Node head;
    private int size;

    public ServiceRequestQueue()
    {
        head = null;
        size = 0;
    }

    public boolean isEmpty()
    {
        if (size == 0 || head == null)
        {
            return true;
        }
        return false;
    }

    public int getSize()
    {
        return size;
    }

    public void push(ServiceRequest serviceRequest)
    {
        Node newNode = new Node(serviceRequest);
        if (isEmpty() || serviceRequest.getUrgency().ordinal() > head.serviceRequest.getUrgency().ordinal())
        {
            newNode.next = head;
            head = newNode;
        }
        else
        {
            Node current = head;
            while (current.next != null && serviceRequest.getUrgency().ordinal() <= current.next.serviceRequest.getUrgency().ordinal())
            {
                current = current.next;
            }
            newNode.next = current.next;
            current.next = newNode;
        }
        size++;
    }

    public ServiceRequest pop()
    {
        if (isEmpty())
        {
            System.out.println("Nice Try.");
            return null;
        }
        ServiceRequest currentTopRequest = head.serviceRequest;
        head = head.next;
        size--;
        return currentTopRequest;
    }

    public ServiceRequest peek()
    {
        if (isEmpty())
        {
            System.out.println("Nice Try.");
            return null;
        }
        return head.serviceRequest;
    }

    public java.util.List<ServiceRequest> getAllRequests() {
        java.util.List<ServiceRequest> list = new java.util.ArrayList<>();
        Node current = head;
        while (current != null) {
            list.add(current.serviceRequest);
            current = current.next;
        }
        return list;
    }
}
