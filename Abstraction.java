import java.util.Scanner;

public class Abstraction {

    static abstract class StoreOperations {
        public abstract void addProduct(String name, String category, String subCategory, double price, int quantity);
        public abstract void browseAndBuy(String category, String subCategory);
        public abstract void viewByCategory(String category);
        public abstract void updateStock(String category, String subCategory);
        public abstract void updatePrice(String category, String subCategory);
        public abstract void checkLowStock();
    }

    static class StoreManager extends StoreOperations {

        private String[] names         = new String[100];
        private String[] categories    = new String[100];
        private String[] subCategories = new String[100];
        private double[] prices        = new double[100];
        private int[]    quantities    = new int[100];
        private int      count         = 0;
        private int      nextId        = 1;
        private int      lowStock      = 5;

        @Override
        public void addProduct(String name, String category, String subCategory, double price, int quantity) {
            names[count]         = name;
            categories[count]    = category;
            subCategories[count] = subCategory;
            prices[count]        = price;
            quantities[count]    = quantity;
            count++;
            System.out.println("  [Success] '" + name + "' added!\n");
        }

        @Override
        public void browseAndBuy(String category, String subCategory) {
            // collect matching items
            int[] idx = new int[100];
            int c = 0;
            for (int i = 0; i < count; i++)
                if (categories[i].equalsIgnoreCase(category) &&
                    subCategories[i].equalsIgnoreCase(subCategory))
                    idx[c++] = i;

            if (c == 0) { System.out.println("  No items found.\n"); return; }

            System.out.println("\n  -- " + subCategory + " --");
            for (int i = 0; i < c; i++)
                System.out.printf("  %d. %-20s | Rs.%-7.2f | Stock: %d%n",
                        i + 1, names[idx[i]], prices[idx[i]], quantities[idx[i]]);

            System.out.println("  0. Back");
            Integer pick = getInt("  Pick a product: ");
            if (pick == null || pick == 0) return;
            if (pick < 1 || pick > c) { System.out.println("  Invalid choice.\n"); return; }

            int selected = idx[pick - 1];
            System.out.println("\n  Selected: " + names[selected]);
            System.out.println("  Price   : Rs." + prices[selected]);
            System.out.println("  Stock   : " + quantities[selected]);

            Integer qty = getInt("  How many do you want to buy? ");
            if (qty == null) return;
            if (qty <= 0) { System.out.println("  [Error] Quantity must be greater than 0.\n"); return; }
            if (quantities[selected] < qty) {
                System.out.println("  [Error] Not enough stock. Available: " + quantities[selected] + "\n");
                return;
            }

            quantities[selected] -= qty;
            double total = prices[selected] * qty;

            System.out.println("\n  ========== BILL ==========");
            System.out.println("  Product  : " + names[selected]);
            System.out.println("  Category : " + categories[selected] + " > " + subCategories[selected]);
            System.out.println("  Qty      : " + qty);
            System.out.printf( "  Price    : Rs.%.2f each%n", prices[selected]);
            System.out.printf( "  TOTAL    : Rs.%.2f%n", total);
            System.out.println("  ==========================\n");

            if (quantities[selected] <= lowStock)
                System.out.println("  [Warning] Low stock for '" + names[selected] + "'! Only " + quantities[selected] + " left.\n");
        }

        @Override
        public void viewByCategory(String category) {
            boolean found = false;
            System.out.println("\n  Name                 | Sub-Category         | Price      | Stock");
            System.out.println("  ---------------------|----------------------|------------|------");
            for (int i = 0; i < count; i++) {
                if (categories[i].equalsIgnoreCase(category)) {
                    System.out.printf("  %-20s | %-20s | Rs.%-7.2f | %d%n",
                            names[i], subCategories[i], prices[i], quantities[i]);
                    found = true;
                }
            }
            if (!found) System.out.println("  No products found.");
            System.out.println();
        }

        @Override
        public void updateStock(String category, String subCategory) {
            int[] idx = new int[100];
            int c = 0;
            for (int i = 0; i < count; i++)
                if (categories[i].equalsIgnoreCase(category) &&
                    subCategories[i].equalsIgnoreCase(subCategory))
                    idx[c++] = i;

            if (c == 0) { System.out.println("  No items found.\n"); return; }

            System.out.println("\n  -- " + subCategory + " --");
            for (int i = 0; i < c; i++)
                System.out.printf("  %d. %-20s | Stock: %d%n",
                        i + 1, names[idx[i]], quantities[idx[i]]);

            System.out.println("  0. Back");
            Integer pick = getInt("  Pick a product: ");
            if (pick == null || pick == 0) return;
            if (pick < 1 || pick > c) { System.out.println("  Invalid choice.\n"); return; }

            int selected = idx[pick - 1];
            Integer newQty = getInt("  Enter New Stock: ");
            if (newQty == null) return;
            if (newQty < 0) { System.out.println("  [Error] Quantity cannot be negative.\n"); return; }
            quantities[selected] = newQty;
            System.out.println("  [Success] Stock for '" + names[selected] + "' updated to " + newQty + "\n");
        }

        @Override
        public void updatePrice(String category, String subCategory) {
            int[] idx = new int[100];
            int c = 0;
            for (int i = 0; i < count; i++)
                if (categories[i].equalsIgnoreCase(category) &&
                    subCategories[i].equalsIgnoreCase(subCategory))
                    idx[c++] = i;

            if (c == 0) { System.out.println("  No items found.\n"); return; }

            System.out.println("\n  -- " + subCategory + " --");
            for (int i = 0; i < c; i++)
                System.out.printf("  %d. %-20s | Price: Rs.%.2f%n",
                        i + 1, names[idx[i]], prices[idx[i]]);

            System.out.println("  0. Back");
            Integer pick = getInt("  Pick a product: ");
            if (pick == null || pick == 0) return;
            if (pick < 1 || pick > c) { System.out.println("  Invalid choice.\n"); return; }

            int selected = idx[pick - 1];
            Double newPrice = getDouble("  Enter New Price: ");
            if (newPrice == null) return;
            if (newPrice < 0) { System.out.println("  [Error] Price cannot be negative.\n"); return; }
            prices[selected] = newPrice;
            System.out.println("  [Success] Price for '" + names[selected] + "' updated to Rs." + newPrice + "\n");
        }

        @Override
        public void checkLowStock() {
            System.out.println("\n  ---- Low Stock Alert (threshold <= " + lowStock + ") ----");
            boolean found = false;
            for (int i = 0; i < count; i++) {
                if (quantities[i] <= lowStock) {
                    System.out.println("  [LOW] " + names[i] + " (" + categories[i] + " > " + subCategories[i] + ") → Only " + quantities[i] + " left.");
                    found = true;
                }
            }
            if (!found) System.out.println("  All products have sufficient stock.");
            System.out.println();
        }
    }

    static Scanner sc = new Scanner(System.in);

    static Integer getInt(String prompt) {
        System.out.print(prompt);
        if (sc.hasNextInt()) return sc.nextInt();
        sc.next();
        System.out.println("  [Error] Invalid input. Going back to menu.");
        return null;
    }

    static Double getDouble(String prompt) {
        System.out.print(prompt);
        if (sc.hasNextDouble()) return sc.nextDouble();
        sc.next();
        System.out.println("  [Error] Invalid input. Going back to menu.");
        return null;
    }

    public static void main(String[] args) {

        StoreOperations store = new StoreManager();

        // Food - Fruits & Vegetables
        store.addProduct("Apple",          "Food",        "Fruits & Vegetables", 30.0,   50);
        store.addProduct("Banana",         "Food",        "Fruits & Vegetables", 20.0,   40);
        store.addProduct("Spinach",        "Food",        "Fruits & Vegetables", 15.0,   30);
        store.addProduct("Mango",          "Food",        "Fruits & Vegetables", 50.0,   20);
        // Food - Dairy
        store.addProduct("Milk",           "Food",        "Dairy",               55.0,   30);
        store.addProduct("Butter",         "Food",        "Dairy",               90.0,   20);
        store.addProduct("Curd",           "Food",        "Dairy",               40.0,   25);
        // Food - Grains & Flour
        store.addProduct("Basmati Rice",   "Food",        "Grains & Flour",      60.0,   40);
        store.addProduct("Wheat Flour",    "Food",        "Grains & Flour",      45.0,   30);
        store.addProduct("Rava",           "Food",        "Grains & Flour",      35.0,   25);
        // Electronics - Mobile Accessories
        store.addProduct("Mobile Charger", "Electronics", "Mobile Accessories",  499.0,  15);
        store.addProduct("Earphones",      "Electronics", "Mobile Accessories",  299.0,  20);
        store.addProduct("Phone Case",     "Electronics", "Mobile Accessories",  149.0,  30);
        // Electronics - Appliances
        store.addProduct("Fan",            "Electronics", "Appliances",          1200.0,  4);
        store.addProduct("Washing Machine","Electronics", "Appliances",          8999.0,  3);
        // Electronics - Lighting
        store.addProduct("LED Bulb",       "Electronics", "Lighting",             180.0,  2);
        store.addProduct("Tube Light",     "Electronics", "Lighting",             350.0, 10);
        // Clothing - T-Shirts
        store.addProduct("White T-Shirt",  "Clothing",    "T-Shirts",             350.0, 20);
        store.addProduct("Black T-Shirt",  "Clothing",    "T-Shirts",             400.0, 15);
        // Clothing - Shirts
        store.addProduct("Formal Shirt",   "Clothing",    "Shirts",               799.0, 10);
        store.addProduct("Casual Shirt",   "Clothing",    "Shirts",               599.0, 12);
        // Clothing - Jeans
        store.addProduct("Blue Jeans",     "Clothing",    "Jeans",                899.0, 10);
        store.addProduct("Black Jeans",    "Clothing",    "Jeans",                999.0,  8);
        // Clothing - Traditional
        store.addProduct("Saree",          "Clothing",    "Traditional",         1200.0,  5);
        store.addProduct("Kurta",          "Clothing",    "Traditional",          699.0,  8);

        boolean running = true;
        while (running) {
            System.out.println("\n===== ABSTRACTION DEMO =====");
            System.out.println("1. Food Section");
            System.out.println("2. Electronics Section");
            System.out.println("3. Clothing Section");
            System.out.println("4. Add New Product");
            System.out.println("5. Update Stock");
            System.out.println("6. Update Price");
            System.out.println("7. Low Stock Alert");
            System.out.println("0. Exit");

            Integer choice = getInt("Enter choice: ");
            if (choice == null) continue;

            switch (choice) {

                case 1:
                    boolean foodRunning = true;
                    while (foodRunning) {
                        System.out.println("\n-- FOOD SECTION --");
                        System.out.println("1. Fruits & Vegetables");
                        System.out.println("2. Dairy");
                        System.out.println("3. Grains & Flour");
                        System.out.println("4. View All Food");
                        System.out.println("0. Back");
                        Integer fc = getInt("Enter choice: ");
                        if (fc == null) continue;
                        if      (fc == 1) store.browseAndBuy("Food", "Fruits & Vegetables");
                        else if (fc == 2) store.browseAndBuy("Food", "Dairy");
                        else if (fc == 3) store.browseAndBuy("Food", "Grains & Flour");
                        else if (fc == 4) store.viewByCategory("Food");
                        else if (fc == 0) foodRunning = false;
                        else System.out.println("  Invalid choice.\n");
                    }
                    break;

                case 2:
                    boolean elecRunning = true;
                    while (elecRunning) {
                        System.out.println("\n-- ELECTRONICS SECTION --");
                        System.out.println("1. Mobile Accessories");
                        System.out.println("2. Appliances");
                        System.out.println("3. Lighting");
                        System.out.println("4. View All Electronics");
                        System.out.println("0. Back");
                        Integer ec = getInt("Enter choice: ");
                        if (ec == null) continue;
                        if      (ec == 1) store.browseAndBuy("Electronics", "Mobile Accessories");
                        else if (ec == 2) store.browseAndBuy("Electronics", "Appliances");
                        else if (ec == 3) store.browseAndBuy("Electronics", "Lighting");
                        else if (ec == 4) store.viewByCategory("Electronics");
                        else if (ec == 0) elecRunning = false;
                        else System.out.println("  Invalid choice.\n");
                    }
                    break;

                case 3:
                    boolean clothRunning = true;
                    while (clothRunning) {
                        System.out.println("\n-- CLOTHING SECTION --");
                        System.out.println("1. T-Shirts");
                        System.out.println("2. Shirts");
                        System.out.println("3. Jeans");
                        System.out.println("4. Traditional");
                        System.out.println("5. View All Clothing");
                        System.out.println("0. Back");
                        Integer cc = getInt("Enter choice: ");
                        if (cc == null) continue;
                        if      (cc == 1) store.browseAndBuy("Clothing", "T-Shirts");
                        else if (cc == 2) store.browseAndBuy("Clothing", "Shirts");
                        else if (cc == 3) store.browseAndBuy("Clothing", "Jeans");
                        else if (cc == 4) store.browseAndBuy("Clothing", "Traditional");
                        else if (cc == 5) store.viewByCategory("Clothing");
                        else if (cc == 0) clothRunning = false;
                        else System.out.println("  Invalid choice.\n");
                    }
                    break;

                case 4:
                    sc.nextLine();
                    System.out.println("  Categories: Food / Electronics / Clothing");
                    System.out.print("  Enter Category: ");     String cat = sc.nextLine();
                    System.out.print("  Enter Sub-Category: "); String sub = sc.nextLine();
                    System.out.print("  Enter Name: ");         String n   = sc.nextLine();
                    Double p = getDouble("  Enter Price: ");
                    if (p == null) break;
                    if (p < 0) { System.out.println("  [Error] Price cannot be negative.\n"); break; }
                    Integer q = getInt("  Enter Quantity: ");
                    if (q == null) break;
                    if (q < 0) { System.out.println("  [Error] Quantity cannot be negative.\n"); break; }
                    store.addProduct(n, cat, sub, p, q);
                    break;

                case 5:
                    boolean updateStockRunning = true;
                    while (updateStockRunning) {
                        System.out.println("\n-- UPDATE STOCK --");
                        System.out.println("1. Food");
                        System.out.println("2. Electronics");
                        System.out.println("3. Clothing");
                        System.out.println("0. Back");
                        Integer uc = getInt("Enter choice: ");
                        if (uc == null) break;
                        if (uc == 1) {
                            System.out.println("1. Fruits & Vegetables  2. Dairy  3. Grains & Flour");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) store.updateStock("Food", "Fruits & Vegetables");
                            else if (us == 2) store.updateStock("Food", "Dairy");
                            else if (us == 3) store.updateStock("Food", "Grains & Flour");
                        } else if (uc == 2) {
                            System.out.println("1. Mobile Accessories  2. Appliances  3. Lighting");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) store.updateStock("Electronics", "Mobile Accessories");
                            else if (us == 2) store.updateStock("Electronics", "Appliances");
                            else if (us == 3) store.updateStock("Electronics", "Lighting");
                        } else if (uc == 3) {
                            System.out.println("1. T-Shirts  2. Shirts  3. Jeans  4. Traditional");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) store.updateStock("Clothing", "T-Shirts");
                            else if (us == 2) store.updateStock("Clothing", "Shirts");
                            else if (us == 3) store.updateStock("Clothing", "Jeans");
                            else if (us == 4) store.updateStock("Clothing", "Traditional");
                        } else if (uc == 0) updateStockRunning = false;
                    }
                    break;

                case 6:
                    boolean updatePriceRunning = true;
                    while (updatePriceRunning) {
                        System.out.println("\n-- UPDATE PRICE --");
                        System.out.println("1. Food");
                        System.out.println("2. Electronics");
                        System.out.println("3. Clothing");
                        System.out.println("0. Back");
                        Integer uc = getInt("Enter choice: ");
                        if (uc == null) break;
                        if (uc == 1) {
                            System.out.println("1. Fruits & Vegetables  2. Dairy  3. Grains & Flour");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) store.updatePrice("Food", "Fruits & Vegetables");
                            else if (us == 2) store.updatePrice("Food", "Dairy");
                            else if (us == 3) store.updatePrice("Food", "Grains & Flour");
                        } else if (uc == 2) {
                            System.out.println("1. Mobile Accessories  2. Appliances  3. Lighting");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) store.updatePrice("Electronics", "Mobile Accessories");
                            else if (us == 2) store.updatePrice("Electronics", "Appliances");
                            else if (us == 3) store.updatePrice("Electronics", "Lighting");
                        } else if (uc == 3) {
                            System.out.println("1. T-Shirts  2. Shirts  3. Jeans  4. Traditional");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) store.updatePrice("Clothing", "T-Shirts");
                            else if (us == 2) store.updatePrice("Clothing", "Shirts");
                            else if (us == 3) store.updatePrice("Clothing", "Jeans");
                            else if (us == 4) store.updatePrice("Clothing", "Traditional");
                        } else if (uc == 0) updatePriceRunning = false;
                    }
                    break;

                case 7:
                    store.checkLowStock();
                    break;

                case 0:
                    System.out.println("\n  Exiting Abstraction Demo. Bye!");
                    running = false;
                    break;

                default:
                    System.out.println("  Invalid choice.\n");
            }
        }
        sc.close();
    }
}