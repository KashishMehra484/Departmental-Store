import java.util.Scanner;
import java.time.LocalDate;

public class DepartmentalStore {

    // ============================================================
    // ENCAPSULATION — Product class with private fields
    // ============================================================
    static class Product {
        private String name;
        private double price;
        private int    quantity;
        private String category;
        private String subCategory;

        public Product(String name, double price, int quantity, String category, String subCategory) {
            this.name        = name;
            this.price       = price;
            this.quantity    = quantity;
            this.category    = category;
            this.subCategory = subCategory;
        }

        public String getName()        { return name; }
        public double getPrice()       { return price; }
        public int    getQuantity()    { return quantity; }
        public String getCategory()    { return category; }
        public String getSubCategory() { return subCategory; }

        public boolean setPrice(double price) {
            if (price < 0) { System.out.println("  [Error] Price cannot be negative."); return false; }
            this.price = price; return true;
        }
        public boolean setQuantity(int qty) {
            if (qty < 0) { System.out.println("  [Error] Quantity cannot be negative."); return false; }
            this.quantity = qty; return true;
        }
        public boolean setName(String name) {
            if (name == null || name.trim().isEmpty()) { System.out.println("  [Error] Name cannot be empty."); return false; }
            this.name = name; return true;
        }
    }

    // ============================================================
    // INHERITANCE — Item base class, Food/Electronics/Clothing extend it
    // ============================================================
    static abstract class Item {
        protected Product product;

        public Item(Product product) {
            this.product = product;
        }

        // POLYMORPHISM — same method, different behavior per subclass
        public abstract double calculateBill(int qty);

        public boolean canPurchase(int qty) {
            if (qty <= 0) {
                System.out.println("  [Error] Quantity must be greater than 0.");
                return false;
            }
            if (product.getQuantity() < qty) {
                System.out.println("  [Error] Not enough stock. Available: " + product.getQuantity());
                return false;
            }
            return true;
        }

        public void deductStock(int qty) {
            product.setQuantity(product.getQuantity() - qty);
        }

        public void displayInfo() {
            System.out.println("  Name  : " + product.getName());
            System.out.println("  Price : Rs." + product.getPrice());
            System.out.println("  Stock : " + product.getQuantity());
        }
    }

    // FOOD child class
    static class Food extends Item {
        private String expiryDate;
        private boolean isSeasonal;
        private int     seasonStart; // month number
        private int     seasonEnd;

        public Food(Product product, String expiryDate, boolean isSeasonal, int seasonStart, int seasonEnd) {
            super(product);
            this.expiryDate  = expiryDate;
            this.isSeasonal  = isSeasonal;
            this.seasonStart = seasonStart;
            this.seasonEnd   = seasonEnd;
        }

        public Food(Product product, String expiryDate) {
            this(product, expiryDate, false, 0, 0);
        }

        public boolean isExpired() {
            return LocalDate.now().isAfter(LocalDate.parse(expiryDate));
        }

        public boolean isInSeason() {
            if (!isSeasonal) return true;
            int month = LocalDate.now().getMonthValue();
            return month >= seasonStart && month <= seasonEnd;
        }

        @Override
        public boolean canPurchase(int qty) {
            if (isExpired()) {
                System.out.println("  [Error] '" + product.getName() + "' is expired! Cannot purchase.");
                return false;
            }
            if (!isInSeason()) {
                System.out.println("  [Error] '" + product.getName() + "' is out of season! Available March-June only.");
                return false;
            }
            return super.canPurchase(qty);
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = product.getPrice() * qty;
            double discount = 0;
            String discountNote = "";

            if (product.getSubCategory().equalsIgnoreCase("Grains & Flour") && qty >= 5) {
                discount = subTotal * 0.05;
                discountNote = "Bulk 5%";
            } else if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal - discount;

            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST: 0%%", product.getName(), qty, product.getPrice());
            if (discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", discountNote, discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", total);

            return total;
        }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Expiry : " + expiryDate + (isExpired() ? " [EXPIRED ❌]" : " [Valid ✓]"));
            if (isSeasonal) System.out.println("  Season : " + getMonthName(seasonStart) + " - " + getMonthName(seasonEnd) + (isInSeason() ? " [In Season ✓]" : " [Out of Season ❌]"));
        }
    }

    // CUSTOM CATEGORY child class (e.g., Medicine, Sports, Stationery)
    static class CustomItem extends Item {
        private double gstRate;
        private String details;

        public CustomItem(Product product, double gstRate, String details) {
            super(product);
            this.gstRate = gstRate;
            this.details = details == null ? "" : details.trim();
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = product.getPrice() * qty;
            double gst      = subTotal * gstRate;
            double discount = 0;
            String discountNote = "";

            if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;

            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST %.0f%%: +Rs.%.2f",
                    product.getName(), qty, product.getPrice(), gstRate * 100, gst);
            if (discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", discountNote, discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", total);

            return total;
        }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Category : " + product.getCategory() + " | GST: " + Math.round(gstRate * 100) + "%");
            if (!details.isEmpty()) System.out.println("  Details  : " + details);
        }
    }

    // ELECTRONICS child class
    static class Electronics extends Item {
        private int    warrantyMonths;
        private static final double GST = 0.18;

        public Electronics(Product product, int warrantyMonths) {
            super(product);
            this.warrantyMonths = warrantyMonths;
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = product.getPrice() * qty;
            double gst      = subTotal * GST;
            double discount = 0;
            String discountNote = "";

            if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;

            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST 18%%: +Rs.%.2f", product.getName(), qty, product.getPrice(), gst);
            if (discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", discountNote, discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", total);

            return total;
        }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Warranty : " + warrantyMonths + " months");
        }
    }

    // CLOTHING child class
    static class Clothing extends Item {
        private String size;
        private boolean isSeasonal;
        private int     seasonStart;
        private int     seasonEnd;
        private static final double GST = 0.12;

        public Clothing(Product product, String size, boolean isSeasonal, int seasonStart, int seasonEnd) {
            super(product);
            this.size        = size;
            this.isSeasonal  = isSeasonal;
            this.seasonStart = seasonStart;
            this.seasonEnd   = seasonEnd;
        }

        public Clothing(Product product, String size) {
            this(product, size, false, 0, 0);
        }

        public boolean isInSeason() {
            if (!isSeasonal) return true;
            int month = LocalDate.now().getMonthValue();
            return month >= seasonStart && month <= seasonEnd;
        }

        @Override
        public boolean canPurchase(int qty) {
            if (!isInSeason()) {
                System.out.println("  [Error] '" + product.getName() + "' is out of season! Available November-February only.");
                return false;
            }
            return super.canPurchase(qty);
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = product.getPrice() * qty;
            double gst      = subTotal * GST;
            double discount = 0;
            String discountNote = "";

            if (product.getSubCategory().equalsIgnoreCase("Traditional")) {
                discount = subTotal * 0.15;
                discountNote = "Festive 15%";
            } else if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;

            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST 12%%: +Rs.%.2f", product.getName(), qty, product.getPrice(), gst);
            if (discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", discountNote, discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", total);

            return total;
        }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Size : " + size);
            if (isSeasonal) System.out.println("  Season : " + getMonthName(seasonStart) + " - " + getMonthName(seasonEnd) + (isInSeason() ? " [In Season ✓]" : " [Out of Season ❌]"));
        }
    }

    // CUSTOM CATEGORY child class (e.g., Medicine, Sports, Stationery)
    static class CustomItem extends Item {
        private double gstRate;
        private String details;

        public CustomItem(Product product, double gstRate, String details) {
            super(product);
            this.gstRate = gstRate;
            this.details = details == null ? "" : details.trim();
        }

        @Override
        public double calculateBill(int qty) {
            double subTotal = product.getPrice() * qty;
            double gst      = subTotal * gstRate;
            double discount = 0;
            String discountNote = "";

            if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;

            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST %.0f%%: +Rs.%.2f",
                    product.getName(), qty, product.getPrice(), gstRate * 100, gst);
            if (discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", discountNote, discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", total);

            return total;
        }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.println("  Category : " + product.getCategory() + " | GST: " + Math.round(gstRate * 100) + "%");
            if (!details.isEmpty()) System.out.println("  Details  : " + details);
        }
    }

    // ============================================================
    // ABSTRACTION — StoreOperations abstract, StoreManager implements
    // ============================================================
    static abstract class StoreOperations {
        public abstract void addItem(Item item);
        public abstract Item[] searchByName(String name);
        public abstract Item[] getBySubCategory(String category, String subCategory);
        public abstract void updateStock(Item item, int newQty);
        public abstract void updatePrice(Item item, double newPrice);
        public abstract void checkLowStock();
    }

    static class StoreManager extends StoreOperations {
        private Item[] items = new Item[200];
        private int    count = 0;

        @Override
        public void addItem(Item item) {
            items[count++] = item;
        }

        @Override
        public Item[] searchByName(String name) {
            Item[] result = new Item[100];
            int c = 0;
            for (int i = 0; i < count; i++)
                if (items[i].product.getName().toLowerCase().contains(name.toLowerCase()))
                    result[c++] = items[i];
            return java.util.Arrays.copyOf(result, c);
        }

        @Override
        public Item[] getBySubCategory(String category, String subCategory) {
            Item[] result = new Item[100];
            int c = 0;
            for (int i = 0; i < count; i++)
                if (items[i].product.getCategory().equalsIgnoreCase(category) &&
                    items[i].product.getSubCategory().equalsIgnoreCase(subCategory))
                    result[c++] = items[i];
            return java.util.Arrays.copyOf(result, c);
        }

        @Override
        public void updateStock(Item item, int newQty) {
            if (item.product.setQuantity(newQty))
                System.out.println("  [Success] Stock for '" + item.product.getName() + "' updated to " + newQty);
        }

        @Override
        public void updatePrice(Item item, double newPrice) {
            if (item.product.setPrice(newPrice))
                System.out.println("  [Success] Price for '" + item.product.getName() + "' updated to Rs." + newPrice);
        }

        @Override
        public void checkLowStock() {
            System.out.println("\n  ---- Low Stock Alert (threshold <= 5) ----");
            boolean found = false;
            for (int i = 0; i < count; i++) {
                if (items[i].product.getQuantity() <= 5) {
                    System.out.println("  [LOW] " + items[i].product.getName() +
                            " (" + items[i].product.getCategory() + " > " +
                            items[i].product.getSubCategory() + ") → Only " +
                            items[i].product.getQuantity() + " left.");
                    found = true;
                }
            }
            if (!found) System.out.println("  All products have sufficient stock.");
            System.out.println();
        }

        public Item[] getAllItems() {
            return java.util.Arrays.copyOf(items, count);
        }

        public String[] getCustomCategories() {
            java.util.ArrayList<String> list = new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                String c = items[i].product.getCategory();
                if (c.equalsIgnoreCase("Food") || c.equalsIgnoreCase("Electronics") || c.equalsIgnoreCase("Clothing")) {
                    continue;
                }
                boolean exists = false;
                for (String existing : list) {
                    if (existing.equalsIgnoreCase(c)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) list.add(c);
            }
            return list.toArray(new String[0]);
        }

        public String[] getSubCategories(String category) {
            java.util.ArrayList<String> list = new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                if (items[i].product.getCategory().equalsIgnoreCase(category)) {
                    String s = items[i].product.getSubCategory();
                    boolean exists = false;
                    for (String existing : list) {
                        if (existing.equalsIgnoreCase(s)) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) list.add(s);
                }
            }
            return list.toArray(new String[0]);
        }
    }

    // ============================================================
    // CART
    // ============================================================
    static Item[]  cartItems = new Item[100];
    static int[]   cartQtys  = new int[100];
    static int     cartCount = 0;

    static void addToCart(Item item, int qty) {
        // Check if already in cart
        for (int i = 0; i < cartCount; i++) {
            if (cartItems[i] == item) {
                cartQtys[i] += qty;
                System.out.println("  [Cart] Updated '" + item.product.getName() + "' quantity to " + cartQtys[i]);
                return;
            }
        }
        cartItems[cartCount] = item;
        cartQtys[cartCount]  = qty;
        cartCount++;
        System.out.println("  [Cart] '" + item.product.getName() + "' x" + qty + " added to cart!");
    }

    static void viewCart() {
        if (cartCount == 0) { System.out.println("  Cart is empty.\n"); return; }
        System.out.println("\n  ---- YOUR CART ----");
        for (int i = 0; i < cartCount; i++)
            System.out.printf("  %d. %-20s x%d @ Rs.%.2f%n",
                    i + 1, cartItems[i].product.getName(), cartQtys[i], cartItems[i].product.getPrice());
        System.out.println();
    }

    static void removeFromCart() {
        if (cartCount == 0) { System.out.println("  Cart is empty.\n"); return; }
        viewCart();
        Integer pick = getInt("  Pick item number to remove (0 to cancel): ");
        if (pick == null || pick == 0) return;
        if (pick < 1 || pick > cartCount) { System.out.println("  Invalid choice.\n"); return; }
        System.out.println("  [Cart] '" + cartItems[pick-1].product.getName() + "' removed from cart.");
        for (int i = pick - 1; i < cartCount - 1; i++) {
            cartItems[i] = cartItems[i + 1];
            cartQtys[i]  = cartQtys[i + 1];
        }
        cartCount--;
    }

    static void checkout() {
        if (cartCount == 0) { System.out.println("  Cart is empty!\n"); return; }

        // Validate all items first
        for (int i = 0; i < cartCount; i++) {
            if (!cartItems[i].canPurchase(cartQtys[i])) {
                System.out.println("  [Error] Cannot checkout. Fix cart first.\n");
                return;
            }
        }

        System.out.println("\n  ==================== FINAL BILL ====================");
        System.out.println("  DEPARTMENTAL STORE");
        System.out.println("  Date: " + LocalDate.now());
        System.out.println("  ----------------------------------------------------");

        double grandTotal = 0;
        for (int i = 0; i < cartCount; i++) {
            // POLYMORPHISM in action — correct calculateBill() called per type
            double itemTotal = cartItems[i].calculateBill(cartQtys[i]);
            grandTotal += itemTotal;
            cartItems[i].deductStock(cartQtys[i]);
        }

        System.out.println("  ----------------------------------------------------");
        System.out.printf( "  GRAND TOTAL  : Rs.%.2f%n", grandTotal);
        System.out.println("  ====================================================\n");
        System.out.println("  Thank you for shopping with us!\n");

        // Check low stock after purchase
        for (int i = 0; i < cartCount; i++)
            if (cartItems[i].product.getQuantity() <= 5)
                System.out.println("  [Warning] Low stock: '" + cartItems[i].product.getName() + "' → Only " + cartItems[i].product.getQuantity() + " left.");

        // Clear cart
        cartCount = 0;
        System.out.println();
    }

    // ============================================================
    // HELPERS
    // ============================================================
    static Scanner sc = new Scanner(System.in);

    static Integer getInt(String prompt) {
        System.out.print(prompt);
        if (sc.hasNextInt()) return sc.nextInt();
        sc.next();
        System.out.println("  [Error] Invalid input. Going back.");
        return null;
    }

    static Double getDouble(String prompt) {
        System.out.print(prompt);
        if (sc.hasNextDouble()) return sc.nextDouble();
        sc.next();
        System.out.println("  [Error] Invalid input. Going back.");
        return null;
    }

    static String getMonthName(int month) {
        String[] months = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                               "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return months[month];
    }

    static void browseSubCategory(StoreManager store, String category, String subCategory) {
        Item[] list = store.getBySubCategory(category, subCategory);
        if (list.length == 0) { System.out.println("  No items found.\n"); return; }

        boolean subRunning = true;
        while (subRunning) {
            System.out.println("\n  -- " + subCategory + " --");
            for (int i = 0; i < list.length; i++) {
                System.out.printf("%n  %d.%n", i + 1);
                list[i].displayInfo();
            }
            System.out.println("\n  0. Back");

            Integer pick = getInt("  Pick a product: ");
            if (pick == null || pick == 0) { subRunning = false; break; }
            if (pick < 1 || pick > list.length) { System.out.println("  Invalid choice.\n"); continue; }

            Item selected = list[pick - 1];
            System.out.println("\n  Selected: " + selected.product.getName());
            System.out.println("  1. Add to Cart");
            System.out.println("  0. Back");

            Integer action = getInt("  Choose: ");
            if (action == null || action == 0) continue;
            if (action == 1) {
                Integer qty = getInt("  How many? ");
                if (qty == null) continue;
                if (!selected.canPurchase(qty)) continue;
                addToCart(selected, qty);
            } else {
                System.out.println("  Invalid choice.\n");
            }
        }
    }

    static void searchItems(StoreManager store) {
        sc.nextLine();
        System.out.print("  Enter product name to search: ");
        String name = sc.nextLine();
        Item[] results = store.searchByName(name);

        if (results.length == 0) { System.out.println("  No products found for '" + name + "'\n"); return; }

        System.out.println("\n  -- Search Results for '" + name + "' --");
        for (int i = 0; i < results.length; i++) {
            System.out.printf("%n  %d.%n", i + 1);
            results[i].displayInfo();
        }

        System.out.println("\n  0. Back");
        Integer pick = getInt("  Pick a product to add to cart: ");
        if (pick == null || pick == 0) return;
        if (pick < 1 || pick > results.length) { System.out.println("  Invalid choice.\n"); return; }

        Item selected = results[pick - 1];
        Integer qty = getInt("  How many? ");
        if (qty == null) return;
        if (!selected.canPurchase(qty)) return;
        addToCart(selected, qty);
    }

    static void updateStockMenu(StoreManager store, String category, String subCategory) {
        Item[] list = store.getBySubCategory(category, subCategory);
        if (list.length == 0) { System.out.println("  No items found.\n"); return; }

        System.out.println("\n  -- " + subCategory + " --");
        for (int i = 0; i < list.length; i++)
            System.out.printf("  %d. %-20s | Stock: %d%n", i + 1, list[i].product.getName(), list[i].product.getQuantity());

        System.out.println("  0. Back");
        Integer pick = getInt("  Pick a product: ");
        if (pick == null || pick == 0) return;
        if (pick < 1 || pick > list.length) { System.out.println("  Invalid choice.\n"); return; }

        Integer newQty = getInt("  Enter New Stock: ");
        if (newQty == null) return;
        store.updateStock(list[pick - 1], newQty);
    }

    static void updatePriceMenu(StoreManager store, String category, String subCategory) {
        Item[] list = store.getBySubCategory(category, subCategory);
        if (list.length == 0) { System.out.println("  No items found.\n"); return; }

        System.out.println("\n  -- " + subCategory + " --");
        for (int i = 0; i < list.length; i++)
            System.out.printf("  %d. %-20s | Price: Rs.%.2f%n", i + 1, list[i].product.getName(), list[i].product.getPrice());

        System.out.println("  0. Back");
        Integer pick = getInt("  Pick a product: ");
        if (pick == null || pick == 0) return;
        if (pick < 1 || pick > list.length) { System.out.println("  Invalid choice.\n"); return; }

        Double newPrice = getDouble("  Enter New Price: ");
        if (newPrice == null) return;
        store.updatePrice(list[pick - 1], newPrice);
    }

    static String[] pickCustomCategoryAndSub(StoreManager store) {
        String[] customCats = store.getCustomCategories();
        if (customCats.length == 0) {
            System.out.println("  No custom categories added yet. Use option 10 (Add New Product) to add one.\n");
            return null;
        }
        System.out.println("\n  -- OTHER / CUSTOM CATEGORIES --");
        for (int i = 0; i < customCats.length; i++) {
            System.out.println("  " + (i + 1) + ". " + customCats[i]);
        }
        System.out.println("  0. Back");
        Integer cc = getInt("  Choose category: ");
        if (cc == null || cc == 0) return null;
        if (cc < 1 || cc > customCats.length) {
            System.out.println("  Invalid choice.\n");
            return null;
        }
        String chosenCat = customCats[cc - 1];
        String[] subs = store.getSubCategories(chosenCat);
        if (subs.length == 0) {
            System.out.println("  No sub-categories found.\n");
            return null;
        }
        System.out.println("\n  -- " + chosenCat.toUpperCase() + " SUB-CATEGORIES --");
        for (int i = 0; i < subs.length; i++) {
            System.out.println("  " + (i + 1) + ". " + subs[i]);
        }
        System.out.println("  0. Back");
        Integer scPick = getInt("  Choose sub-category: ");
        if (scPick == null || scPick == 0) return null;
        if (scPick < 1 || scPick > subs.length) {
            System.out.println("  Invalid choice.\n");
            return null;
        }
        return new String[]{chosenCat, subs[scPick - 1]};
    }

    // ============================================================
    // MAIN
    // ============================================================
    public static void main(String[] args) {

        StoreManager store = new StoreManager();

        // Food - Fruits & Vegetables (Mango is seasonal: March-June)
        store.addItem(new Food(new Product("Apple",   30.0, 50, "Food", "Fruits & Vegetables"), "2026-06-01"));
        store.addItem(new Food(new Product("Banana",  20.0, 40, "Food", "Fruits & Vegetables"), "2026-03-20"));
        store.addItem(new Food(new Product("Spinach", 15.0, 30, "Food", "Fruits & Vegetables"), "2026-03-18"));
        store.addItem(new Food(new Product("Mango",   50.0, 20, "Food", "Fruits & Vegetables"), "2026-05-10", true, 3, 6));
        // Food - Dairy
        store.addItem(new Food(new Product("Milk",   55.0, 30, "Food", "Dairy"), "2026-03-15"));
        store.addItem(new Food(new Product("Butter", 90.0, 20, "Food", "Dairy"), "2026-05-01"));
        store.addItem(new Food(new Product("Curd",   40.0, 25, "Food", "Dairy"), "2026-03-12"));
        // Food - Grains & Flour (Rava is expired to demo)
        store.addItem(new Food(new Product("Basmati Rice", 60.0, 40, "Food", "Grains & Flour"), "2026-12-01"));
        store.addItem(new Food(new Product("Wheat Flour",  45.0, 30, "Food", "Grains & Flour"), "2026-11-01"));
        store.addItem(new Food(new Product("Rava",         35.0, 25, "Food", "Grains & Flour"), "2024-01-01")); // EXPIRED
        // Electronics - Mobile Accessories
        store.addItem(new Electronics(new Product("Mobile Charger", 499.0,  15, "Electronics", "Mobile Accessories"), 12));
        store.addItem(new Electronics(new Product("Earphones",      299.0,  20, "Electronics", "Mobile Accessories"),  6));
        store.addItem(new Electronics(new Product("Phone Case",     149.0,  30, "Electronics", "Mobile Accessories"),  6));
        // Electronics - Appliances
        store.addItem(new Electronics(new Product("Fan",             1200.0, 4, "Electronics", "Appliances"), 12));
        store.addItem(new Electronics(new Product("Washing Machine", 8999.0, 3, "Electronics", "Appliances"), 24));
        // Electronics - Lighting
        store.addItem(new Electronics(new Product("LED Bulb",   180.0, 2,  "Electronics", "Lighting"), 6));
        store.addItem(new Electronics(new Product("Tube Light", 350.0, 10, "Electronics", "Lighting"), 12));
        // Clothing - T-Shirts
        store.addItem(new Clothing(new Product("White T-Shirt", 350.0, 20, "Clothing", "T-Shirts"), "M"));
        store.addItem(new Clothing(new Product("Black T-Shirt", 400.0, 15, "Clothing", "T-Shirts"), "L"));
        // Clothing - Shirts
        store.addItem(new Clothing(new Product("Formal Shirt", 799.0, 10, "Clothing", "Shirts"), "M"));
        store.addItem(new Clothing(new Product("Casual Shirt", 599.0, 12, "Clothing", "Shirts"), "L"));
        // Clothing - Jeans
        store.addItem(new Clothing(new Product("Blue Jeans",  899.0, 10, "Clothing", "Jeans"), "M"));
        store.addItem(new Clothing(new Product("Black Jeans", 999.0,  8, "Clothing", "Jeans"), "L"));
        // Clothing - Traditional
        store.addItem(new Clothing(new Product("Saree", 1200.0, 5, "Clothing", "Traditional"), "Free Size"));
        store.addItem(new Clothing(new Product("Kurta",  699.0, 8, "Clothing", "Traditional"), "M"));
        // Clothing - Seasonal (Woollen Jacket: November-February)
        store.addItem(new Clothing(new Product("Woollen Jacket", 1499.0, 10, "Clothing", "Winter Wear"), "XL", true, 11, 2));

        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║   DEPARTMENTAL STORE TRACKING SYSTEM ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.println("  1. Food Section");
            System.out.println("  2. Electronics Section");
            System.out.println("  3. Clothing Section");
            System.out.println("  4. Search Product");
            System.out.println("  5. View Cart");
            System.out.println("  6. Remove from Cart");
            System.out.println("  7. Checkout");
            System.out.println("  8. Update Stock");
            System.out.println("  9. Update Price");
            System.out.println("  10. Add New Product");
            System.out.println("  11. Low Stock Alert");
            System.out.println("  12. Other / Custom Categories");
            System.out.println("  0. Exit");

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
                        if      (fc == 1) browseSubCategory(store, "Food", "Fruits & Vegetables");
                        else if (fc == 2) browseSubCategory(store, "Food", "Dairy");
                        else if (fc == 3) browseSubCategory(store, "Food", "Grains & Flour");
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
                        if      (ec == 1) browseSubCategory(store, "Electronics", "Mobile Accessories");
                        else if (ec == 2) browseSubCategory(store, "Electronics", "Appliances");
                        else if (ec == 3) browseSubCategory(store, "Electronics", "Lighting");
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
                        System.out.println("5. Winter Wear (Seasonal)");
                        System.out.println("0. Back");
                        Integer cc = getInt("Enter choice: ");
                        if (cc == null) continue;
                        if      (cc == 1) browseSubCategory(store, "Clothing", "T-Shirts");
                        else if (cc == 2) browseSubCategory(store, "Clothing", "Shirts");
                        else if (cc == 3) browseSubCategory(store, "Clothing", "Jeans");
                        else if (cc == 4) browseSubCategory(store, "Clothing", "Traditional");
                        else if (cc == 5) browseSubCategory(store, "Clothing", "Winter Wear");
                        else if (cc == 0) clothRunning = false;
                        else System.out.println("  Invalid choice.\n");
                    }
                    break;

                case 4:
                    searchItems(store);
                    break;

                case 5:
                    viewCart();
                    break;

                case 6:
                    removeFromCart();
                    break;

                case 7:
                    checkout();
                    break;

                case 8:
                    boolean usRunning = true;
                    while (usRunning) {
                        System.out.println("\n-- UPDATE STOCK --");
                        System.out.println("1. Food  2. Electronics  3. Clothing  4. Other  0. Back");
                        Integer uc = getInt("Enter choice: ");
                        if (uc == null || uc == 0) { usRunning = false; break; }
                        if (uc == 1) {
                            System.out.println("1. Fruits & Vegetables  2. Dairy  3. Grains & Flour");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) updateStockMenu(store, "Food", "Fruits & Vegetables");
                            else if (us == 2) updateStockMenu(store, "Food", "Dairy");
                            else if (us == 3) updateStockMenu(store, "Food", "Grains & Flour");
                        } else if (uc == 2) {
                            System.out.println("1. Mobile Accessories  2. Appliances  3. Lighting");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) updateStockMenu(store, "Electronics", "Mobile Accessories");
                            else if (us == 2) updateStockMenu(store, "Electronics", "Appliances");
                            else if (us == 3) updateStockMenu(store, "Electronics", "Lighting");
                        } else if (uc == 3) {
                            System.out.println("1. T-Shirts  2. Shirts  3. Jeans  4. Traditional  5. Winter Wear");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) updateStockMenu(store, "Clothing", "T-Shirts");
                            else if (us == 2) updateStockMenu(store, "Clothing", "Shirts");
                            else if (us == 3) updateStockMenu(store, "Clothing", "Jeans");
                            else if (us == 4) updateStockMenu(store, "Clothing", "Traditional");
                            else if (us == 5) updateStockMenu(store, "Clothing", "Winter Wear");
                        } else if (uc == 4) {
                            String[] pair = pickCustomCategoryAndSub(store);
                            if (pair != null) updateStockMenu(store, pair[0], pair[1]);
                        }
                        usRunning = false;
                    }
                    break;

                case 9:
                    boolean upRunning = true;
                    while (upRunning) {
                        System.out.println("\n-- UPDATE PRICE --");
                        System.out.println("1. Food  2. Electronics  3. Clothing  4. Other  0. Back");
                        Integer uc = getInt("Enter choice: ");
                        if (uc == null || uc == 0) { upRunning = false; break; }
                        if (uc == 1) {
                            System.out.println("1. Fruits & Vegetables  2. Dairy  3. Grains & Flour");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) updatePriceMenu(store, "Food", "Fruits & Vegetables");
                            else if (us == 2) updatePriceMenu(store, "Food", "Dairy");
                            else if (us == 3) updatePriceMenu(store, "Food", "Grains & Flour");
                        } else if (uc == 2) {
                            System.out.println("1. Mobile Accessories  2. Appliances  3. Lighting");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) updatePriceMenu(store, "Electronics", "Mobile Accessories");
                            else if (us == 2) updatePriceMenu(store, "Electronics", "Appliances");
                            else if (us == 3) updatePriceMenu(store, "Electronics", "Lighting");
                        } else if (uc == 3) {
                            System.out.println("1. T-Shirts  2. Shirts  3. Jeans  4. Traditional  5. Winter Wear");
                            Integer us = getInt("Enter choice: ");
                            if (us == null) break;
                            if      (us == 1) updatePriceMenu(store, "Clothing", "T-Shirts");
                            else if (us == 2) updatePriceMenu(store, "Clothing", "Shirts");
                            else if (us == 3) updatePriceMenu(store, "Clothing", "Jeans");
                            else if (us == 4) updatePriceMenu(store, "Clothing", "Traditional");
                            else if (us == 5) updatePriceMenu(store, "Clothing", "Winter Wear");
                        } else if (uc == 4) {
                            String[] pair = pickCustomCategoryAndSub(store);
                            if (pair != null) updatePriceMenu(store, pair[0], pair[1]);
                        }
                        upRunning = false;
                    }
                    break;

                case 10:
                    sc.nextLine();
                    System.out.println("  Categories: Food / Electronics / Clothing / Other (or type any custom category, e.g. Medicine, Sports)");
                    System.out.print("  Category: ");     String cat = sc.nextLine().trim();
                    if (cat.equalsIgnoreCase("Other")) {
                        System.out.print("  Enter Custom Category Name: ");
                        cat = sc.nextLine().trim();
                    }
                    if (cat.isEmpty()) { System.out.println("  [Error] Category cannot be empty.\n"); break; }
                    System.out.print("  Sub-Category: "); String sub = sc.nextLine().trim();
                    System.out.print("  Name: ");         String n   = sc.nextLine().trim();
                    if (sub.isEmpty() || n.isEmpty()) { System.out.println("  [Error] Sub-Category and Name cannot be empty.\n"); break; }
                    Double p = getDouble("  Price: ");
                    if (p == null) break;
                    if (p < 0) { System.out.println("  [Error] Price cannot be negative.\n"); break; }
                    Integer q = getInt("  Quantity: ");
                    if (q == null) break;
                    if (q < 0) { System.out.println("  [Error] Quantity cannot be negative.\n"); break; }
                    Product newProd = new Product(n, p, q, cat, sub);
                    if (cat.equalsIgnoreCase("Food")) {
                        sc.nextLine();
                        System.out.print("  Expiry (YYYY-MM-DD): "); String exp = sc.nextLine();
                        store.addItem(new Food(newProd, exp));
                    } else if (cat.equalsIgnoreCase("Electronics")) {
                        Integer w = getInt("  Warranty (months): ");
                        if (w == null) break;
                        store.addItem(new Electronics(newProd, w));
                    } else if (cat.equalsIgnoreCase("Clothing")) {
                        sc.nextLine();
                        System.out.print("  Size: "); String sz = sc.nextLine();
                        store.addItem(new Clothing(newProd, sz));
                    } else {
                        Double gstPct = getDouble("  GST % (e.g. 5, 12, 18): ");
                        if (gstPct == null) break;
                        if (gstPct < 0) { System.out.println("  [Error] GST cannot be negative.\n"); break; }
                        sc.nextLine();
                        System.out.print("  Extra Details / Note (optional): "); String det = sc.nextLine();
                        store.addItem(new CustomItem(newProd, gstPct / 100.0, det));
                    }
                    System.out.println("  [Success] Product added!\n");
                    break;

                case 11:
                    store.checkLowStock();
                    break;

                case 12:
                    String[] pair = pickCustomCategoryAndSub(store);
                    if (pair != null) {
                        browseSubCategory(store, pair[0], pair[1]);
                    }
                    break;

                case 0:
                    System.out.println("\n  Thank you for using Departmental Store System. Bye!");
                    running = false;
                    break;

                default:
                    System.out.println("  Invalid choice.\n");
            }
        }
        sc.close();
    }
}