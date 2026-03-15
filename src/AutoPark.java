import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import java.io.*;
import java.util.Map;

public class AutoPark {
    private String name;
    private List<Item> items;
    private HashMap<String, Customer> customers;

    public AutoPark(String n) {
        this.name = n;
        this.items = new ArrayList<>();
        this.customers = new HashMap<>();
    }

    public List<Item> getItems() { return this.items; }

    public boolean addItem(Item item) {
        for (Item existingItem : items) {
            if (existingItem.toString().equals(item.toString())) {
                return false;
            }
        }
        items.add(item);
        return true;
    }

    public boolean registerCustomer(Customer customer) {
        if (customers.containsKey(customer.getName())) {
            return false;
        }
        customers.put(customer.getName(), customer);
        return true;
    }

    public List<Customer> getCustomers() {
        return new ArrayList<>(customers.values());
    }

    public List<Item> searchItems(String x) {
        List<Item> matchingItems = new ArrayList<>();
        String searchQuery = x.toLowerCase(); // Convert search query to lowercase for case-insensitive comparison

        for (Item item : items) {
            if (item.toString().toLowerCase().contains(searchQuery)) {
                matchingItems.add(item);
            }
        }
        return matchingItems;
    }

    public List<Item> searchItems(String x, double minPrice, double maxPrice) {
        List<Item> matchingItems = new ArrayList<>();
        String searchQuery = x.toLowerCase();

        for (Item item : items) {
            double price = item.getPrice();
            boolean priceInRange = (minPrice < 0 || price >= minPrice) && (maxPrice < 0 || price <= maxPrice);

            if (item.toString().toLowerCase().contains(searchQuery) && priceInRange) {
                matchingItems.add(item);
            }
        }
        return matchingItems;
    }

    public boolean addStock(Item anItem, int amount) {
        if (anItem == null || amount <= 0) {
            return false;
        }

        for (Item item : items) {
            if (item.toString().equals(anItem.toString())) {
                int newQuantity = item.getInvQuantity() + amount;
                item.setInvQuantity(newQuantity);
                return true;
            }
        }
        return false;
    }

    public boolean sellItem(Item anItem, Customer c, int amount) {
        if (anItem == null || c == null || amount <= 0) { return false;}

        // Check if the customer exists, the item exists in the park, and is enough inventory
        if (!customers.containsKey(c.getName())) { return false; }
        if (!items.contains(anItem)) { return false; }
        if (anItem.getInvQuantity() < amount) { return false; }

        // Update the inventory and sales
        anItem.setInvQuantity(anItem.getInvQuantity() - amount);
        anItem.setSoldQuantity(anItem.getSoldQuantity() + amount);
        c.addPurchase(anItem, amount);

        return true;
    }

    public List<Item> getXPopularItems(int x) {
        // If x is less than or equal to 0, return an empty list
        if (x <= 0) { return new ArrayList<>(); }

        List<Item> sortedItems = new ArrayList<>(items);
        Collections.sort(sortedItems, (item1, item2) -> Integer.compare(item2.getSoldQuantity(), item1.getSoldQuantity()));

        if (x >= sortedItems.size()) { return sortedItems; }

        return sortedItems.subList(0, x);
    }

    public boolean saveToFile(String filename) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(items);

            out.writeObject(customers);

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static AutoPark loadFromFile(String filename) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            List<Item> loadedItems = (List<Item>) in.readObject();

            Map<String, Customer> loadedCustomers = (Map<String, Customer>) in.readObject();

            AutoPark loadedPark = new AutoPark("");
            for (Item item : loadedItems) {
                loadedPark.addItem(item);
            }
            for (Customer customer : loadedCustomers.values()) {
                loadedPark.registerCustomer(customer);
            }

            return loadedPark;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
