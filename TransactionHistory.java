package structure;
import model.Transaction;

public class TransactionHistory {
    private Node head = null;
    private int size = 0;
    
    public int getSize() {
        return size;
    }

    public boolean isEmpty(){
        if(head == null){return true;}
        else return false;
    }

    public void addTransaction(Transaction transaction){
        Node a = new Node(transaction);
        if(isEmpty()){
            head = a;
            size++;
            return;
        }
        Node current = head;
        while(current.getNext() != null){
            current = current.getNext();
        }
        current.setNext(a);
        size++;
    }

    public void printTransactionHistory(){
        Node current = head;
        int i = 1;
        while(current != null){
            System.out.println("Transaction " + i + ":");
            current.getTransaction().printTransaction();
            current = current.getNext();
            i++;
        }
    }

    public Node getHead() {
        return head;
    }
}
