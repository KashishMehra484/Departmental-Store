import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.TreeSet;
import java.util.regex.Pattern;

public class DepartmentalStoreGUI {

    // ============================================================
    // BILL DETAIL
    // ============================================================
    static class BillDetail {
        String name;
        int qty;
        double price;
        double subTotal;
        double gstRate;
        double gstAmount;
        double discount;
        String discountNote;
        double total;

        public BillDetail(String name, int qty, double price, double subTotal, 
                          double gstRate, double gstAmount, double discount, String discountNote, double total) {
            this.name = name;
            this.qty = qty;
            this.price = price;
            this.subTotal = subTotal;
            this.gstRate = gstRate;
            this.gstAmount = gstAmount;
            this.discount = discount;
            this.discountNote = discountNote;
            this.total = total;
        }
    }

    // ============================================================
    // PRODUCT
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
            if (price < 0) return false;
            this.price = price; return true;
        }
        public boolean setQuantity(int qty) {
            if (qty < 0) return false;
            this.quantity = qty; return true;
        }
        public boolean setName(String name) {
            if (name == null || name.trim().isEmpty()) return false;
            this.name = name; return true;
        }
    }

    // ============================================================
    // ITEM (Abstract)
    // ============================================================
    static abstract class Item {
        protected Product product;

        public Item(Product product) {
            this.product = product;
        }

        public abstract BillDetail getBillDetail(int qty);
        public abstract double calculateBill(int qty);
        public abstract String getDetails();

        public boolean canPurchase(int qty) {
            if (qty <= 0) return false;
            if (product.getQuantity() < qty) return false;
            return true;
        }

        public void deductStock(int qty) {
            product.setQuantity(product.getQuantity() - qty);
        }
    }

    // ============================================================
    // FOOD
    // ============================================================
    static class Food extends Item {
        private String expiryDate;
        private boolean isSeasonal;
        private int     seasonStart;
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

        public String getExpiryDate() { return expiryDate; }
        public boolean isSeasonal() { return isSeasonal; }
        public int getSeasonStart() { return seasonStart; }
        public int getSeasonEnd() { return seasonEnd; }

        public boolean isExpired() {
            try {
                return LocalDate.now().isAfter(LocalDate.parse(expiryDate));
            } catch (Exception e) {
                return false;
            }
        }

        public boolean isInSeason() {
            if (!isSeasonal) return true;
            int month = LocalDate.now().getMonthValue();
            if (seasonStart <= seasonEnd) {
                return month >= seasonStart && month <= seasonEnd;
            } else {
                return month >= seasonStart || month <= seasonEnd;
            }
        }

        @Override
        public boolean canPurchase(int qty) {
            if (isExpired()) return false;
            if (!isInSeason()) return false;
            return super.canPurchase(qty);
        }

        @Override
        public BillDetail getBillDetail(int qty) {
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
            return new BillDetail(product.getName(), qty, product.getPrice(), subTotal, 0.0, 0.0, discount, discountNote, total);
        }

        @Override
        public double calculateBill(int qty) {
            BillDetail bd = getBillDetail(qty);
            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST: 0%%", bd.name, bd.qty, bd.price);
            if (bd.discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", bd.discountNote, bd.discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", bd.total);
            return bd.total;
        }

        @Override
        public String getDetails() {
            StringBuilder sb = new StringBuilder();
            sb.append("Expiry: ").append(expiryDate);
            if (isExpired()) {
                sb.append(" [EXPIRED ❌]");
            } else {
                sb.append(" [Valid ✓]");
            }
            if (isSeasonal) {
                sb.append(" | Season: ").append(getMonthName(seasonStart)).append("-").append(getMonthName(seasonEnd));
                if (isInSeason()) {
                    sb.append(" [In Season ✓]");
                } else {
                    sb.append(" [Out of Season ❌]");
                }
            }
            return sb.toString();
        }
    }

    // ============================================================
    // ELECTRONICS
    // ============================================================
    static class Electronics extends Item {
        private int warrantyMonths;
        private static final double GST = 0.18;

        public Electronics(Product product, int warrantyMonths) {
            super(product);
            this.warrantyMonths = warrantyMonths;
        }

        public int getWarrantyMonths() { return warrantyMonths; }

        @Override
        public BillDetail getBillDetail(int qty) {
            double subTotal = product.getPrice() * qty;
            double gst      = subTotal * GST;
            double discount = 0;
            String discountNote = "";

            if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;
            return new BillDetail(product.getName(), qty, product.getPrice(), subTotal, GST, gst, discount, discountNote, total);
        }

        @Override
        public double calculateBill(int qty) {
            BillDetail bd = getBillDetail(qty);
            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST 18%%: +Rs.%.2f", bd.name, bd.qty, bd.price, bd.gstAmount);
            if (bd.discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", bd.discountNote, bd.discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", bd.total);
            return bd.total;
        }

        @Override
        public String getDetails() {
            return "Warranty: " + warrantyMonths + " months";
        }
    }

    // ============================================================
    // CLOTHING
    // ============================================================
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

        public String getSize() { return size; }
        public boolean isSeasonal() { return isSeasonal; }
        public int getSeasonStart() { return seasonStart; }
        public int getSeasonEnd() { return seasonEnd; }

        public boolean isInSeason() {
            if (!isSeasonal) return true;
            int month = LocalDate.now().getMonthValue();
            if (seasonStart <= seasonEnd) {
                return month >= seasonStart && month <= seasonEnd;
            } else {
                return month >= seasonStart || month <= seasonEnd;
            }
        }

        @Override
        public boolean canPurchase(int qty) {
            if (!isInSeason()) return false;
            return super.canPurchase(qty);
        }

        @Override
        public BillDetail getBillDetail(int qty) {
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
            return new BillDetail(product.getName(), qty, product.getPrice(), subTotal, GST, gst, discount, discountNote, total);
        }

        @Override
        public double calculateBill(int qty) {
            BillDetail bd = getBillDetail(qty);
            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST 12%%: +Rs.%.2f", bd.name, bd.qty, bd.price, bd.gstAmount);
            if (bd.discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", bd.discountNote, bd.discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", bd.total);
            return bd.total;
        }

        @Override
        public String getDetails() {
            StringBuilder sb = new StringBuilder();
            sb.append("Size: ").append(size);
            if (isSeasonal) {
                sb.append(" | Season: ").append(getMonthName(seasonStart)).append("-").append(getMonthName(seasonEnd));
                if (isInSeason()) {
                    sb.append(" [In Season ✓]");
                } else {
                    sb.append(" [Out of Season ❌]");
                }
            }
            return sb.toString();
        }
    }

    // ============================================================
    // CUSTOM CATEGORY ITEM (Medicine, Sports, Stationery, etc.)
    // ============================================================
    static class CustomItem extends Item {
        private final double gstRate;
        private final String details;

        public CustomItem(Product product, double gstRate, String details) {
            super(product);
            this.gstRate = gstRate;
            this.details = details == null ? "" : details.trim();
        }

        @Override
        public BillDetail getBillDetail(int qty) {
            double subTotal = product.getPrice() * qty;
            double gst      = subTotal * gstRate;
            double discount = 0;
            String discountNote = "";

            if (qty >= 5) {
                discount = subTotal * 0.10;
                discountNote = "Bulk 10%";
            }

            double total = subTotal + gst - discount;
            return new BillDetail(product.getName(), qty, product.getPrice(), subTotal, gstRate, gst, discount, discountNote, total);
        }

        @Override
        public double calculateBill(int qty) {
            BillDetail bd = getBillDetail(qty);
            System.out.printf("  %-20s | Qty: %-3d | Rs.%-7.2f | GST %.0f%%: +Rs.%.2f",
                    bd.name, bd.qty, bd.price, bd.gstRate * 100, bd.gstAmount);
            if (bd.discount > 0) System.out.printf(" | Discount (%s): -Rs.%.2f", bd.discountNote, bd.discount);
            System.out.printf(" | Item Total: Rs.%.2f%n", bd.total);
            return bd.total;
        }

        @Override
        public String getDetails() {
            String gstText = "GST " + Math.round(gstRate * 100) + "%";
            if (details.isEmpty()) {
                return gstText;
            }
            return details + " | " + gstText;
        }
    }

    // ============================================================
    // ITEM WRAPPER FOR DROPDOWN SELECTOR
    // ============================================================
    static class ItemWrapper {
        Item item;

        ItemWrapper(Item item) {
            this.item = item;
        }

        @Override
        public String toString() {
            return item.product.getName() + " (Price: Rs." + item.product.getPrice() + " | Stock: " + item.product.getQuantity() + ")";
        }
    }

    // ============================================================
    // STORE OPERATIONS & STORE MANAGER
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
        private final ArrayList<Item> inventory = new ArrayList<>();
        private final ArrayList<CartItem> cart = new ArrayList<>();

        static class CartItem {
            Item item;
            int qty;
            BillDetail billDetail;

            CartItem(Item item, int qty) {
                this.item = item;
                this.qty = qty;
                this.billDetail = item.getBillDetail(qty);
            }

            void updateQty(int newQty) {
                this.qty = newQty;
                this.billDetail = item.getBillDetail(newQty);
            }
        }

        @Override
        public void addItem(Item item) {
            inventory.add(item);
        }

        @Override
        public Item[] searchByName(String name) {
            ArrayList<Item> result = new ArrayList<>();
            for (Item item : inventory) {
                if (item.product.getName().toLowerCase().contains(name.toLowerCase())) {
                    result.add(item);
                }
            }
            return result.toArray(new Item[0]);
        }

        @Override
        public Item[] getBySubCategory(String category, String subCategory) {
            ArrayList<Item> result = new ArrayList<>();
            for (Item item : inventory) {
                if (item.product.getCategory().equalsIgnoreCase(category) &&
                    item.product.getSubCategory().equalsIgnoreCase(subCategory)) {
                    result.add(item);
                }
            }
            return result.toArray(new Item[0]);
        }

        @Override
        public void updateStock(Item item, int newQty) {
            item.product.setQuantity(newQty);
        }

        @Override
        public void updatePrice(Item item, double newPrice) {
            item.product.setPrice(newPrice);
        }

        @Override
        public void checkLowStock() {
            // Handled dynamically in UI
        }

        public ArrayList<Item> getInventoryList() {
            return inventory;
        }

        public ArrayList<CartItem> getCartList() {
            return cart;
        }

        public void loadAllProducts() {
            // Food - Fruits & Vegetables (Mango is seasonal: March-June)
            addItem(new Food(new Product("Apple",   30.0, 50, "Food", "Fruits & Vegetables"), "2026-06-01"));
            addItem(new Food(new Product("Banana",  20.0, 40, "Food", "Fruits & Vegetables"), "2026-03-20"));
            addItem(new Food(new Product("Spinach", 15.0, 30, "Food", "Fruits & Vegetables"), "2026-03-18"));
            addItem(new Food(new Product("Mango",   50.0, 20, "Food", "Fruits & Vegetables"), "2026-05-10", true, 3, 6));
            // Food - Dairy
            addItem(new Food(new Product("Milk",   55.0, 30, "Food", "Dairy"), "2026-03-15"));
            addItem(new Food(new Product("Butter", 90.0, 20, "Food", "Dairy"), "2026-05-01"));
            addItem(new Food(new Product("Curd",   40.0, 25, "Food", "Dairy"), "2026-03-12"));
            // Food - Grains & Flour (Rava is expired to demo)
            addItem(new Food(new Product("Basmati Rice", 60.0, 40, "Food", "Grains & Flour"), "2026-12-01"));
            addItem(new Food(new Product("Wheat Flour",  45.0, 30, "Food", "Grains & Flour"), "2026-11-01"));
            addItem(new Food(new Product("Rava",         35.0, 25, "Food", "Grains & Flour"), "2024-01-01")); // EXPIRED
            // Electronics - Mobile Accessories
            addItem(new Electronics(new Product("Mobile Charger", 499.0,  15, "Electronics", "Mobile Accessories"), 12));
            addItem(new Electronics(new Product("Earphones",      299.0,  20, "Electronics", "Mobile Accessories"),  6));
            addItem(new Electronics(new Product("Phone Case",     149.0,  30, "Electronics", "Mobile Accessories"),  6));
            // Electronics - Appliances
            addItem(new Electronics(new Product("Fan",             1200.0, 4, "Electronics", "Appliances"), 12));
            addItem(new Electronics(new Product("Washing Machine", 8999.0, 3, "Electronics", "Appliances"), 24));
            // Electronics - Lighting
            addItem(new Electronics(new Product("LED Bulb",   180.0, 2,  "Electronics", "Lighting"), 6));
            addItem(new Electronics(new Product("Tube Light", 350.0, 10, "Electronics", "Lighting"), 12));
            // Clothing - T-Shirts
            addItem(new Clothing(new Product("White T-Shirt", 350.0, 20, "Clothing", "T-Shirts"), "M"));
            addItem(new Clothing(new Product("Black T-Shirt", 400.0, 15, "Clothing", "T-Shirts"), "L"));
            // Clothing - Shirts
            addItem(new Clothing(new Product("Formal Shirt", 799.0, 10, "Clothing", "Shirts"), "M"));
            addItem(new Clothing(new Product("Casual Shirt", 599.0, 12, "Clothing", "Shirts"), "L"));
            // Clothing - Jeans
            addItem(new Clothing(new Product("Blue Jeans",  899.0, 10, "Clothing", "Jeans"), "M"));
            addItem(new Clothing(new Product("Black Jeans", 999.0,  8, "Clothing", "Jeans"), "L"));
            // Clothing - Traditional
            addItem(new Clothing(new Product("Saree", 1200.0, 5, "Clothing", "Traditional"), "Free Size"));
            addItem(new Clothing(new Product("Kurta",  699.0, 8, "Clothing", "Traditional"), "M"));
            // Clothing - Seasonal (Woollen Jacket: November-February)
            addItem(new Clothing(new Product("Woollen Jacket", 1499.0, 10, "Clothing", "Winter Wear"), "XL", true, 11, 2));
        }
    }

    // ============================================================
    // THEME COLORS & LOOKS (LIGHT MODERN MODE)
    // ============================================================
    static final Color BG_LIGHT = new Color(245, 246, 250);
    static final Color BG_PANEL = new Color(255, 255, 255);
    static final Color ACCENT = new Color(9, 132, 227);             // Clean Modern Blue
    static final Color ACCENT_HOVER = new Color(30, 144, 255);
    static final Color ACCENT_RED = new Color(225, 112, 85);          // Soft Coral Red
    static final Color ACCENT_RED_HOVER = new Color(250, 130, 110);
    static final Color ACCENT_GREEN = new Color(46, 204, 113);        // Emerald Green
    static final Color ACCENT_GREEN_HOVER = new Color(82, 222, 151);
    static final Color TEXT_DARK = new Color(45, 52, 54);             // Charcoal Gray
    static final Color TEXT_MUTED = new Color(99, 110, 114);          // Muted Slate
    static final Color INPUT_BG = new Color(240, 242, 245);
    static final Color BORDER_COLOR = new Color(220, 224, 230);

    static void styleButton(JButton btn, Color bg, Color hover) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(bg.darker(), 1, true),
            BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
    }

    static void styleTextField(JTextField field) {
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_DARK);
        field.setCaretColor(TEXT_DARK);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    static void styleTextArea(JTextArea area) {
        area.setBackground(new Color(245, 247, 250));
        area.setForeground(TEXT_DARK);
        area.setCaretColor(TEXT_DARK);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
    }

    static void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(INPUT_BG);
        combo.setForeground(TEXT_DARK);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    static String getMonthName(int month) {
        String[] months = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                               "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        if (month >= 1 && month <= 12) {
            return months[month];
        }
        return "";
    }

    // ============================================================
    // DYNAMIC TABLE MODELS
    // ============================================================
    static class CatalogTableModel extends AbstractTableModel {
        private final String[] columnNames = {"Category", "Sub-Category", "Product Name", "Price (Rs.)", "Stock", "Additional Details"};
        private final ArrayList<Item> items;

        public CatalogTableModel(ArrayList<Item> items) {
            this.items = items;
        }

        @Override public int getRowCount() { return items.size(); }
        @Override public int getColumnCount() { return columnNames.length; }
        @Override public String getColumnName(int col) { return columnNames[col]; }
        
        @Override
        public Object getValueAt(int row, int col) {
            if (row < 0 || row >= items.size()) return null;
            Item item = items.get(row);
            switch (col) {
                case 0: return item.product.getCategory();
                case 1: return item.product.getSubCategory();
                case 2: return item.product.getName();
                case 3: return item.product.getPrice();
                case 4: return item.product.getQuantity();
                case 5: return item.getDetails();
                default: return null;
            }
        }
        
        @Override
        public Class<?> getColumnClass(int col) {
            if (col == 3) return Double.class;
            if (col == 4) return Integer.class;
            return String.class;
        }
        
        public Item getItemAt(int row) {
            if (row < 0 || row >= items.size()) return null;
            return items.get(row);
        }
    }

    static class CartTableModel extends AbstractTableModel {
        private final String[] columnNames = {"Product", "Qty", "Price (each)", "GST", "Discount", "Total"};
        private final ArrayList<StoreManager.CartItem> cartItems;

        public CartTableModel(ArrayList<StoreManager.CartItem> cartItems) {
            this.cartItems = cartItems;
        }

        @Override public int getRowCount() { return cartItems.size(); }
        @Override public int getColumnCount() { return columnNames.length; }
        @Override public String getColumnName(int col) { return columnNames[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            if (row < 0 || row >= cartItems.size()) return null;
            StoreManager.CartItem ci = cartItems.get(row);
            switch (col) {
                case 0: return ci.item.product.getName();
                case 1: return ci.qty;
                case 2: return String.format("Rs.%.2f", ci.item.product.getPrice());
                case 3: return String.format("%.0f%%", ci.item.getBillDetail(ci.qty).gstRate * 100);
                case 4: 
                    BillDetail bd = ci.item.getBillDetail(ci.qty);
                    if (bd.discount > 0) {
                        return String.format("-Rs.%.2f (%s)", bd.discount, bd.discountNote);
                    } else {
                        return "Rs.0.00";
                    }
                case 5: return String.format("Rs.%.2f", ci.item.getBillDetail(ci.qty).total);
                default: return null;
            }
        }

        public StoreManager.CartItem getCartItemAt(int row) {
            if (row < 0 || row >= cartItems.size()) return null;
            return cartItems.get(row);
        }
    }

    // Custom renderer to color background, highlight rows, and draw grids
    static class CustomTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            c.setForeground(TEXT_DARK);
            
            int modelRow = table.convertRowIndexToModel(row);
            int stockColumnIndex = -1;
            for (int i = 0; i < table.getColumnCount(); i++) {
                if (table.getColumnName(i).equalsIgnoreCase("Stock")) {
                    stockColumnIndex = i;
                    break;
                }
            }
            
            boolean isLowStock = false;
            if (stockColumnIndex != -1) {
                Object stockVal = table.getModel().getValueAt(modelRow, stockColumnIndex);
                if (stockVal instanceof Integer) {
                    int stock = (Integer) stockVal;
                    if (stock <= 5) {
                        isLowStock = true;
                        if (column == stockColumnIndex) {
                            c.setForeground(new Color(214, 48, 49)); // Distinct Red for low stock
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                        }
                    }
                }
            }
            
            if (isSelected) {
                c.setBackground(ACCENT);
                c.setForeground(Color.WHITE);
                if (isLowStock && column == stockColumnIndex) {
                    c.setForeground(new Color(255, 180, 180)); // Clearly visible red on select
                }
            } else {
                c.setBackground(row % 2 == 0 ? BG_PANEL : new Color(245, 247, 250));
            }
            
            return c;
        }
    }

    // ============================================================
    // MAIN GUI FRAME
    // ============================================================
    static class StoreGUI extends JFrame {
        private final StoreManager sm = new StoreManager();
        private CatalogTableModel catalogModel;
        private CartTableModel cartModel;
        private JTable invTable;
        private JTable cartTable;
        private JTable managerTable;
        private JTextArea billArea;
        private JLabel lblSubtotal;
        
        // Filters
        private JTextField tSearch;
        private JComboBox<String> comboCategoryFilter;
        private JComboBox<String> comboSubcategoryFilter;
        private TableRowSorter<CatalogTableModel> catalogSorter;

        // Easy Select Dropdown
        private JComboBox<ItemWrapper> comboQuickProduct;

        // Admin filters
        private JCheckBox chkLowStockFilter;
        private TableRowSorter<CatalogTableModel> managerSorter;

        // Add form controls
        private JComboBox<String> comboAddCat;
        private JTextField tAddSub;
        private JTextField tAddName;
        private JTextField tAddPrice;
        private JTextField tAddQty;
        
        // Expiry & Seasonal
        private JTextField tAddExpiry;
        private JCheckBox chkAddSeasonal;
        private JComboBox<String> comboSeasonStart;
        private JComboBox<String> comboSeasonEnd;
        
        // Warranty & Size
        private JSpinner spinnerAddWarranty;
        private JTextField tAddSize;

        // Custom Category
        private static final String CUSTOM_CATEGORY_OPTION = "Other (Add Custom Category)...";
        private JTextField tAddCustomCat;
        private JSpinner spinnerAddCustomGst;
        private JTextField tAddCustomDetails;
        
        private JPanel pnlAddExpiry;
        private JPanel pnlAddSeasonal;
        private JPanel pnlAddWarranty;
        private JPanel pnlAddSize;

        public StoreGUI() {
            sm.loadAllProducts();
            
            // Frame Setup
            setTitle("Departmental Store Tracking & Billing GUI System");
            setSize(1250, 820);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            
            // Global Frame Background
            getContentPane().setBackground(BG_LIGHT);
            setLayout(new BorderLayout(10, 10));

            // 1. HEADER PANEL
            JPanel pnlHeader = new JPanel(new BorderLayout(5, 5));
            pnlHeader.setBackground(BG_LIGHT);
            pnlHeader.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
            
            JLabel lblTitle = new JLabel("🛒 DEPARTMENTAL STORE TRACKING SYSTEM");
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblTitle.setForeground(ACCENT);
            
            JLabel lblSubtitle = new JLabel("Enterprise Edition — Java OOPS Swing GUI");
            lblSubtitle.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lblSubtitle.setForeground(TEXT_MUTED);
            
            pnlHeader.add(lblTitle, BorderLayout.NORTH);
            pnlHeader.add(lblSubtitle, BorderLayout.SOUTH);
            add(pnlHeader, BorderLayout.NORTH);

            // 2. TABS PANEL
            JTabbedPane tabPane = new JTabbedPane();
            
            // Setup Tabs
            tabPane.addTab("🛍️ Catalog & Shopping", createShopTab());
            tabPane.addTab("⚙️ Store Management", createAdminTab());
            
            add(tabPane, BorderLayout.CENTER);
            
            // Initial dynamic filters loading
            updateSubcategoryFilterDropdown("All");
            
            // Load items into easy selector dropdown
            populateQuickSelect();

            // Display initial cart total
            updateCartSummary();
        }

        // ============================================================
        // CREATE TAB 1: SHOP & CART
        // ============================================================
        private JPanel createShopTab() {
            JPanel pnlShop = new JPanel(new BorderLayout(10, 10));
            pnlShop.setBackground(BG_LIGHT);
            pnlShop.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // --- Left Panel: Catalog View & Search ---
            JPanel pnlCatalog = new JPanel(new BorderLayout(8, 8));
            pnlCatalog.setBackground(BG_PANEL);
            pnlCatalog.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            // Catalog Header with Search & Filter
            JPanel pnlCatalogHeader = new JPanel(new GridBagLayout());
            pnlCatalogHeader.setBackground(BG_PANEL);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(4, 4, 4, 4);

            JLabel lblSearch = new JLabel("Search Name:");
            lblSearch.setForeground(TEXT_DARK);
            tSearch = new JTextField(12);
            styleTextField(tSearch);
            tSearch.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    applyCatalogFilters();
                }
            });

            JLabel lblCat = new JLabel("Category:");
            lblCat.setForeground(TEXT_DARK);
            comboCategoryFilter = new JComboBox<>(new String[]{"All", "Food", "Electronics", "Clothing"});
            styleComboBox(comboCategoryFilter);
            comboCategoryFilter.addActionListener(e -> {
                String selected = (String) comboCategoryFilter.getSelectedItem();
                updateSubcategoryFilterDropdown(selected);
                applyCatalogFilters();
            });

            JLabel lblSub = new JLabel("Subcategory:");
            lblSub.setForeground(TEXT_DARK);
            comboSubcategoryFilter = new JComboBox<>(new String[]{"All"});
            styleComboBox(comboSubcategoryFilter);
            comboSubcategoryFilter.addActionListener(e -> applyCatalogFilters());

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; pnlCatalogHeader.add(lblSearch, gbc);
            gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0; pnlCatalogHeader.add(tSearch, gbc);
            gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.0; pnlCatalogHeader.add(lblCat, gbc);
            gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.5; pnlCatalogHeader.add(comboCategoryFilter, gbc);
            gbc.gridx = 4; gbc.gridy = 0; gbc.weightx = 0.0; pnlCatalogHeader.add(lblSub, gbc);
            gbc.gridx = 5; gbc.gridy = 0; gbc.weightx = 0.5; pnlCatalogHeader.add(comboSubcategoryFilter, gbc);

            pnlCatalog.add(pnlCatalogHeader, BorderLayout.NORTH);

            // Catalog Table
            catalogModel = new CatalogTableModel(sm.getInventoryList());
            invTable = new JTable(catalogModel);
            styleTable(invTable);
            catalogSorter = new TableRowSorter<>(catalogModel);
            invTable.setRowSorter(catalogSorter);

            JScrollPane scrollCatalog = new JScrollPane(invTable);
            scrollCatalog.getViewport().setBackground(BG_LIGHT);
            scrollCatalog.setBorder(new LineBorder(BORDER_COLOR, 1));
            pnlCatalog.add(scrollCatalog, BorderLayout.CENTER);

            // QUICK SELECT & BUY CONTROL BAR (Bottom of Catalog)
            JPanel pnlQuickPanel = new JPanel(new GridLayout(2, 1, 4, 4));
            pnlQuickPanel.setBackground(BG_PANEL);
            pnlQuickPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(6, 0, 0, 0),
                BorderFactory.createTitledBorder(new LineBorder(BORDER_COLOR, 1), "⚡ Purchase Selector (No table-click required)", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), ACCENT)
            ));

            JPanel pnlDropdownRow = new JPanel(new BorderLayout(8, 0));
            pnlDropdownRow.setBackground(BG_PANEL);
            pnlDropdownRow.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            JLabel lblDropdown = new JLabel("Choose Product: ");
            lblDropdown.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblDropdown.setForeground(TEXT_DARK);
            
            comboQuickProduct = new JComboBox<>();
            styleComboBox(comboQuickProduct);
            pnlDropdownRow.add(lblDropdown, BorderLayout.WEST);
            pnlDropdownRow.add(comboQuickProduct, BorderLayout.CENTER);

            JPanel pnlBuyBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 4));
            pnlBuyBar.setBackground(BG_PANEL);
            
            JLabel lblQty = new JLabel("Quantity to Buy:");
            lblQty.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblQty.setForeground(TEXT_DARK);
            
            JSpinner spinQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
            JComponent editor = spinQty.getEditor();
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(INPUT_BG);
            tf.setForeground(TEXT_DARK);
            tf.setCaretColor(TEXT_DARK);
            
            JButton btnAddToCart = new JButton("➕ Add to Cart");
            styleButton(btnAddToCart, ACCENT_GREEN, ACCENT_GREEN_HOVER);

            // Sync Table clicks with Dropdown selector
            invTable.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting()) {
                    int selectedRow = invTable.getSelectedRow();
                    if (selectedRow != -1 && comboQuickProduct != null) {
                        int modelRow = invTable.convertRowIndexToModel(selectedRow);
                        Item item = catalogModel.getItemAt(modelRow);
                        for (int i = 0; i < comboQuickProduct.getItemCount(); i++) {
                            if (comboQuickProduct.getItemAt(i).item == item) {
                                comboQuickProduct.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                }
            });
            
            btnAddToCart.addActionListener(e -> {
                ItemWrapper selectedWrapper = (ItemWrapper) comboQuickProduct.getSelectedItem();
                if (selectedWrapper == null) {
                    JOptionPane.showMessageDialog(this, "Please select a product from the dropdown list first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                Item item = selectedWrapper.item;
                int qty = (Integer) spinQty.getValue();
                
                // Add to Cart validations (expiry Date, Season, stock)
                if (item instanceof Food) {
                    Food food = (Food) item;
                    if (food.isExpired()) {
                        JOptionPane.showMessageDialog(this, "[Error] '" + item.product.getName() + "' is expired! Cannot purchase.", "Purchase Blocked", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (!food.isInSeason()) {
                        JOptionPane.showMessageDialog(this, "[Error] '" + item.product.getName() + "' is out of season! Available " + getMonthName(food.getSeasonStart()) + "-" + getMonthName(food.getSeasonEnd()) + " only.", "Purchase Blocked", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else if (item instanceof Clothing) {
                    Clothing clothing = (Clothing) item;
                    if (!clothing.isInSeason()) {
                        JOptionPane.showMessageDialog(this, "[Error] '" + item.product.getName() + "' is out of season! Available " + getMonthName(clothing.getSeasonStart()) + "-" + getMonthName(clothing.getSeasonEnd()) + " only.", "Purchase Blocked", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                
                // Check if already in cart
                int inCartQty = 0;
                StoreManager.CartItem existingCI = null;
                for (StoreManager.CartItem ci : sm.getCartList()) {
                    if (ci.item == item) {
                        existingCI = ci;
                        inCartQty = ci.qty;
                        break;
                    }
                }
                
                int totalRequested = inCartQty + qty;
                if (!item.canPurchase(totalRequested)) {
                    JOptionPane.showMessageDialog(this, "[Error] Not enough stock. Available: " + item.product.getQuantity() + (inCartQty > 0 ? " (You already have " + inCartQty + " in your cart)" : ""), "Insufficient Stock", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (existingCI != null) {
                    existingCI.updateQty(totalRequested);
                } else {
                    sm.getCartList().add(new StoreManager.CartItem(item, qty));
                }
                
                cartModel.fireTableDataChanged();
                updateCartSummary();
                spinQty.setValue(1); // reset spinner
            });

            pnlBuyBar.add(lblQty);
            pnlBuyBar.add(spinQty);
            pnlBuyBar.add(btnAddToCart);
            
            pnlQuickPanel.add(pnlDropdownRow);
            pnlQuickPanel.add(pnlBuyBar);
            pnlCatalog.add(pnlQuickPanel, BorderLayout.SOUTH);

            // --- Right Panel: Cart & Checkout Receipt ---
            JPanel pnlCartCheckout = new JPanel(new GridLayout(2, 1, 0, 10));
            pnlCartCheckout.setBackground(BG_LIGHT);
            pnlCartCheckout.setPreferredSize(new Dimension(500, 0));

            // Top half: Cart Table
            JPanel pnlCart = new JPanel(new BorderLayout(8, 8));
            pnlCart.setBackground(BG_PANEL);
            pnlCart.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createTitledBorder(new LineBorder(BORDER_COLOR, 1), "🛒 Shopping Cart", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), ACCENT)
            ));

            cartModel = new CartTableModel(sm.getCartList());
            cartTable = new JTable(cartModel);
            styleTable(cartTable);
            JScrollPane scrollCart = new JScrollPane(cartTable);
            scrollCart.getViewport().setBackground(BG_LIGHT);
            scrollCart.setBorder(new LineBorder(BORDER_COLOR, 1));
            pnlCart.add(scrollCart, BorderLayout.CENTER);

            // Cart Actions (Remove / Clear)
            JPanel pnlCartActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            pnlCartActions.setBackground(BG_PANEL);
            
            JButton btnRemove = new JButton("🗑️ Remove Selected");
            styleButton(btnRemove, ACCENT_RED, ACCENT_RED_HOVER);
            btnRemove.addActionListener(e -> {
                int selectedRow = cartTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "To remove an item, click on its row in the Shopping Cart table first, then click Remove.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                sm.getCartList().remove(selectedRow);
                cartModel.fireTableDataChanged();
                updateCartSummary();
            });

            JButton btnClear = new JButton("🔄 Clear Cart");
            styleButton(btnClear, INPUT_BG, BORDER_COLOR);
            btnClear.setForeground(TEXT_DARK);
            btnClear.addActionListener(e -> {
                sm.getCartList().clear();
                cartModel.fireTableDataChanged();
                updateCartSummary();
            });

            pnlCartActions.add(btnRemove);
            pnlCartActions.add(btnClear);
            pnlCart.add(pnlCartActions, BorderLayout.SOUTH);
            pnlCartCheckout.add(pnlCart);

            // Bottom half: Checkout & Bill Receipt
            JPanel pnlCheckout = new JPanel(new BorderLayout(8, 8));
            pnlCheckout.setBackground(BG_PANEL);
            pnlCheckout.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createTitledBorder(new LineBorder(BORDER_COLOR, 1), "🧾 Receipt & Checkout", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), ACCENT)
            ));

            billArea = new JTextArea();
            billArea.setEditable(false);
            styleTextArea(billArea);
            
            JScrollPane scrollBill = new JScrollPane(billArea);
            scrollBill.setBorder(null);
            pnlCheckout.add(scrollBill, BorderLayout.CENTER);

            JPanel pnlCheckoutFooter = new JPanel(new BorderLayout(10, 5));
            pnlCheckoutFooter.setBackground(BG_PANEL);
            pnlCheckoutFooter.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            lblSubtotal = new JLabel("Grand Total: Rs.0.00");
            lblSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblSubtotal.setForeground(ACCENT);
            
            JButton btnCheckout = new JButton("💳 Complete Checkout");
            styleButton(btnCheckout, ACCENT, ACCENT_HOVER);
            btnCheckout.addActionListener(e -> executeCheckout());

            pnlCheckoutFooter.add(lblSubtotal, BorderLayout.WEST);
            pnlCheckoutFooter.add(btnCheckout, BorderLayout.EAST);
            pnlCheckout.add(pnlCheckoutFooter, BorderLayout.SOUTH);
            pnlCartCheckout.add(pnlCheckout);

            // Assemble Shop Tab
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlCatalog, pnlCartCheckout);
            splitPane.setDividerLocation(700);
            splitPane.setDividerSize(5);
            splitPane.setBorder(null);
            splitPane.setBackground(BG_LIGHT);
            
            pnlShop.add(splitPane, BorderLayout.CENTER);
            return pnlShop;
        }

        // ============================================================
        // CREATE TAB 2: STORE MANAGEMENT
        // ============================================================
        private JPanel createAdminTab() {
            JPanel pnlAdmin = new JPanel(new BorderLayout(10, 10));
            pnlAdmin.setBackground(BG_LIGHT);
            pnlAdmin.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // --- Left Panel: Add New Product Form ---
            JPanel pnlAddForm = new JPanel(new GridBagLayout());
            pnlAddForm.setBackground(BG_PANEL);
            pnlAddForm.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createTitledBorder(new LineBorder(BORDER_COLOR, 1), "➕ Add New Product", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), ACCENT)
            ));
            pnlAddForm.setPreferredSize(new Dimension(380, 0));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(6, 12, 6, 12);
            gbc.gridx = 0; gbc.weightx = 1.0;

            // Form Components
            gbc.gridy = 0;
            JLabel lblCatChoice = new JLabel("Product Category:");
            lblCatChoice.setForeground(TEXT_DARK);
            pnlAddForm.add(lblCatChoice, gbc);
            
            comboAddCat = new JComboBox<>(new String[]{"Food", "Electronics", "Clothing"});
            styleComboBox(comboAddCat);
            gbc.gridy = 1;
            pnlAddForm.add(comboAddCat, gbc);

            gbc.gridy = 2;
            JLabel lblSubName = new JLabel("Sub-Category Name:");
            lblSubName.setForeground(TEXT_DARK);
            pnlAddForm.add(lblSubName, gbc);
            tAddSub = new JTextField();
            styleTextField(tAddSub);
            gbc.gridy = 3;
            pnlAddForm.add(tAddSub, gbc);

            gbc.gridy = 4;
            JLabel lblProdName = new JLabel("Product Name:");
            lblProdName.setForeground(TEXT_DARK);
            pnlAddForm.add(lblProdName, gbc);
            tAddName = new JTextField();
            styleTextField(tAddName);
            gbc.gridy = 5;
            pnlAddForm.add(tAddName, gbc);

            gbc.gridy = 6;
            JLabel lblPriceVal = new JLabel("Price (Rs.):");
            lblPriceVal.setForeground(TEXT_DARK);
            pnlAddForm.add(lblPriceVal, gbc);
            tAddPrice = new JTextField();
            styleTextField(tAddPrice);
            gbc.gridy = 7;
            pnlAddForm.add(tAddPrice, gbc);

            gbc.gridy = 8;
            JLabel lblQtyVal = new JLabel("Stock Quantity:");
            lblQtyVal.setForeground(TEXT_DARK);
            pnlAddForm.add(lblQtyVal, gbc);
            tAddQty = new JTextField();
            styleTextField(tAddQty);
            gbc.gridy = 9;
            pnlAddForm.add(tAddQty, gbc);

            // Dynamic Subclass Form Containers
            JPanel pnlCards = new JPanel(new CardLayout());
            pnlCards.setBackground(BG_PANEL);

            // 1. Food Form Panel
            JPanel cardFood = new JPanel(new GridBagLayout());
            cardFood.setBackground(BG_PANEL);
            GridBagConstraints gcFood = new GridBagConstraints();
            gcFood.fill = GridBagConstraints.HORIZONTAL;
            gcFood.insets = new Insets(4, 0, 4, 0);
            gcFood.gridx = 0; gcFood.weightx = 1.0;

            gcFood.gridy = 0;
            JLabel lblExpVal = new JLabel("Expiry Date (YYYY-MM-DD):");
            lblExpVal.setForeground(TEXT_DARK);
            cardFood.add(lblExpVal, gcFood);
            tAddExpiry = new JTextField("2026-12-01");
            styleTextField(tAddExpiry);
            gcFood.gridy = 1;
            cardFood.add(tAddExpiry, gcFood);

            chkAddSeasonal = new JCheckBox("Is Seasonal Product?");
            chkAddSeasonal.setFont(new Font("Segoe UI", Font.BOLD, 12));
            chkAddSeasonal.setBackground(BG_PANEL);
            chkAddSeasonal.setForeground(TEXT_DARK);
            gcFood.gridy = 2;
            cardFood.add(chkAddSeasonal, gcFood);

            String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            comboSeasonStart = new JComboBox<>(monthNames);
            comboSeasonEnd = new JComboBox<>(monthNames);
            styleComboBox(comboSeasonStart);
            styleComboBox(comboSeasonEnd);
            
            comboSeasonStart.setEnabled(false);
            comboSeasonEnd.setEnabled(false);

            chkAddSeasonal.addActionListener(e -> {
                boolean active = chkAddSeasonal.isSelected();
                comboSeasonStart.setEnabled(active);
                comboSeasonEnd.setEnabled(active);
            });

            JPanel pnlSeasonFood = new JPanel(new GridLayout(2, 2, 8, 4));
            pnlSeasonFood.setBackground(BG_PANEL);
            JLabel lblSt = new JLabel("Season Start:"); lblSt.setForeground(TEXT_DARK);
            JLabel lblEn = new JLabel("Season End:"); lblEn.setForeground(TEXT_DARK);
            pnlSeasonFood.add(lblSt);
            pnlSeasonFood.add(lblEn);
            pnlSeasonFood.add(comboSeasonStart);
            pnlSeasonFood.add(comboSeasonEnd);
            gcFood.gridy = 3;
            cardFood.add(pnlSeasonFood, gcFood);

            // 2. Electronics Form Panel
            JPanel cardElec = new JPanel(new GridBagLayout());
            cardElec.setBackground(BG_PANEL);
            GridBagConstraints gcElec = new GridBagConstraints();
            gcElec.fill = GridBagConstraints.HORIZONTAL;
            gcElec.insets = new Insets(4, 0, 4, 0);
            gcElec.gridx = 0; gcElec.weightx = 1.0;

            gcElec.gridy = 0;
            JLabel lblWarrantyVal = new JLabel("Warranty Period (Months):");
            lblWarrantyVal.setForeground(TEXT_DARK);
            cardElec.add(lblWarrantyVal, gcElec);
            
            spinnerAddWarranty = new JSpinner(new SpinnerNumberModel(12, 1, 120, 1));
            JComponent warrantyEditor = spinnerAddWarranty.getEditor();
            JFormattedTextField tfWarranty = ((JSpinner.DefaultEditor) warrantyEditor).getTextField();
            tfWarranty.setBackground(INPUT_BG);
            tfWarranty.setForeground(TEXT_DARK);
            tfWarranty.setCaretColor(TEXT_DARK);
            gcElec.gridy = 1;
            cardElec.add(spinnerAddWarranty, gcElec);

            // 3. Clothing Form Panel
            JPanel cardCloth = new JPanel(new GridBagLayout());
            cardCloth.setBackground(BG_PANEL);
            GridBagConstraints gcCloth = new GridBagConstraints();
            gcCloth.fill = GridBagConstraints.HORIZONTAL;
            gcCloth.insets = new Insets(4, 0, 4, 0);
            gcCloth.gridx = 0; gcCloth.weightx = 1.0;

            gcCloth.gridy = 0;
            JLabel lblSizeVal = new JLabel("Size (e.g. M, L, XL, Free Size):");
            lblSizeVal.setForeground(TEXT_DARK);
            cardCloth.add(lblSizeVal, gcCloth);
            tAddSize = new JTextField("M");
            styleTextField(tAddSize);
            gcCloth.gridy = 1;
            cardCloth.add(tAddSize, gcCloth);

            JCheckBox chkAddSeasonalCloth = new JCheckBox("Is Seasonal Product?");
            chkAddSeasonalCloth.setFont(new Font("Segoe UI", Font.BOLD, 12));
            chkAddSeasonalCloth.setBackground(BG_PANEL);
            chkAddSeasonalCloth.setForeground(TEXT_DARK);
            gcCloth.gridy = 2;
            cardCloth.add(chkAddSeasonalCloth, gcCloth);

            JComboBox<String> comboSeasonStartCloth = new JComboBox<>(monthNames);
            JComboBox<String> comboSeasonEndCloth = new JComboBox<>(monthNames);
            styleComboBox(comboSeasonStartCloth);
            styleComboBox(comboSeasonEndCloth);
            comboSeasonStartCloth.setEnabled(false);
            comboSeasonEndCloth.setEnabled(false);

            chkAddSeasonalCloth.addActionListener(e -> {
                boolean active = chkAddSeasonalCloth.isSelected();
                comboSeasonStartCloth.setEnabled(active);
                comboSeasonEndCloth.setEnabled(active);
            });

            JPanel pnlSeasonCloth = new JPanel(new GridLayout(2, 2, 8, 4));
            pnlSeasonCloth.setBackground(BG_PANEL);
            JLabel lblStC = new JLabel("Season Start:"); lblStC.setForeground(TEXT_DARK);
            JLabel lblEnC = new JLabel("Season End:"); lblEnC.setForeground(TEXT_DARK);
            pnlSeasonCloth.add(lblStC);
            pnlSeasonCloth.add(lblEnC);
            pnlSeasonCloth.add(comboSeasonStartCloth);
            pnlSeasonCloth.add(comboSeasonEndCloth);
            gcCloth.gridy = 3;
            cardCloth.add(pnlSeasonCloth, gcCloth);

            // 4. Other / Custom Category Form Panel
            JPanel cardOther = new JPanel(new GridBagLayout());
            cardOther.setBackground(BG_PANEL);
            GridBagConstraints gcOther = new GridBagConstraints();
            gcOther.fill = GridBagConstraints.HORIZONTAL;
            gcOther.insets = new Insets(4, 0, 4, 0);
            gcOther.gridx = 0; gcOther.weightx = 1.0;

            gcOther.gridy = 0;
            JLabel lblCustomCat = new JLabel("New Category Name (e.g. Medicine, Sports):");
            lblCustomCat.setForeground(TEXT_DARK);
            cardOther.add(lblCustomCat, gcOther);
            tAddCustomCat = new JTextField();
            styleTextField(tAddCustomCat);
            gcOther.gridy = 1;
            cardOther.add(tAddCustomCat, gcOther);

            gcOther.gridy = 2;
            JLabel lblCustomGst = new JLabel("GST Rate (%):");
            lblCustomGst.setForeground(TEXT_DARK);
            cardOther.add(lblCustomGst, gcOther);
            spinnerAddCustomGst = new JSpinner(new SpinnerNumberModel(12, 0, 28, 1));
            JComponent gstEditor = spinnerAddCustomGst.getEditor();
            JFormattedTextField tfGst = ((JSpinner.DefaultEditor) gstEditor).getTextField();
            tfGst.setBackground(INPUT_BG);
            tfGst.setForeground(TEXT_DARK);
            tfGst.setCaretColor(TEXT_DARK);
            gcOther.gridy = 3;
            cardOther.add(spinnerAddCustomGst, gcOther);

            gcOther.gridy = 4;
            JLabel lblCustomDetails = new JLabel("Extra Details / Note (Optional):");
            lblCustomDetails.setForeground(TEXT_DARK);
            cardOther.add(lblCustomDetails, gcOther);
            tAddCustomDetails = new JTextField();
            styleTextField(tAddCustomDetails);
            gcOther.gridy = 5;
            cardOther.add(tAddCustomDetails, gcOther);

            pnlCards.add(cardFood, "Food");
            pnlCards.add(cardElec, "Electronics");
            pnlCards.add(cardCloth, "Clothing");
            pnlCards.add(cardOther, "Other");

            comboAddCat.addItem(CUSTOM_CATEGORY_OPTION);
            comboAddCat.addActionListener(e -> {
                String selectedCat = (String) comboAddCat.getSelectedItem();
                CardLayout cl = (CardLayout) pnlCards.getLayout();
                if (selectedCat == null) return;
                if (selectedCat.equals("Food") || selectedCat.equals("Electronics") || selectedCat.equals("Clothing")) {
                    cl.show(pnlCards, selectedCat);
                } else if (selectedCat.equals(CUSTOM_CATEGORY_OPTION)) {
                    tAddCustomCat.setText("");
                    tAddCustomCat.setEditable(true);
                    cl.show(pnlCards, "Other");
                } else {
                    tAddCustomCat.setText(selectedCat);
                    tAddCustomCat.setEditable(false);
                    cl.show(pnlCards, "Other");
                }
            });

            gbc.gridy = 10;
            gbc.weighty = 0.5;
            pnlAddForm.add(pnlCards, gbc);

            // Submit Button
            JButton btnAddProduct = new JButton("📥 Register Product");
            styleButton(btnAddProduct, ACCENT, ACCENT_HOVER);
            gbc.gridy = 11;
            gbc.weighty = 0.0;
            pnlAddForm.add(btnAddProduct, gbc);

            btnAddProduct.addActionListener(e -> {
                String selectedCat = (String) comboAddCat.getSelectedItem();
                boolean isCustomSelection = selectedCat != null
                        && !selectedCat.equalsIgnoreCase("Food")
                        && !selectedCat.equalsIgnoreCase("Electronics")
                        && !selectedCat.equalsIgnoreCase("Clothing");
                String cat = isCustomSelection ? tAddCustomCat.getText().trim() : selectedCat;
                String sub = tAddSub.getText().trim();
                String name = tAddName.getText().trim();
                String priceStr = tAddPrice.getText().trim();
                String qtyStr = tAddQty.getText().trim();

                if (cat == null || cat.isEmpty() || sub.isEmpty() || name.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All standard product fields (including category) must be filled out.", "Input Validation", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (CUSTOM_CATEGORY_OPTION.equals(selectedCat)
                        && (cat.equalsIgnoreCase("Food") || cat.equalsIgnoreCase("Electronics") || cat.equalsIgnoreCase("Clothing"))) {
                    JOptionPane.showMessageDialog(this, "'" + cat + "' is already a built-in category. Please select it from the Product Category dropdown.", "Category Exists", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double price;
                int qty;
                try {
                    price = Double.parseDouble(priceStr);
                    if (price < 0) {
                        JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Input Validation", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Price must be a valid decimal number.", "Input Validation", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    qty = Integer.parseInt(qtyStr);
                    if (qty < 0) {
                        JOptionPane.showMessageDialog(this, "Quantity cannot be negative.", "Input Validation", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Quantity must be a valid integer.", "Input Validation", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Product newProd = new Product(name, price, qty, cat, sub);
                Item newItem = null;

                if (cat.equalsIgnoreCase("Food")) {
                    String exp = tAddExpiry.getText().trim();
                    try {
                        LocalDate.parse(exp);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Expiry date must be in YYYY-MM-DD format.", "Input Validation", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (chkAddSeasonal.isSelected()) {
                        int start = comboSeasonStart.getSelectedIndex() + 1;
                        int end = comboSeasonEnd.getSelectedIndex() + 1;
                        newItem = new Food(newProd, exp, true, start, end);
                    } else {
                        newItem = new Food(newProd, exp);
                    }
                } else if (cat.equalsIgnoreCase("Electronics")) {
                    int warranty = (Integer) spinnerAddWarranty.getValue();
                    newItem = new Electronics(newProd, warranty);
                } else if (cat.equalsIgnoreCase("Clothing")) {
                    String size = tAddSize.getText().trim();
                    if (size.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Clothing size must be specified.", "Input Validation", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (chkAddSeasonalCloth.isSelected()) {
                        int start = comboSeasonStartCloth.getSelectedIndex() + 1;
                        int end = comboSeasonEndCloth.getSelectedIndex() + 1;
                        newItem = new Clothing(newProd, size, true, start, end);
                    } else {
                        newItem = new Clothing(newProd, size);
                    }
                } else {
                    int gstPercent = (Integer) spinnerAddCustomGst.getValue();
                    String details = tAddCustomDetails.getText().trim();
                    newItem = new CustomItem(newProd, gstPercent / 100.0, details);
                }

                if (newItem != null) {
                    sm.addItem(newItem);
                    catalogModel.fireTableDataChanged();
                    
                    // Refresh category/subcategory lists & quick select combo
                    ensureCategoryInDropdowns(cat);
                    updateSubcategoryFilterDropdown((String) comboCategoryFilter.getSelectedItem());
                    populateQuickSelect();
                    
                    // Clear inputs
                    tAddSub.setText("");
                    tAddName.setText("");
                    tAddPrice.setText("");
                    tAddQty.setText("");
                    if (selectedCat != null && selectedCat.equals(CUSTOM_CATEGORY_OPTION)) {
                        tAddCustomCat.setText("");
                    }
                    tAddCustomDetails.setText("");
                    chkAddSeasonal.setSelected(false);
                    chkAddSeasonalCloth.setSelected(false);
                    comboSeasonStart.setEnabled(false);
                    comboSeasonEnd.setEnabled(false);
                    comboSeasonStartCloth.setEnabled(false);
                    comboSeasonEndCloth.setEnabled(false);
                    
                    JOptionPane.showMessageDialog(this, "[Success] '" + name + "' added to store inventory!", "Product Added", JOptionPane.INFORMATION_MESSAGE);
                }
            });

            // --- Right Panel: Store Stock Control & Admin Operations ---
            JPanel pnlStockControl = new JPanel(new BorderLayout(8, 8));
            pnlStockControl.setBackground(BG_PANEL);
            pnlStockControl.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createTitledBorder(new LineBorder(BORDER_COLOR, 1), "📋 Store Inventory & Controls", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), ACCENT)
            ));

            // Search / Filter Header for Manager
            JPanel pnlAdminHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
            pnlAdminHeader.setBackground(BG_PANEL);

            chkLowStockFilter = new JCheckBox("🚨 Show Low Stock Items Only (Stock <= 5)");
            chkLowStockFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
            chkLowStockFilter.setForeground(new Color(214, 48, 49)); // High contrast dark red
            chkLowStockFilter.setBackground(BG_PANEL);
            chkLowStockFilter.addActionListener(e -> applyManagerFilters());
            pnlAdminHeader.add(chkLowStockFilter);

            pnlStockControl.add(pnlAdminHeader, BorderLayout.NORTH);

            // Table of items
            managerTable = new JTable(catalogModel); // Shares the same table model!
            styleTable(managerTable);
            managerSorter = new TableRowSorter<>(catalogModel);
            managerTable.setRowSorter(managerSorter);

            JScrollPane scrollManagerTable = new JScrollPane(managerTable);
            scrollManagerTable.getViewport().setBackground(BG_LIGHT);
            scrollManagerTable.setBorder(new LineBorder(BORDER_COLOR, 1));
            pnlStockControl.add(scrollManagerTable, BorderLayout.CENTER);

            // Actions panel below table
            JPanel pnlAdminActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 8));
            pnlAdminActions.setBackground(BG_PANEL);

            JButton btnUpdateStock = new JButton("🔧 Update Stock");
            styleButton(btnUpdateStock, ACCENT, ACCENT_HOVER);
            btnUpdateStock.addActionListener(e -> {
                int selectedRow = managerTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Select a product from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int modelRow = managerTable.convertRowIndexToModel(selectedRow);
                Item item = catalogModel.getItemAt(modelRow);
                
                String input = JOptionPane.showInputDialog(this, "Enter New Stock Quantity for '" + item.product.getName() + "':", item.product.getQuantity());
                if (input == null) return;
                
                try {
                    int newQty = Integer.parseInt(input.trim());
                    if (newQty < 0) {
                        JOptionPane.showMessageDialog(this, "Stock quantity cannot be negative.", "Update Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    sm.updateStock(item, newQty);
                    catalogModel.fireTableDataChanged();
                    populateQuickSelect();
                    JOptionPane.showMessageDialog(this, "Stock updated successfully!", "Update Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Quantity must be a valid integer.", "Update Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton btnUpdatePrice = new JButton("🏷️ Update Price");
            styleButton(btnUpdatePrice, ACCENT_GREEN, ACCENT_GREEN_HOVER);
            btnUpdatePrice.addActionListener(e -> {
                int selectedRow = managerTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Select a product from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int modelRow = managerTable.convertRowIndexToModel(selectedRow);
                Item item = catalogModel.getItemAt(modelRow);
                
                String input = JOptionPane.showInputDialog(this, "Enter New Price for '" + item.product.getName() + "':", item.product.getPrice());
                if (input == null) return;
                
                try {
                    double newPrice = Double.parseDouble(input.trim());
                    if (newPrice < 0) {
                        JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Update Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    sm.updatePrice(item, newPrice);
                    catalogModel.fireTableDataChanged();
                    populateQuickSelect();
                    JOptionPane.showMessageDialog(this, "Price updated successfully!", "Update Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Price must be a valid decimal number.", "Update Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            pnlAdminActions.add(btnUpdateStock);
            pnlAdminActions.add(btnUpdatePrice);
            pnlStockControl.add(pnlAdminActions, BorderLayout.SOUTH);

            // Assemble Admin Tab
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlAddForm, pnlStockControl);
            splitPane.setDividerLocation(380);
            splitPane.setDividerSize(5);
            splitPane.setBorder(null);
            splitPane.setBackground(BG_LIGHT);

            pnlAdmin.add(splitPane, BorderLayout.CENTER);
            return pnlAdmin;
        }

        // ============================================================
        // DYNAMIC FILTER & DROPDOWN UTILITIES
        // ============================================================
        private void ensureCategoryInDropdowns(String category) {
            boolean inFilter = false;
            for (int i = 0; i < comboCategoryFilter.getItemCount(); i++) {
                if (comboCategoryFilter.getItemAt(i).equalsIgnoreCase(category)) {
                    inFilter = true;
                    break;
                }
            }
            if (!inFilter) {
                comboCategoryFilter.addItem(category);
            }

            boolean inAddCombo = false;
            int customOptionIdx = comboAddCat.getItemCount() - 1;
            for (int i = 0; i < comboAddCat.getItemCount(); i++) {
                String existing = comboAddCat.getItemAt(i);
                if (existing.equalsIgnoreCase(category)) {
                    inAddCombo = true;
                    break;
                }
                if (existing.equals(CUSTOM_CATEGORY_OPTION)) {
                    customOptionIdx = i;
                }
            }
            if (!inAddCombo) {
                comboAddCat.insertItemAt(category, customOptionIdx);
            }
        }

        private void updateSubcategoryFilterDropdown(String category) {
            comboSubcategoryFilter.removeAllItems();
            comboSubcategoryFilter.addItem("All");
            
            TreeSet<String> subcats = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (Item item : sm.getInventoryList()) {
                if (category.equals("All") || item.product.getCategory().equalsIgnoreCase(category)) {
                    subcats.add(item.product.getSubCategory());
                }
            }
            
            for (String sub : subcats) {
                comboSubcategoryFilter.addItem(sub);
            }
        }

        private void populateQuickSelect() {
            if (comboQuickProduct == null) return;
            comboQuickProduct.removeAllItems();
            for (int i = 0; i < invTable.getRowCount(); i++) {
                int modelRow = invTable.convertRowIndexToModel(i);
                Item item = catalogModel.getItemAt(modelRow);
                comboQuickProduct.addItem(new ItemWrapper(item));
            }
        }

        private void applyCatalogFilters() {
            String text = tSearch.getText().trim();
            String category = (String) comboCategoryFilter.getSelectedItem();
            String subcategory = (String) comboSubcategoryFilter.getSelectedItem();
            
            ArrayList<RowFilter<Object, Object>> filters = new ArrayList<>();
            
            // Name filter (column 2, case-insensitive)
            if (!text.isEmpty()) {
                filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(text), 2));
            }
            
            // Category filter (column 0)
            if (category != null && !category.equals("All")) {
                filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(category) + "$", 0));
            }
            
            // Subcategory filter (column 1)
            if (subcategory != null && !subcategory.equals("All")) {
                filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(subcategory) + "$", 1));
            }
            
            if (filters.isEmpty()) {
                catalogSorter.setRowFilter(null);
            } else {
                catalogSorter.setRowFilter(RowFilter.andFilter(filters));
            }

            // Sync quick-select dropdown list with filters
            populateQuickSelect();
        }

        private void applyManagerFilters() {
            if (chkLowStockFilter.isSelected()) {
                managerSorter.setRowFilter(new RowFilter<CatalogTableModel, Integer>() {
                    @Override
                    public boolean include(Entry<? extends CatalogTableModel, ? extends Integer> entry) {
                        CatalogTableModel model = entry.getModel();
                        int modelRow = entry.getIdentifier();
                        Item item = model.getItemAt(modelRow);
                        return item.product.getQuantity() <= 5;
                    }
                });
            } else {
                managerSorter.setRowFilter(null);
            }
        }

        // ============================================================
        // CART SUMMARY & CHECKOUT UTILITIES
        // ============================================================
        private void updateCartSummary() {
            double grandT = 0;
            for (StoreManager.CartItem ci : sm.getCartList()) {
                grandT += ci.item.getBillDetail(ci.qty).total;
            }
            
            lblSubtotal.setText(String.format("Grand Total: Rs.%.2f", grandT));
            
            if (sm.getCartList().isEmpty()) {
                billArea.setText("\n  Shopping cart is empty.\n  Select items from the catalog on the left.");
            } else {
                // Draft receipt preview
                StringBuilder b = new StringBuilder();
                b.append("=================== RECEIPT PREVIEW ===================\n");
                b.append(String.format("Date: %s\n", LocalDate.now()));
                b.append("-------------------------------------------------------\n");
                for (StoreManager.CartItem ci : sm.getCartList()) {
                    BillDetail bd = ci.item.getBillDetail(ci.qty);
                    b.append(String.format("  %-20s x%d @ Rs.%.2f\n", bd.name, bd.qty, bd.price));
                    if (bd.gstAmount > 0) {
                        b.append(String.format("    GST (%.0f%%): +Rs.%.2f", bd.gstRate * 100, bd.gstAmount));
                    } else {
                        b.append("    GST (0%): Free");
                    }
                    if (bd.discount > 0) {
                        b.append(String.format(" | Disc (%s): -Rs.%.2f", bd.discountNote, bd.discount));
                    }
                    b.append(String.format("\n    Total: Rs.%.2f\n", bd.total));
                }
                b.append("-------------------------------------------------------\n");
                b.append(String.format("ESTIMATED GRAND TOTAL: Rs.%.2f\n", grandT));
                b.append("=======================================================");
                billArea.setText(b.toString());
            }
        }

        private void executeCheckout() {
            if (sm.getCartList().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your shopping cart is empty.", "Checkout Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Re-validate all items before completing transaction
            for (StoreManager.CartItem ci : sm.getCartList()) {
                if (ci.item instanceof Food) {
                    Food food = (Food) ci.item;
                    if (food.isExpired()) {
                        JOptionPane.showMessageDialog(this, "Checkout Failed: Item '" + ci.item.product.getName() + "' is expired. Remove it from cart.", "Checkout Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (!food.isInSeason()) {
                        JOptionPane.showMessageDialog(this, "Checkout Failed: Item '" + ci.item.product.getName() + "' is out of season. Remove it from cart.", "Checkout Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else if (ci.item instanceof Clothing) {
                    Clothing clothing = (Clothing) ci.item;
                    if (!clothing.isInSeason()) {
                        JOptionPane.showMessageDialog(this, "Checkout Failed: Item '" + ci.item.product.getName() + "' is out of season. Remove it from cart.", "Checkout Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                if (!ci.item.canPurchase(ci.qty)) {
                    JOptionPane.showMessageDialog(this, "Checkout Failed: Stock of '" + ci.item.product.getName() + "' changed! Available: " + ci.item.product.getQuantity() + ". Required: " + ci.qty, "Checkout Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Generate Final Bill
            StringBuilder b = new StringBuilder();
            b.append("\n==================== FINAL BILL ====================\n");
            b.append("  DEPARTMENTAL STORE\n");
            b.append("  Date: ").append(LocalDate.now()).append("\n");
            b.append("  ----------------------------------------------------\n");

            double grandTotal = 0;
            ArrayList<String> lowStockWarnings = new ArrayList<>();

            for (StoreManager.CartItem ci : sm.getCartList()) {
                BillDetail bd = ci.item.getBillDetail(ci.qty);
                
                // Deduct stock
                ci.item.deductStock(ci.qty);
                grandTotal += bd.total;

                // Print individual item line
                b.append(String.format("  %-16s | Qty: %-3d | Rs.%-7.2f | GST: %s", 
                    bd.name, bd.qty, bd.price, 
                    bd.gstAmount > 0 ? String.format("+Rs.%.2f (%.0f%%)", bd.gstAmount, bd.gstRate * 100) : "0%"
                ));
                
                if (bd.discount > 0) {
                    b.append(String.format(" | Disc (%s): -Rs.%.2f", bd.discountNote, bd.discount));
                }
                
                b.append(String.format(" | Total: Rs.%.2f\n", bd.total));

                // Check low stock
                if (ci.item.product.getQuantity() <= 5) {
                    lowStockWarnings.add("  [Warning] Low stock: '" + ci.item.product.getName() + "' -> Only " + ci.item.product.getQuantity() + " left.");
                }
            }

            b.append("  ----------------------------------------------------\n");
            b.append(String.format("  GRAND TOTAL  : Rs.%.2f\n", grandTotal));
            b.append("  ====================================================\n\n");
            b.append("  Thank you for shopping with us!\n");

            if (!lowStockWarnings.isEmpty()) {
                b.append("\n  ---- Stock Alerts ----\n");
                for (String alert : lowStockWarnings) {
                    b.append(alert).append("\n");
                }
            }

            // Set final receipt display
            billArea.setText(b.toString());

            // Clear Cart and update views
            sm.getCartList().clear();
            cartModel.fireTableDataChanged();
            catalogModel.fireTableDataChanged();
            
            // Refresh selector dropdown list labels (updated stock counts)
            populateQuickSelect();

            // Trigger Low stock alert popup if warning list exists
            if (!lowStockWarnings.isEmpty()) {
                StringBuilder warningMsg = new StringBuilder("Transaction complete! However, some items are running low on stock:\n\n");
                for (String warning : lowStockWarnings) {
                    warningMsg.append(warning.trim()).append("\n");
                }
                JOptionPane.showMessageDialog(this, warningMsg.toString(), "Inventory Stock Warning", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Checkout complete! Receipt generated successfully.", "Transaction Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        // ============================================================
        // TABLE STYLING UTIL
        // ============================================================
        private void styleTable(JTable table) {
            table.setBackground(BG_PANEL);
            table.setForeground(TEXT_DARK);
            table.setGridColor(BORDER_COLOR);
            table.setRowHeight(28);
            table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            table.setSelectionBackground(ACCENT);
            table.setSelectionForeground(Color.WHITE);
            
            // Apply custom cell renderer
            CustomTableCellRenderer renderer = new CustomTableCellRenderer();
            table.setDefaultRenderer(Object.class, renderer);
            table.setDefaultRenderer(Integer.class, renderer);
            table.setDefaultRenderer(Double.class, renderer);

            JTableHeader header = table.getTableHeader();
            header.setBackground(new Color(230, 235, 240));
            header.setForeground(TEXT_DARK);
            header.setFont(new Font("Segoe UI", Font.BOLD, 13));
            header.setReorderingAllowed(false);
            header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
            
            table.setShowGrid(true);
            table.setShowHorizontalLines(true);
            table.setShowVerticalLines(true);
        }
    }

    public static void main(String[] args) {
        // Set Swing appearance properties
        try {
            UIManager.put("Panel.background", BG_LIGHT);
            UIManager.put("Frame.background", BG_LIGHT);
            UIManager.put("TabbedPane.background", BG_PANEL);
            UIManager.put("TabbedPane.foreground", TEXT_DARK);
            UIManager.put("TabbedPane.selected", ACCENT);
            UIManager.put("TabbedPane.font", new Font("Segoe UI", Font.BOLD, 13));
            UIManager.put("Label.foreground", TEXT_DARK);
            UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("CheckBox.foreground", TEXT_DARK);
            UIManager.put("CheckBox.background", BG_PANEL);
            UIManager.put("Spinner.background", INPUT_BG);
            UIManager.put("Spinner.foreground", TEXT_DARK);
            
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new StoreGUI().setVisible(true));
    }
}