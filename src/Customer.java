import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Customer implements Serializable {
    private String name;
    private double totalSpent;
    private Map<Item, Integer> purchaseHistory;

    public Customer(String name) {
        this.name = name;
        this.totalSpent = 0.0;
        this.purchaseHistory = new HashMap<>();
    }

    public String toString() {
        return name + " has spent $" + totalSpent;
    }

    public void printPurchaseHistory() {
        if (purchaseHistory.isEmpty()) {
            System.out.println("Customer didn't purchase anything");
        } else {
            for (Map.Entry<Item, Integer> entry : purchaseHistory.entrySet()) {
                Item item = entry.getKey();
                int quantity = entry.getValue();
                System.out.println(quantity + " x " + item.toString() +
                        " (price $" + item.getPrice() + " each, " +
                        item.getInvQuantity() + " in stock, " + item.getSoldQuantity() + " sold)");
            }
        }
    }

    public void addPurchase(Item item, int amount) {
        // Add the item to the purchase history or update if already exists
        purchaseHistory.put(item, purchaseHistory.getOrDefault(item, 0) + amount);

        totalSpent += item.getPrice() * amount;
    }

    public String getName() {return name;}
}
