import java.util.Scanner;
import java.time.LocalDate;

public class Polymorphism {

    // BASE CLASS — abstract so nobody can create an Item directly
    static abstract class Item {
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

        // POLYMORPHISM — same method, different behavior per class
        public abstract double calculateBill(int qty);

        public boolean canPurchase(int qty) {
            if (qty <= 0) {
                System.out.println("  [Error] Quantity must be greater than 0.");
                return false;
            }
            if (quantity < qty) {
                System.out.println("  [Error] Not enough stock. Available: " + quantity);
                return false;
            }
            return true;
        }

        public void deductStock(int qty) { quantity -= qty; }

        public void displayInfo() {
            System.out.println("  Name  : " + itemName);
            System.out.println("  Price : Rs." + itemPrice);
            System.out.println("  Stock : " + quantity);
        }
    }

    // -----------------------------------------------
    // FOOD — 0% GST
    // Grains & Flour buy 5+ → 5% off
    // Any food buy 5+ → 10% off
    // Expired items blocked
    // -----------------------------------------------
    static class Food extends Item {
        private String expiryDate;

        public Food(String itemName, double itemPrice, String subCategory, int quantity, String expiryDate) {
            super(itemName, itemPrice, "Food", subCategory, quantity);
            this.expiryDate = expiryDate;
        }

        public boolean isExpired() {
            return LocalDate.now().isAfter(LocalDate.parse(expiryDate));
        }

        @Override
        public boolean canPurchase(int qty) {
            if (isExpired()) {
                System.out.println("  [Error] '" + itemName + "' is expired! Cannot purchase.");
                return false;
            }
            return super.canPurchase(qty);
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = itemPrice * qty;
            double discount = 0;
            String discountNote = "";

            if (subCategory.equalsIgnoreCase("Grains & Flour") && qty >= 5) {
                discount = subTotal * 0.05;
                discountNote = "Bulk 5%";
            } else if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal - discount;

            System.out.println("\n  ========== BILL ==========");
            System.out.println("  Product  : " + itemName);
            System.out.println("  Category : Food > " + subCategory);
            System.out.println("  Expiry   : " + expiryDate);
            System.out.println("  Qty      : " + qty);
            System.out.printf( "  Price    : Rs.%.2f each%n", itemPrice);
            System.out.printf( "  SubTotal : Rs.%.2f%n", subTotal);
            System.out.println("  GST      : 0% (Food is tax exempt)");
            if (discount > 0)
                System.out.printf("  Discount (%s): - Rs.%.2f%n", discountNote, discount);
            System.out.printf( "  TOTAL    : Rs.%.2f%n", total);
            System.out.println("  ==========================\n");

            return total;
        }

        @Override
        public void displayInfo() {
            System.out.println("  Name   : " + itemName);
            System.out.println("  Price  : Rs." + itemPrice);
            System.out.println("  Stock  : " + quantity);
            System.out.println("  Expiry : " + expiryDate + (isExpired() ? " [EXPIRED ❌]" : " [Valid ✓]"));
        }
    }

    // -----------------------------------------------
    // ELECTRONICS — 18% GST
    // Buy 5+ → 10% off
    // -----------------------------------------------
    static class Electronics extends Item {
        private int warrantyMonths;
        private static final double GST = 0.18;

        public Electronics(String itemName, double itemPrice, String subCategory, int quantity, int warrantyMonths) {
            super(itemName, itemPrice, "Electronics", subCategory, quantity);
            this.warrantyMonths = warrantyMonths;
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = itemPrice * qty;
            double gst      = subTotal * GST;
            double discount = 0;
            String discountNote = "";

            if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;

            System.out.println("\n  ========== BILL ==========");
            System.out.println("  Product   : " + itemName);
            System.out.println("  Category  : Electronics > " + subCategory);
            System.out.println("  Warranty  : " + warrantyMonths + " months");
            System.out.println("  Qty       : " + qty);
            System.out.printf( "  Price     : Rs.%.2f each%n", itemPrice);
            System.out.printf( "  SubTotal  : Rs.%.2f%n", subTotal);
            System.out.printf( "  GST 18%%   : + Rs.%.2f%n", gst);
            if (discount > 0)
                System.out.printf("  Discount (%s): - Rs.%.2f%n", discountNote, discount);
            System.out.printf( "  TOTAL     : Rs.%.2f%n", total);
            System.out.println("  ==========================\n");

            return total;
        }

        @Override
        public void displayInfo() {
            System.out.println("  Name     : " + itemName);
            System.out.println("  Price    : Rs." + itemPrice);
            System.out.println("  Stock    : " + quantity);
            System.out.println("  Warranty : " + warrantyMonths + " months");
        }
    }

    // -----------------------------------------------
    // CLOTHING — 12% GST
    // Traditional → 15% festive discount
    // Buy 5+ → 10% off
    // -----------------------------------------------
    static class Clothing extends Item {
        private String size;
        private static final double GST = 0.12;

        public Clothing(String itemName, double itemPrice, String subCategory, int quantity, String size) {
            super(itemName, itemPrice, "Clothing", subCategory, quantity);
            this.size = size;
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = itemPrice * qty;
            double gst      = subTotal * GST;
            double discount = 0;
            String discountNote = "";

            if (subCategory.equalsIgnoreCase("Traditional")) {
                discount = subTotal * 0.15;
                discountNote = "Festive 15%";
            } else if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;

            System.out.println("\n  ========== BILL ==========");
            System.out.println("  Product   : " + itemName);
            System.out.println("  Category  : Clothing > " + subCategory);
            System.out.println("  Size      : " + size);
            System.out.println("  Qty       : " + qty);
            System.out.printf( "  Price     : Rs.%.2f each%n", itemPrice);
            System.out.printf( "  SubTotal  : Rs.%.2f%n", subTotal);
            System.out.printf( "  GST 12%%   : + Rs.%.2f%n", gst);
            if (discount > 0)
                System.out.printf("  Discount (%s): - Rs.%.2f%n", discountNote, discount);
            System.out.printf( "  TOTAL     : Rs.%.2f%n", total);
            System.out.println("  ==========================\n");

            return total;
        }

        @Override
        public void displayInfo() {
            System.out.println("  Name  : " + itemName);
            System.out.println("  Price : Rs." + itemPrice);
            System.out.println("  Stock : " + quantity);
            System.out.println("  Size  : " + size);
        }
    }

    static Item[] items = new Item[100];
    static int count  = 0;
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

    static void browseAndBuy(String type, String sub) {
        Item[] list = new Item[100];
        int c = 0;
        for (int i = 0; i < count; i++)
            if (items[i].itemType.equalsIgnoreCase(type) &&
                items[i].subCategory.equalsIgnoreCase(sub))
                list[c++] = items[i];

        if (c == 0) { System.out.println("  No items found.\n"); return; }

        System.out.println("\n  -- " + sub + " --");
        for (int i = 0; i < c; i++) {
            System.out.printf("  %d.%n", i + 1);
            list[i].displayInfo();
            System.out.println();
        }

        System.out.println("  0. Back");
        Integer pick = getInt("  Pick a product: ");
        if (pick == null || pick == 0) return;
        if (pick < 1 || pick > c) { System.out.println("  Invalid choice.\n"); return; }

        Item selected = list[pick - 1];

        Integer qty = getInt("  How many do you want to buy? ");
        if (qty == null) return;

        if (!selected.canPurchase(qty)) return;

        selected.calculateBill(qty);  // POLYMORPHISM — correct version called automatically!
        selected.deductStock(qty);

        if (selected.quantity <= 5)
            System.out.println("  [Warning] Low stock for '" + selected.itemName + "'! Only " + selected.quantity + " left.\n");
    }

    static void checkLowStock() {
        System.out.println("\n  ---- Low Stock Alert (threshold <= 5) ----");
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (items[i].quantity <= 5) {
                System.out.println("  [LOW] " + items[i].itemName +
                        " (" + items[i].itemType + " > " + items[i].subCategory +
                        ") → Only " + items[i].quantity + " left.");
                found = true;
            }
        }
        if (!found) System.out.println("  All products have sufficient stock.");
        System.out.println();
    }

    public static void main(String[] args) {

        // Food - Fruits & Vegetables
        items[count++] = new Food("Apple",          30.0,  "Fruits & Vegetables", 50, "2026-06-01");
        items[count++] = new Food("Banana",         20.0,  "Fruits & Vegetables", 40, "2026-03-20");
        items[count++] = new Food("Spinach",        15.0,  "Fruits & Vegetables", 30, "2026-03-18");
        items[count++] = new Food("Mango",          50.0,  "Fruits & Vegetables", 20, "2026-05-10");
        // Food - Dairy
        items[count++] = new Food("Milk",           55.0,  "Dairy",               30, "2026-03-15");
        items[count++] = new Food("Butter",         90.0,  "Dairy",               20, "2026-05-01");
        items[count++] = new Food("Curd",           40.0,  "Dairy",               25, "2026-03-12");
        // Food - Grains & Flour (one expired to demo blocked purchase)
        items[count++] = new Food("Basmati Rice",   60.0,  "Grains & Flour",      40, "2026-12-01");
        items[count++] = new Food("Wheat Flour",    45.0,  "Grains & Flour",      30, "2026-11-01");
        items[count++] = new Food("Rava",           35.0,  "Grains & Flour",      25, "2024-01-01"); // EXPIRED
        // Electronics - Mobile Accessories
        items[count++] = new Electronics("Mobile Charger",  499.0,  "Mobile Accessories", 15, 12);
        items[count++] = new Electronics("Earphones",       299.0,  "Mobile Accessories", 20,  6);
        items[count++] = new Electronics("Phone Case",      149.0,  "Mobile Accessories", 30,  6);
        // Electronics - Appliances
        items[count++] = new Electronics("Fan",             1200.0, "Appliances",          4, 12);
        items[count++] = new Electronics("Washing Machine", 8999.0, "Appliances",          3, 24);
        // Electronics - Lighting
        items[count++] = new Electronics("LED Bulb",         180.0, "Lighting",            2,  6);
        items[count++] = new Electronics("Tube Light",       350.0, "Lighting",           10, 12);
        // Clothing - T-Shirts
        items[count++] = new Clothing("White T-Shirt",  350.0, "T-Shirts",   20, "M");
        items[count++] = new Clothing("Black T-Shirt",  400.0, "T-Shirts",   15, "L");
        // Clothing - Shirts
        items[count++] = new Clothing("Formal Shirt",   799.0, "Shirts",     10, "M");
        items[count++] = new Clothing("Casual Shirt",   599.0, "Shirts",     12, "L");
        // Clothing - Jeans
        items[count++] = new Clothing("Blue Jeans",     899.0, "Jeans",      10, "M");
        items[count++] = new Clothing("Black Jeans",    999.0, "Jeans",       8, "L");
        // Clothing - Traditional
        items[count++] = new Clothing("Saree",         1200.0, "Traditional", 5, "Free Size");
        items[count++] = new Clothing("Kurta",          699.0, "Traditional", 8, "M");

        boolean running = true;
        while (running) {
            System.out.println("\n===== POLYMORPHISM DEMO =====");
            System.out.println("1. Food Section");
            System.out.println("2. Electronics Section");
            System.out.println("3. Clothing Section");
            System.out.println("4. Low Stock Alert");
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
                        if      (fc == 1) browseAndBuy("Food", "Fruits & Vegetables");
                        else if (fc == 2) browseAndBuy("Food", "Dairy");
                        else if (fc == 3) browseAndBuy("Food", "Grains & Flour");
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
                        if      (ec == 1) browseAndBuy("Electronics", "Mobile Accessories");
                        else if (ec == 2) browseAndBuy("Electronics", "Appliances");
                        else if (ec == 3) browseAndBuy("Electronics", "Lighting");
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
                        if      (cc == 1) browseAndBuy("Clothing", "T-Shirts");
                        else if (cc == 2) browseAndBuy("Clothing", "Shirts");
                        else if (cc == 3) browseAndBuy("Clothing", "Jeans");
                        else if (cc == 4) browseAndBuy("Clothing", "Traditional");
                        else if (cc == 0) clothRunning = false;
                        else System.out.println("  Invalid choice.\n");
                    }
                    break;

                case 4:
                    checkLowStock();
                    break;

                case 0:
                    System.out.println("\n  Exiting Polymorphism Demo. Bye!");
                    running = false;
                    break;

                default:
                    System.out.println("  Invalid choice.\n");
            }
        }
        sc.close();
    }
}