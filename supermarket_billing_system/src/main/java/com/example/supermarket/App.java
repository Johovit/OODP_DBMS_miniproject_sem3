package com.example.supermarket;

import com.example.supermarket.dao.BillDAO;
import com.example.supermarket.dao.ProductDAO;
import com.example.supermarket.models.Bill;
import com.example.supermarket.models.BillingItem;
import com.example.supermarket.models.Product;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    // === CHANGE THESE BEFORE RUNNING ===
    private static final String MONGO_URI = "mongodb://localhost:27017"; // replace with your Mongo URI or Atlas connection string
    private static final String DB_NAME = "supermarket"; // database name to use
    // ====================================

    private static final Scanner scanner = new Scanner(System.in);
    private static ProductDAO productDAO;
    private static BillDAO billDAO;

    public static void main(String[] args) {
        try {
            MongoConnection.init(MONGO_URI, DB_NAME);
            productDAO = new ProductDAO();
            billDAO = new BillDAO();

            System.out.println("=== Supermarket Billing System (Console) ===");

            boolean running = true;
            while (running) {
                showMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> addProduct();
                    case "2" -> updateProduct();
                    case "3" -> deleteProduct();
                    case "4" -> listProducts();
                    case "5" -> createBill();
                    case "6" -> listBills();
                    case "7" -> searchProduct();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting...bye!");
                    }
                    default -> System.out.println("Unknown option. Try again.");
                }
            }
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            MongoConnection.close();
            scanner.close();
        }
    }

    private static void showMenu() {
        System.out.println("\nSelect an option:");
        System.out.println("1. Add Product");
        System.out.println("2. Update Product (price/stock)");
        System.out.println("3. Delete Product");
        System.out.println("4. List Products");
        System.out.println("5. Create Bill");
        System.out.println("6. View Bills");
        System.out.println("7. Search Product by code");
        System.out.println("0. Exit");
        System.out.print("Choice: ");
    }

    private static void addProduct() {
        try {
            System.out.print("Enter product code (unique): ");
            String code = scanner.nextLine().trim();
            if (productDAO.findByCode(code) != null) {
                System.out.println("Product with this code already exists.");
                return;
            }
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Price (e.g. 49.99): ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Stock (integer): ");
            int stock = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Category: ");
            String category = scanner.nextLine().trim();

            Product p = new Product(code, name, price, stock, category);
            productDAO.addProduct(p);
            System.out.println("Product added.");
        } catch (Exception e) {
            System.out.println("Error adding product: " + e.getMessage());
        }
    }

    private static void updateProduct() {
        try {
            System.out.print("Enter product code to update: ");
            String code = scanner.nextLine().trim();
            Product p = productDAO.findByCode(code);
            if (p == null) {
                System.out.println("Not found.");
                return;
            }
            System.out.println("Current: " + p);
            System.out.print("New price (leave blank to keep): ");
            String priceStr = scanner.nextLine().trim();
            Double newPrice = priceStr.isBlank() ? null : Double.parseDouble(priceStr);
            System.out.print("New stock (leave blank to keep): ");
            String stockStr = scanner.nextLine().trim();
            Integer newStock = stockStr.isBlank() ? null : Integer.parseInt(stockStr);

            boolean ok = productDAO.updatePriceOrStock(code, newPrice, newStock);
            System.out.println(ok ? "Updated." : "No changes applied.");
        } catch (Exception e) {
            System.out.println("Error updating: " + e.getMessage());
        }
    }

    private static void deleteProduct() {
        System.out.print("Enter product code to delete: ");
        String code = scanner.nextLine().trim();
        boolean deleted = productDAO.deleteByCode(code);
        System.out.println(deleted ? "Deleted." : "Not found or could not delete.");
    }

    private static void listProducts() {
        List<Product> list = productDAO.listAll();
        if (list.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.println("Products:");
        for (Product p : list) {
            System.out.println(p);
        }
    }

    private static void searchProduct() {
        System.out.print("Enter product code: ");
        String code = scanner.nextLine().trim();
        Product p = productDAO.findByCode(code);
        if (p == null) System.out.println("Not found.");
        else System.out.println(p);
    }

    private static void createBill() {
        try {
            List<BillingItem> items = new ArrayList<>();
            double subtotal = 0.0;
            while (true) {
                System.out.print("Enter product code to add (or type 'done'): ");
                String code = scanner.nextLine().trim();
                if (code.equalsIgnoreCase("done")) break;
                Product p = productDAO.findByCode(code);
                if (p == null) {
                    System.out.println("Product not found.");
                    continue;
                }
                System.out.println("Selected: " + p.getName() + " | Price: ₹" + p.getPrice() + " | Stock: " + p.getStock());
                System.out.print("Quantity: ");
                int qty = Integer.parseInt(scanner.nextLine().trim());
                if (qty <= 0) {
                    System.out.println("Quantity must be > 0.");
                    continue;
                }
                if (qty > p.getStock()) {
                    System.out.println("Requested quantity exceeds stock. Available: " + p.getStock());
                    continue;
                }
                BillingItem it = new BillingItem(p.getId(), p.getName(), p.getPrice(), qty);
                items.add(it);
                subtotal += it.getTotal();
                System.out.println("Added: " + it.getName() + " x" + qty + " -> ₹" + it.getTotal());
            }
            if (items.isEmpty()) {
                System.out.println("No items added. Bill canceled.");
                return;
            }
            System.out.printf("Subtotal: ₹%.2f%n", subtotal);
            System.out.print("Tax percent (e.g., 5): ");
            double tax = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Discount percent (e.g., 0 or 5): ");
            double discount = Double.parseDouble(scanner.nextLine().trim());

            Bill bill = new Bill(items, subtotal, tax, discount);
            String billId = billDAO.saveBill(bill);

            // reduce stock for each item
            
            // Simpler: reduce stock by code by querying product collection directly using ProductDAO.adjustStockByCode is by code.
            // But we stored only productId in BillingItem. We'll map productId -> code by scanning products.
            for (BillingItem it : items) {
                // find product with matching id:
                Product prod = null;
                for (Product p : productDAO.listAll()) {
                    if (p.getId().equals(it.getProductId())) { prod = p; break; }
                }
                if (prod != null) {
                    productDAO.adjustStockByCode(prod.getCode(), -it.getQuantity());
                }
            }

            System.out.println("Bill saved with id: " + billId);
            System.out.printf("TOTAL: ₹%.2f (Tax: ₹%.2f, Discount: ₹%.2f)%n",
                    bill.getTotal(), bill.getTaxAmount(), bill.getDiscountAmount());
        } catch (Exception e) {
            System.out.println("Error creating bill: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void listBills() {
        List<Document> docs = billDAO.listBills();
        if (docs.isEmpty()) {
            System.out.println("No bills found.");
            return;
        }
        for (Document d : docs) {
            System.out.println("=== Bill ID: " + d.getObjectId("_id").toHexString());
            System.out.println("Date: " + d.getDate("date"));
            List<Document> items = d.getList("items", Document.class);
            for (Document it : items) {
                System.out.printf("  %s x%d @ ₹%.2f  -> ₹%.2f%n",
                        it.getString("name"),
                        it.getInteger("quantity"),
                        it.getDouble("unitPrice"),
                        it.getDouble("total"));
            }
            System.out.printf("Subtotal: ₹%.2f, Tax: ₹%.2f (%.2f%%), Discount: ₹%.2f (%.2f%%), Total: ₹%.2f%n",
                    d.getDouble("subtotal"),
                    d.getDouble("taxAmount"),
                    d.getDouble("taxPercent"),
                    d.getDouble("discountAmount"),
                    d.getDouble("discountPercent"),
                    d.getDouble("total"));
        }
    }
}
