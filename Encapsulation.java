import java.util.Scanner;

public class Encapsulation {

    static class Product {
        private int id;
        private String name;
        private String category;
        private String subCategory;
        private double price;
        private int quantity;

        public Product(int id, String name, String category, String subCategory, double price, int quantity) {
            this.id          = id;
            this.name        = name;
            this.category    = category;
            this.subCategory = subCategory;
            this.price       = price;
            this.quantity    = quantity;
        }

        public int getId()             { return id; }
        public String getName()        { return name; }
        public String getCategory()    { return category; }
        public String getSubCategory() { return subCategory; }
        public double getPrice()       { return price; }
        public int getQuantity()       { return quantity; }

        public boolean setName(String name) {
            if (name == null || name.trim().isEmpty()) {
                System.out.println("  [Error] Name cannot be empty. Going back to menu.");
                return false;
            }
            this.name = name;
            System.out.println("  [Success] Name updated to: " + name);
            return true;
        }

        public boolean setPrice(double price) {
            if (price < 0) {
                System.out.println("  [Error] Price cannot be negative. Going back to menu.");
                return false;
            }
            this.price = price;
            System.out.println("  [Success] Price updated to: Rs." + price);
            return true;
        }

        public boolean setQuantity(int quantity) {
            if (quantity < 0) {
                System.out.println("  [Error] Quantity cannot be negative. Going back to menu.");
                return false;
            }
            this.quantity = quantity;
            System.out.println("  [Success] Stock updated to: " + quantity);
            return true;
        }

        public void display() {
            System.out.println("  -------------------------");
            System.out.println("  Name     : " + name);
            System.out.println("  Category : " + category + " > " + subCategory);
            System.out.println("  Price    : Rs." + price);
            System.out.println("  Stock    : " + quantity);
            System.out.println("  -------------------------");
        }
    }

    static Product[] products = new Product[100];
    static int count  = 0;
    static int nextId = 1;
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

    // Returns products matching category and subCategory
    static Product[] getBySubCategory(String cat, String sub) {
        Product[] result = new Product[100];
        int c = 0;
        for (int i = 0; i < count; i++)
            if (products[i].getCategory().equalsIgnoreCase(cat) &&
                products[i].getSubCategory().equalsIgnoreCase(sub))
                result[c++] = products[i];
        return java.util.Arrays.copyOf(result, c);
    }

    static void browseAndUpdate(String cat, String sub) {
        Product[] list = getBySubCategory(cat, sub);
        if (list.length == 0) { System.out.println("  No products found.\n"); return; }

        System.out.println("\n  -- " + sub + " --");
        for (int i = 0; i < list.length; i++)
            System.out.printf("  %d. %-20s | Rs.%-7.2f | Stock: %d%n",
                    i + 1, list[i].getName(), list[i].getPrice(), list[i].getQuantity());

        System.out.println("  0. Back");
        Integer pick = getInt("  Pick a product: ");
        if (pick == null || pick == 0) return;
        if (pick < 1 || pick > list.length) { System.out.println("  Invalid choice.\n"); return; }

        Product p = list[pick - 1];
        System.out.println("\n  Selected: " + p.getName());
        System.out.println("  1. Update Name");
        System.out.println("  2. Update Price");
        System.out.println("  3. Update Stock");
        System.out.println("  0. Back");

        Integer action = getInt("  Choose action: ");
        if (action == null || action == 0) return;

        if (action == 1) {
            sc.nextLine();
            System.out.print("  Enter New Name: ");
            String newName = sc.nextLine();
            p.setName(newName);
        } else if (action == 2) {
            Double newPrice = getDouble("  Enter New Price: ");
            if (newPrice == null) return;
            p.setPrice(newPrice);
        } else if (action == 3) {
            Integer newQty = getInt("  Enter New Stock: ");
            if (newQty == null) return;
            p.setQuantity(newQty);
        } else {
            System.out.println("  Invalid choice.\n");
        }
    }

    public static void main(String[] args) {

        // ---- Pre-loaded products ----
        // Food - Fruits & Vegetables
        products[count++] = new Product(nextId++, "Apple",        "Food", "Fruits & Vegetables", 30.0,  50);
        products[count++] = new Product(nextId++, "Banana",       "Food", "Fruits & Vegetables", 20.0,  40);
        products[count++] = new Product(nextId++, "Spinach",      "Food", "Fruits & Vegetables", 15.0,  30);
        products[count++] = new Product(nextId++, "Mango",        "Food", "Fruits & Vegetables", 50.0,  20);
        // Food - Dairy
        products[count++] = new Product(nextId++, "Milk",         "Food", "Dairy",               55.0,  30);
        products[count++] = new Product(nextId++, "Butter",       "Food", "Dairy",               90.0,  20);
        products[count++] = new Product(nextId++, "Curd",         "Food", "Dairy",               40.0,  25);
        // Food - Grains & Flour
        products[count++] = new Product(nextId++, "Basmati Rice", "Food", "Grains & Flour",      60.0,  40);
        products[count++] = new Product(nextId++, "Wheat Flour",  "Food", "Grains & Flour",      45.0,  30);
        products[count++] = new Product(nextId++, "Rava",         "Food", "Grains & Flour",      35.0,  25);
        // Electronics - Mobile Accessories
        products[count++] = new Product(nextId++, "Mobile Charger","Electronics","Mobile Accessories", 499.0, 15);
        products[count++] = new Product(nextId++, "Earphones",    "Electronics","Mobile Accessories", 299.0, 20);
        products[count++] = new Product(nextId++, "Phone Case",   "Electronics","Mobile Accessories", 149.0, 30);
        // Electronics - Appliances
        products[count++] = new Product(nextId++, "Fan",          "Electronics","Appliances",         1200.0, 4);
        products[count++] = new Product(nextId++, "Washing Machine","Electronics","Appliances",        8999.0, 3);
        // Electronics - Lighting
        products[count++] = new Product(nextId++, "LED Bulb",     "Electronics","Lighting",            180.0, 2);
        products[count++] = new Product(nextId++, "Tube Light",   "Electronics","Lighting",            350.0, 10);
        // Clothing - T-Shirts
        products[count++] = new Product(nextId++, "White T-Shirt","Clothing",   "T-Shirts",            350.0, 20);
        products[count++] = new Product(nextId++, "Black T-Shirt","Clothing",   "T-Shirts",            400.0, 15);
        // Clothing - Shirts
        products[count++] = new Product(nextId++, "Formal Shirt", "Clothing",   "Shirts",              799.0, 10);
        products[count++] = new Product(nextId++, "Casual Shirt", "Clothing",   "Shirts",              599.0, 12);
        // Clothing - Jeans
        products[count++] = new Product(nextId++, "Blue Jeans",   "Clothing",   "Jeans",               899.0, 10);
        products[count++] = new Product(nextId++, "Black Jeans",  "Clothing",   "Jeans",               999.0,  8);
        // Clothing - Traditional
        products[count++] = new Product(nextId++, "Saree",        "Clothing",   "Traditional",        1200.0,  5);
        products[count++] = new Product(nextId++, "Kurta",        "Clothing",   "Traditional",         699.0,  8);

        boolean running = true;
        while (running) {
            System.out.println("\n===== ENCAPSULATION DEMO =====");
            System.out.println("1. Food Section");
            System.out.println("2. Electronics Section");
            System.out.println("3. Clothing Section");
            System.out.println("4. Add New Product");
            System.out.println("5. View All Products");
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
                        System.out.println("0. Back");
                        Integer fc = getInt("Enter choice: ");
                        if (fc == null) continue;
                        if      (fc == 1) browseAndUpdate("Food", "Fruits & Vegetables");
                        else if (fc == 2) browseAndUpdate("Food", "Dairy");
                        else if (fc == 3) browseAndUpdate("Food", "Grains & Flour");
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
                        System.out.println("0. Back");
                        Integer ec = getInt("Enter choice: ");
                        if (ec == null) continue;
                        if      (ec == 1) browseAndUpdate("Electronics", "Mobile Accessories");
                        else if (ec == 2) browseAndUpdate("Electronics", "Appliances");
                        else if (ec == 3) browseAndUpdate("Electronics", "Lighting");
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
                        System.out.println("0. Back");
                        Integer cc = getInt("Enter choice: ");
                        if (cc == null) continue;
                        if      (cc == 1) browseAndUpdate("Clothing", "T-Shirts");
                        else if (cc == 2) browseAndUpdate("Clothing", "Shirts");
                        else if (cc == 3) browseAndUpdate("Clothing", "Jeans");
                        else if (cc == 4) browseAndUpdate("Clothing", "Traditional");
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
                    products[count++] = new Product(nextId++, n, cat, sub, p, q);
                    System.out.println("  [Success] Product added!\n");
                    break;

                case 5:
                    System.out.println("\n-- All Products --");
                    for (int i = 0; i < count; i++) products[i].display();
                    break;

                case 0:
                    System.out.println("\n  Exiting Encapsulation Demo. Bye!");
                    running = false;
                    break;

                default:
                    System.out.println("  Invalid choice.\n");
            }
        }
        sc.close();
    }
}