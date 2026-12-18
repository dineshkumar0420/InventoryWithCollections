import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class InventoryWithCollections {

    // Represents one product in the inventory.
    static class Item {
        private final String code;
        private String name;
        private double price;
        private int quantity;

        Item(String code, String name, double price, int quantity) {
            this.code = code;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        String getCode() {
            return code;
        }

        String getName() {
            return name;
        }

        double getPrice() {
            return price;
        }

        int getQuantity() {
            return quantity;
        }

        void update(String name, double price, int quantity) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        @Override
        public String toString() {
            return String.format("%-12s %-22s Rs. %-10.2f %-8d",
                    code, name, price, quantity);
        }
    }

    // HashMap stores each item using its unique item code as the key.
    private final Map<String, Item> inventory = new HashMap<>();

    public void addOrUpdateItem(String code, String name, double price, int quantity) {
        if (code.trim().isEmpty() || name.trim().isEmpty()) {
            System.out.println("Item code and name cannot be empty.");
            return;
        }
        if (price < 0 || quantity < 0) {
            System.out.println("Price and quantity cannot be negative.");
            return;
        }

        Item existing = inventory.get(code);
        if (existing == null) {
            inventory.put(code, new Item(code, name, price, quantity));
            System.out.println("Item added successfully.");
        } else {
            existing.update(name, price, quantity);
            System.out.println("Existing item updated successfully.");
        }
    }

    public void displaySortedItems(String sortChoice) {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        List<Item> items = new ArrayList<>(inventory.values());
        Comparator<Item> comparator;

        switch (sortChoice.toLowerCase()) {
            case "name":
                comparator = Comparator.comparing(
                        Item::getName, String.CASE_INSENSITIVE_ORDER);
                break;
            case "price":
                comparator = Comparator.comparingDouble(Item::getPrice);
                break;
            case "quantity":
                comparator = Comparator.comparingInt(Item::getQuantity);
                break;
            default:
                System.out.println("Invalid sort option. Use name, price or quantity.");
                return;
        }

        items.sort(comparator);
        printItems(items);
    }

    public void printLowStockReport(int threshold) {
        if (threshold < 0) {
            System.out.println("Stock threshold cannot be negative.");
            return;
        }

        List<Item> lowStockItems = new ArrayList<>();
        for (Item item : inventory.values()) {
            if (item.getQuantity() <= threshold) {
                lowStockItems.add(item);
            }
        }

        lowStockItems.sort(Comparator.comparingInt(Item::getQuantity));

        System.out.println("\\n========== LOW-STOCK REPORT (quantity <= "
                + threshold + ") ==========");
        if (lowStockItems.isEmpty()) {
            System.out.println("No low-stock items found.");
        } else {
            printItems(lowStockItems);
        }
        System.out.println("================================================");
    }

    private void printItems(List<Item> items) {
        System.out.printf("%-12s %-22s %-14s %-8s%n",
                "Item Code", "Name", "Price", "Quantity");
        System.out.println("---------------------------------------------------------------");
        for (Item item : items) {
            System.out.println(item);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InventoryWithCollections app = new InventoryWithCollections();

        // Sample records make it easy to test sorting and low-stock reporting.
        app.addOrUpdateItem("P101", "Keyboard", 799.00, 12);
        app.addOrUpdateItem("P102", "Mouse", 399.00, 4);
        app.addOrUpdateItem("P103", "Monitor", 8999.00, 2);

        boolean running = true;
        while (running) {
            System.out.println("\\n===== INVENTORY MANAGEMENT =====");
            System.out.println("1. Add or update item");
            System.out.println("2. Display items sorted");
            System.out.println("3. Low-stock report");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Please enter a valid menu number.");
                scanner.next();
                continue;
            }

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume the newline.

            switch (choice) {
                case 1:
                    System.out.print("Enter item code: ");
                    String code = scanner.nextLine();
                    System.out.print("Enter item name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter price: ");
                    if (!scanner.hasNextDouble()) {
                        System.out.println("Invalid price.");
                        scanner.next();
                        break;
                    }
                    double price = scanner.nextDouble();
                    System.out.print("Enter quantity: ");
                    if (!scanner.hasNextInt()) {
                        System.out.println("Invalid quantity.");
                        scanner.next();
                        break;
                    }
                    int quantity = scanner.nextInt();
                    scanner.nextLine();
                    app.addOrUpdateItem(code, name, price, quantity);
                    break;

                case 2:
                    System.out.print("Sort by (name/price/quantity): ");
                    String sortChoice = scanner.nextLine();
                    app.displaySortedItems(sortChoice);
                    break;

                case 3:
                    System.out.print("Enter low-stock threshold: ");
                    if (scanner.hasNextInt()) {
                        app.printLowStockReport(scanner.nextInt());
                        scanner.nextLine();
                    } else {
                        System.out.println("Please enter a valid whole number.");
                        scanner.next();
                    }
                    break;

                case 4:
                    running = false;
                    System.out.println("Inventory program closed.");
                    break;

                default:
                    System.out.println("Invalid choice. Select 1 to 4.");
            }
        }

        scanner.close();
    }
}
