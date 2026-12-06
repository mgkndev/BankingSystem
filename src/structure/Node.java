package structure;
import model.Transaction;

public class Node {
    private Transaction transaction;
    private Node next;

    public Node(Transaction transaction){
        this.transaction = transaction;
        next = null;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public Node getNext() {
        return next;
    }

    public void setNext(Node next) {
        this.next = next;
    }
     
}
