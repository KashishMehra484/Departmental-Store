import java.util.Scanner;

public class Inheritance {

    static class Item {
        protected String itemName;
        protected double itemPrice;
        protected String itemType;
        protected String subCategory;
        protected int    quantity;

        public Item(String itemName, double itemPrice, String itemType, String subCategory, int quantity) {
            this.itemName    = itemName;
            this.itemPrice   = itemPrice;
            this.itemType    = itemType;
            this.subCategory = subCategory;
            this.quantity    = quantity;
        }

        public void displayInfo() {
            System.out.println("  Name  : " + itemName);
            System.out.println("  Type  : " + itemType + " > " + subCategory);
            System.out.println("  Price : Rs." + itemPrice);
            System.out.println("  Stock : " + quantity);
        }
    }

    static class Food extends Item {
        private String expiryDate;

        public Food(String itemName, double itemPrice, String subCategory, int quantity, String expiryDate) {
            super(itemName, itemPrice, "Food", subCategory, quantity);
            this.expiryDate = expiryDate;
        }

        public String getSubCategory() { return subCategory; }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Expiry: " + expiryDate);
            System.out.println();
        }
    }

    static class Electronics extends Item {
        private int warrantyMonths;

        public Electronics(String itemName, double itemPrice, String subCategory, int quantity, int warrantyMonths) {
            super(itemName, itemPrice, "Electronics", subCategory, quantity);
            this.warrantyMonths = warrantyMonths;
        }

        public String getSubCategory() { return subCategory; }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Warranty: " + warrantyMonths + " months");
            System.out.println();
        }
    }

    static class Clothing extends Item {
        private String size;

        public Clothing(String itemName, double itemPrice, String subCategory, int quantity, String size) {
            super(itemName, itemPrice, "Clothing", subCategory, quantity);
            this.size = size;
        }

        public String getSubCategory() { return subCategory; }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Size  : " + size);
            System.out.println();
        }
    }

    static Food[]        foodItems  = new Food[100];
    static Electronics[] elecItems  = new Electronics[100];
    static Clothing[]    clothItems = new Clothing[100];
    static int foodCount = 0, elecCount = 0, clothCount = 0;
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

    static void browseFoodBySub(String sub) {
        Food[] list = new Food[100];
        int c = 0;
        for (int i = 0; i < foodCount; i++)
            if (foodItems[i].getSubCategory().equalsIgnoreCase(sub))
                list[c++] = foodItems[i];

        if (c == 0) { System.out.println("  No items found.\n"); return; }

        System.out.println("\n  -- " + sub + " --");
        for (int i = 0; i < c; i++)
            System.out.printf("  %d. %-20s | Rs.%-7.2f | Stock: %d | Expiry: %s%n",
                    i + 1, list[i].itemName, list[i].itemPrice, list[i].quantity,
                    ((Food) list[i]).getSubCategory());

        // show items properly
        for (int i = 0; i < c; i++) {
            System.out.printf("  %d. ", i + 1);
            list[i].displayInfo();
        }
    }

    static void browseElecBySub(String sub) {
        Electronics[] list = new Electronics[100];
        int c = 0;
        for (int i = 0; i < elecCount; i++)
            if (elecItems[i].getSubCategory().equalsIgnoreCase(sub))
                list[c++] = elecItems[i];

        if (c == 0) { System.out.println("  No items found.\n"); return; }

        System.out.println("\n  -- " + sub + " --");
        for (int i = 0; i < c; i++) {
            System.out.printf("  %d. ", i + 1);
            list[i].displayInfo();
        }
    }

    static void browseClothBySub(String sub) {
        Clothing[] list = new Clothing[100];
        int c = 0;
        for (int i = 0; i < clothCount; i++)
            if (clothItems[i].getSubCategory().equalsIgnoreCase(sub))
                list[c++] = clothItems[i];

        if (c == 0) { System.out.println("  No items found.\n"); return; }

        System.out.println("\n  -- " + sub + " --");
        for (int i = 0; i < c; i++) {
            System.out.printf("  %d. ", i + 1);
            list[i].displayInfo();
        }
    }

    static void addFoodItem() {
        sc.nextLine();
        System.out.println("  Sub-categories: Fruits & Vegetables / Dairy / Grains & Flour");
        System.out.print("  Enter Sub-Category: "); String sub = sc.nextLine();
        System.out.print("  Enter Name: ");         String n   = sc.nextLine();
        Double p = getDouble("  Enter Price: ");
        if (p == null) return;
        if (p < 0) { System.out.println("  [Error] Price cannot be negative.\n"); return; }
        Integer q = getInt("  Enter Quantity: ");
        if (q == null) return;
        sc.nextLine();
        System.out.print("  Enter Expiry (YYYY-MM-DD): "); String exp = sc.nextLine();
        foodItems[foodCount++] = new Food(n, p, sub, q, exp);
        System.out.println("  [Success] Food item added!\n");
    }

    static void addElecItem() {
        sc.nextLine();
        System.out.println("  Sub-categories: Mobile Accessories / Appliances / Lighting");
        System.out.print("  Enter Sub-Category: "); String sub = sc.nextLine();
        System.out.print("  Enter Name: ");         String n   = sc.nextLine();
        Double p = getDouble("  Enter Price: ");
        if (p == null) return;
        if (p < 0) { System.out.println("  [Error] Price cannot be negative.\n"); return; }
        Integer q = getInt("  Enter Quantity: ");
        if (q == null) return;
        Integer w = getInt("  Enter Warranty (months): ");
        if (w == null) return;
        elecItems[elecCount++] = new Electronics(n, p, sub, q, w);
        System.out.println("  [Success] Electronics item added!\n");
    }

    static void addClothItem() {
        sc.nextLine();
        System.out.println("  Sub-categories: T-Shirts / Shirts / Jeans / Traditional");
        System.out.print("  Enter Sub-Category: "); String sub = sc.nextLine();
        System.out.print("  Enter Name: ");         String n   = sc.nextLine();
        Double p = getDouble("  Enter Price: ");
        if (p == null) return;
        if (p < 0) { System.out.println("  [Error] Price cannot be negative.\n"); return; }
        Integer q = getInt("  Enter Quantity: ");
        if (q == null) return;
        sc.nextLine();
        System.out.print("  Enter Size (S/M/L/XL/Free Size): "); String s = sc.nextLine();
        clothItems[clothCount++] = new Clothing(n, p, sub, q, s);
        System.out.println("  [Success] Clothing item added!\n");
    }

    public static void main(String[] args) {

        // Food - Fruits & Vegetables
        foodItems[foodCount++] = new Food("Apple",        30.0,  "Fruits & Vegetables", 50, "2026-06-01");
        foodItems[foodCount++] = new Food("Banana",       20.0,  "Fruits & Vegetables", 40, "2026-03-20");
        foodItems[foodCount++] = new Food("Spinach",      15.0,  "Fruits & Vegetables", 30, "2026-03-18");
        foodItems[foodCount++] = new Food("Mango",        50.0,  "Fruits & Vegetables", 20, "2026-05-10");
        // Food - Dairy
        foodItems[foodCount++] = new Food("Milk",         55.0,  "Dairy",               30, "2026-03-15");
        foodItems[foodCount++] = new Food("Butter",       90.0,  "Dairy",               20, "2026-05-01");
        foodItems[foodCount++] = new Food("Curd",         40.0,  "Dairy",               25, "2026-03-12");
        // Food - Grains & Flour
        foodItems[foodCount++] = new Food("Basmati Rice", 60.0,  "Grains & Flour",      40, "2026-12-01");
        foodItems[foodCount++] = new Food("Wheat Flour",  45.0,  "Grains & Flour",      30, "2026-11-01");
        foodItems[foodCount++] = new Food("Rava",         35.0,  "Grains & Flour",      25, "2026-10-01");
        // Electronics - Mobile Accessories
        elecItems[elecCount++] = new Electronics("Mobile Charger",  499.0,  "Mobile Accessories", 15, 12);
        elecItems[elecCount++] = new Electronics("Earphones",       299.0,  "Mobile Accessories", 20,  6);
        elecItems[elecCount++] = new Electronics("Phone Case",      149.0,  "Mobile Accessories", 30,  6);
        // Electronics - Appliances
        elecItems[elecCount++] = new Electronics("Fan",             1200.0, "Appliances",          4, 12);
        elecItems[elecCount++] = new Electronics("Washing Machine", 8999.0, "Appliances",          3, 24);
        // Electronics - Lighting
        elecItems[elecCount++] = new Electronics("LED Bulb",         180.0, "Lighting",            2,  6);
        elecItems[elecCount++] = new Electronics("Tube Light",       350.0, "Lighting",           10, 12);
        // Clothing - T-Shirts
        clothItems[clothCount++] = new Clothing("White T-Shirt", 350.0, "T-Shirts",   20, "M");
        clothItems[clothCount++] = new Clothing("Black T-Shirt", 400.0, "T-Shirts",   15, "L");
        // Clothing - Shirts
        clothItems[clothCount++] = new Clothing("Formal Shirt",  799.0, "Shirts",     10, "M");
        clothItems[clothCount++] = new Clothing("Casual Shirt",  599.0, "Shirts",     12, "L");
        // Clothing - Jeans
        clothItems[clothCount++] = new Clothing("Blue Jeans",    899.0, "Jeans",      10, "M");
        clothItems[clothCount++] = new Clothing("Black Jeans",   999.0, "Jeans",       8, "L");
        // Clothing - Traditional
        clothItems[clothCount++] = new Clothing("Saree",        1200.0, "Traditional", 5, "Free Size");
        clothItems[clothCount++] = new Clothing("Kurta",         699.0, "Traditional", 8, "M");

        boolean running = true;
        while (running) {
            System.out.println("\n===== INHERITANCE DEMO =====");
            System.out.println("1. Food");
            System.out.println("2. Electronics");
            System.out.println("3. Clothing");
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
                        System.out.println("4. Add Food Item");
                        System.out.println("0. Back");
                        Integer fc = getInt("Enter choice: ");
                        if (fc == null) continue;
                        if      (fc == 1) browseFoodBySub("Fruits & Vegetables");
                        else if (fc == 2) browseFoodBySub("Dairy");
                        else if (fc == 3) browseFoodBySub("Grains & Flour");
                        else if (fc == 4) addFoodItem();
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
                        System.out.println("4. Add Electronics Item");
                        System.out.println("0. Back");
                        Integer ec = getInt("Enter choice: ");
                        if (ec == null) continue;
                        if      (ec == 1) browseElecBySub("Mobile Accessories");
                        else if (ec == 2) browseElecBySub("Appliances");
                        else if (ec == 3) browseElecBySub("Lighting");
                        else if (ec == 4) addElecItem();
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
                        System.out.println("5. Add Clothing Item");
                        System.out.println("0. Back");
                        Integer cc = getInt("Enter choice: ");
                        if (cc == null) continue;
                        if      (cc == 1) browseClothBySub("T-Shirts");
                        else if (cc == 2) browseClothBySub("Shirts");
                        else if (cc == 3) browseClothBySub("Jeans");
                        else if (cc == 4) browseClothBySub("Traditional");
                        else if (cc == 5) addClothItem();
                        else if (cc == 0) clothRunning = false;
                        else System.out.println("  Invalid choice.\n");
                    }
                    break;

                case 0:
                    System.out.println("\n  Exiting Inheritance Demo. Bye!");
                    running = false;
                    break;

                default:
                    System.out.println("  Invalid choice.\n");
            }
        }
        sc.close();
    }
}