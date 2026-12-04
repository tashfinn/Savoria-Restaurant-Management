package restaurant;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Modern Java Swing Desktop GUI ("Project Face") for Restaurant Management
 * System.
 * Integrates directly with core domain services: OrderManager, TableManager,
 * InventoryService, DiscountService, PaymentProcessor, ReservationManager, and
 * EmployeeManager.
 */
public class RestaurantGUI extends JFrame {

    // Services
    private final InventoryService inventoryService;
    private final OrderManager orderManager;
    private final DiscountService discountService;
    private final PaymentProcessor paymentProcessor;
    private final TableManager tableManager;
    private final ReservationManager resManager;
    private final EmployeeManager empManager;

    // Menu catalog
    private final List<MenuItem> menuCatalog;
    private final Map<String, String> itemIngredientMap;

    // Active POS State
    private Order currentOrder;

    // POS Tab UI Elements
    private JComboBox<String> tableSelectCombo;
    private JComboBox<String> serverSelectCombo;
    private JLabel orderIdLabel;
    private JLabel orderStatusLabel;
    private DefaultTableModel orderItemsTableModel;
    private JTable orderItemsTable;
    private JComboBox<MenuItemWrapper> menuItemCombo;
    private JSpinner quantitySpinner;
    private JTextField couponField;
    private JTextField tipField;
    private JLabel subtotalLabel;
    private JLabel discountLabel;
    private JLabel taxLabel;
    private JLabel grandTotalLabel;

    // Table Management Tab UI Elements
    private JPanel tablesGridPanel;

    // Reservations Tab UI Elements
    private DefaultTableModel resTableModel;
    private JTable resTable;

    // Inventory Tab UI Elements
    private DefaultTableModel inventoryTableModel;
    private JTable inventoryTable;

    // Staff Tab UI Elements
    private DefaultTableModel staffTableModel;
    private JTable staffTable;
    private JComboBox<String> roleFilterCombo;

    // Colors & Fonts
    private static final Color PRIMARY_COLOR = new Color(30, 41, 59); // Slate 800
    private static final Color ACCENT_COLOR = new Color(14, 116, 144); // Cyan 700
    private static final Color SUCCESS_COLOR = new Color(22, 101, 52); // Emerald 800
    private static final Color DANGER_COLOR = new Color(153, 27, 27); // Red 800
    private static final Color CARD_BG = new Color(248, 250, 252); // Slate 50
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BADGE_FONT = new Font("Segoe UI", Font.BOLD, 12);

    public RestaurantGUI() {
        super("Savoria - Restaurant Management Desktop");

        // 1. Initialize core domain services
        this.inventoryService = new InventoryService();
        this.orderManager = new OrderManager(inventoryService);
        this.discountService = new DiscountService();
        this.paymentProcessor = new PaymentProcessor();
        this.tableManager = new TableManager();
        this.resManager = new ReservationManager();
        this.empManager = new EmployeeManager();

        // 2. Initialize Menu Catalog & Ingredient mappings
        this.menuCatalog = new ArrayList<>();
        this.itemIngredientMap = new java.util.HashMap<>();
        initMenuCatalog();

        // 3. Setup Window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);

        // 4. Build Main Layout
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.add(createHeaderPanel(), BorderLayout.NORTH);
        mainContainer.add(createTabbedPane(), BorderLayout.CENTER);
        mainContainer.add(createFooterStatusPanel(), BorderLayout.SOUTH);

        setContentPane(mainContainer);
    }

    private void initMenuCatalog() {
        MenuItem burger = new MenuItem("DSH-01", "Gourmet Angus Burger", "Main", 15.50);
        MenuItem steak = new MenuItem("DSH-02", "Prime Ribeye Steak", "Main", 28.00);
        MenuItem pasta = new MenuItem("DSH-03", "Pasta Primavera", "Main", 12.00);
        MenuItem lemonade = new MenuItem("BEV-01", "Fresh Lemonade", "Beverage", 4.50);
        MenuItem icedTea = new MenuItem("BEV-02", "Iced Herbal Tea", "Beverage", 3.50);
        MenuItem garlicBread = new MenuItem("APP-01", "Cheesy Garlic Bread", "Appetizer", 6.50);

        menuCatalog.add(burger);
        menuCatalog.add(steak);
        menuCatalog.add(pasta);
        menuCatalog.add(lemonade);
        menuCatalog.add(icedTea);
        menuCatalog.add(garlicBread);

        itemIngredientMap.put("DSH-01", "Beef Patty");
        itemIngredientMap.put("DSH-02", "Beef Patty");
        itemIngredientMap.put("DSH-03", "Pasta");
        itemIngredientMap.put("BEV-01", "Lemon");
        itemIngredientMap.put("BEV-02", "Lemon");
        itemIngredientMap.put("APP-01", "Cheese");
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("SAVORIA RESTAURANT MANAGEMENT");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Enterprise POS • Table Seating • Kitchen • Stock • Staff");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(203, 213, 225));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 3));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        header.add(textPanel, BorderLayout.WEST);

        // System status badge
        JLabel readyBadge = new JLabel("● SYSTEM ACTIVE");
        readyBadge.setFont(BADGE_FONT);
        readyBadge.setForeground(new Color(74, 222, 128)); // Emerald 400
        header.add(readyBadge, BorderLayout.EAST);

        return header;
    }

    private JTabbedPane createTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(SUBTITLE_FONT);

        tabbedPane.addTab("POS & Orders", createPosTab());
        tabbedPane.addTab("Tables Floor", createTablesTab());
        tabbedPane.addTab("Reservations", createReservationsTab());
        tabbedPane.addTab("Inventory Stock", createInventoryTab());
        tabbedPane.addTab("Staff Management", createStaffTab());

        // Refresh dynamic tabs when clicked
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 1)
                refreshTablesGrid();
            if (selectedIndex == 2)
                refreshReservationsTable();
            if (selectedIndex == 3)
                refreshInventoryTable();
            if (selectedIndex == 4)
                refreshStaffTable();
        });

        return tabbedPane;
    }

    // ==========================================
    // TAB 1: POS & ORDERS
    // ==========================================
    private JPanel createPosTab() {
        JPanel posPanel = new JPanel(new BorderLayout(10, 10));
        posPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Order Control Bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        topBar.setBackground(CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(5, 10, 5, 10)));

        topBar.add(new JLabel("Table:"));
        tableSelectCombo = new JComboBox<>(new String[] { "Table #1 (Cap 2)", "Table #2 (Cap 2)", "Table #3 (Cap 4)",
                "Table #4 (Cap 4)", "Table #5 (Cap 8)" });
        topBar.add(tableSelectCombo);

        topBar.add(new JLabel("Server:"));
        serverSelectCombo = new JComboBox<>(
                new String[] { "Alex Mercer (WAITER)", "Elena Vance (CHEF)", "David Miller (MANAGER)" });
        topBar.add(serverSelectCombo);

        JButton startOrderBtn = new JButton("+ New Order");
        stylePrimaryButton(startOrderBtn);
        startOrderBtn.addActionListener(e -> handleStartNewOrder());
        topBar.add(startOrderBtn);

        topBar.add(Box.createHorizontalStrut(15));
        topBar.add(new JLabel("Order ID:"));
        orderIdLabel = new JLabel("NONE");
        orderIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        orderIdLabel.setForeground(ACCENT_COLOR);
        topBar.add(orderIdLabel);

        topBar.add(new JLabel("Status:"));
        orderStatusLabel = new JLabel("IDLE");
        orderStatusLabel.setFont(BADGE_FONT);
        orderStatusLabel.setForeground(Color.GRAY);
        topBar.add(orderStatusLabel);

        posPanel.add(topBar, BorderLayout.NORTH);

        // Center Split: Left (Menu item adder & Items Table), Right (Totals & Checkout)
        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 15, 0));

        // LEFT: Item Picker & Order Items Table
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));

        // Item Selector Panel
        JPanel itemSelectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        itemSelectPanel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(203, 213, 225)), "Add Dishes / Beverages to Order",
                TitledBorder.LEFT, TitledBorder.TOP, SUBTITLE_FONT, PRIMARY_COLOR));

        menuItemCombo = new JComboBox<>();
        for (MenuItem item : menuCatalog) {
            menuItemCombo.addItem(new MenuItemWrapper(item));
        }
        itemSelectPanel.add(new JLabel("Item:"));
        itemSelectPanel.add(menuItemCombo);

        itemSelectPanel.add(new JLabel("Qty:"));
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        itemSelectPanel.add(quantitySpinner);

        JButton addItemBtn = new JButton("Add Item");
        styleSuccessButton(addItemBtn);
        addItemBtn.addActionListener(e -> handleAddItemToOrder());
        itemSelectPanel.add(addItemBtn);

        leftPanel.add(itemSelectPanel, BorderLayout.NORTH);

        // Order Items Table
        String[] columns = { "Item ID", "Dish/Drink", "Price", "Qty", "Total" };
        orderItemsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderItemsTable = new JTable(orderItemsTableModel);
        orderItemsTable.setRowHeight(26);
        orderItemsTable.setFont(BODY_FONT);
        orderItemsTable.getTableHeader().setFont(SUBTITLE_FONT);
        leftPanel.add(new JScrollPane(orderItemsTable), BorderLayout.CENTER);

        // Order Table Actions (Remove, Decrease, Kitchen Dispatch)
        JPanel itemActionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JButton decQtyBtn = new JButton("- Decrease Qty");
        decQtyBtn.addActionListener(e -> handleDecreaseQuantity());
        itemActionPanel.add(decQtyBtn);

        JButton removeItemBtn = new JButton("Remove Item");
        removeItemBtn.setForeground(DANGER_COLOR);
        removeItemBtn.addActionListener(e -> handleRemoveItem());
        itemActionPanel.add(removeItemBtn);

        JButton kitchenBtn = new JButton("Dispatch to Kitchen");
        kitchenBtn.addActionListener(e -> handleDispatchKitchen());
        itemActionPanel.add(kitchenBtn);

        JButton readyBtn = new JButton("Mark Ready");
        readyBtn.addActionListener(e -> handleMarkReady());
        itemActionPanel.add(readyBtn);

        leftPanel.add(itemActionPanel, BorderLayout.SOUTH);
        centerSplit.add(leftPanel);

        // RIGHT: Billing, Promo Codes & Payment Settlement
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(203, 213, 225)), "Bill Summary & Payment",
                TitledBorder.LEFT, TitledBorder.TOP, SUBTITLE_FONT, PRIMARY_COLOR));

        JPanel billDetailsPanel = new JPanel(new GridBagLayout());
        billDetailsPanel.setBackground(CARD_BG);
        billDetailsPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Coupon code
        gbc.gridx = 0;
        gbc.gridy = 0;
        billDetailsPanel.add(new JLabel("Promo Code:"), gbc);
        gbc.gridx = 1;
        couponField = new JTextField(10);
        billDetailsPanel.add(couponField, gbc);
        gbc.gridx = 2;
        JButton applyCouponBtn = new JButton("Apply");
        applyCouponBtn.addActionListener(e -> handleApplyCoupon());
        billDetailsPanel.add(applyCouponBtn, gbc);

        // Tip Field
        gbc.gridx = 0;
        gbc.gridy = 1;
        billDetailsPanel.add(new JLabel("Tip ($):"), gbc);
        gbc.gridx = 1;
        tipField = new JTextField("5.00", 10);
        tipField.addActionListener(e -> updateBillSummary());
        billDetailsPanel.add(tipField, gbc);
        gbc.gridx = 2;
        JButton recalcTipBtn = new JButton("Update Tip");
        recalcTipBtn.addActionListener(e -> updateBillSummary());
        billDetailsPanel.add(recalcTipBtn, gbc);

        // Separator
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        billDetailsPanel.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;

        // Subtotal
        gbc.gridx = 0;
        gbc.gridy = 3;
        billDetailsPanel.add(new JLabel("Subtotal:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        subtotalLabel = new JLabel("$0.00");
        subtotalLabel.setFont(SUBTITLE_FONT);
        billDetailsPanel.add(subtotalLabel, gbc);
        gbc.gridwidth = 1;

        // Discount
        gbc.gridx = 0;
        gbc.gridy = 4;
        billDetailsPanel.add(new JLabel("Discount:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        discountLabel = new JLabel("-$0.00");
        discountLabel.setForeground(SUCCESS_COLOR);
        discountLabel.setFont(SUBTITLE_FONT);
        billDetailsPanel.add(discountLabel, gbc);
        gbc.gridwidth = 1;

        // Tax
        gbc.gridx = 0;
        gbc.gridy = 5;
        billDetailsPanel.add(new JLabel("Tax (10%):"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        taxLabel = new JLabel("$0.00");
        taxLabel.setFont(SUBTITLE_FONT);
        billDetailsPanel.add(taxLabel, gbc);
        gbc.gridwidth = 1;

        // Grand Total
        gbc.gridx = 0;
        gbc.gridy = 6;
        JLabel gtTitle = new JLabel("Grand Total:");
        gtTitle.setFont(TITLE_FONT);
        billDetailsPanel.add(gtTitle, gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        grandTotalLabel = new JLabel("$0.00");
        grandTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        grandTotalLabel.setForeground(ACCENT_COLOR);
        billDetailsPanel.add(grandTotalLabel, gbc);

        rightPanel.add(billDetailsPanel, BorderLayout.CENTER);

        // Payment Buttons Panel
        JPanel paymentActions = new JPanel(new GridLayout(3, 1, 8, 8));
        paymentActions.setBorder(new EmptyBorder(10, 20, 15, 20));

        JButton cashPayBtn = new JButton("Cash Payment");
        styleSuccessButton(cashPayBtn);
        cashPayBtn.setFont(SUBTITLE_FONT);
        cashPayBtn.addActionListener(e -> handleCashPayment());
        paymentActions.add(cashPayBtn);

        JButton cardPayBtn = new JButton("Credit/Debit Card Payment");
        stylePrimaryButton(cardPayBtn);
        cardPayBtn.setFont(SUBTITLE_FONT);
        cardPayBtn.addActionListener(e -> handleCardPayment());
        paymentActions.add(cardPayBtn);

        JButton giftCardBtn = new JButton("Gift Card Payment");
        giftCardBtn.setFont(SUBTITLE_FONT);
        giftCardBtn.addActionListener(e -> handleGiftCardPayment());
        paymentActions.add(giftCardBtn);

        rightPanel.add(paymentActions, BorderLayout.SOUTH);
        centerSplit.add(rightPanel);

        posPanel.add(centerSplit, BorderLayout.CENTER);
        return posPanel;
    }

    private void handleStartNewOrder() {
        int tableNum = tableSelectCombo.getSelectedIndex() + 1;
        String rawServer = (String) serverSelectCombo.getSelectedItem();
        String serverName = rawServer != null ? rawServer.split(" \\(")[0] : "Server";

        currentOrder = orderManager.createOrder(tableNum, serverName);
        orderIdLabel.setText(currentOrder.getOrderId());
        orderStatusLabel.setText(currentOrder.getStatus());
        orderStatusLabel.setForeground(ACCENT_COLOR);

        // Mark table occupied
        Table table = tableManager.getTable(tableNum);
        if (table != null) {
            table.seat(currentOrder);
        }

        refreshOrderItemsTable();
        updateBillSummary();
        refreshTablesGrid();
        refreshStaffTable();
        JOptionPane.showMessageDialog(this,
                "Created Order #" + currentOrder.getOrderId() + " for Table #" + tableNum + " (Server: " + serverName
                        + ")",
                "Order Created", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleAddItemToOrder() {
        if (currentOrder == null) {
            JOptionPane.showMessageDialog(this, "Please click '+ New Order' to begin.", "No Active Order",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        MenuItemWrapper wrapper = (MenuItemWrapper) menuItemCombo.getSelectedItem();
        if (wrapper == null)
            return;
        MenuItem item = wrapper.getItem();
        int qty = (Integer) quantitySpinner.getValue();
        String ingredient = itemIngredientMap.get(item.getId());

        try {
            orderManager.addItemToOrder(currentOrder.getOrderId(), item, qty, ingredient);
            refreshOrderItemsTable();
            updateBillSummary();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock / Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDecreaseQuantity() {
        if (currentOrder == null)
            return;
        int row = orderItemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item from the order table.", "Select Item",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String itemId = (String) orderItemsTableModel.getValueAt(row, 0);
        orderManager.decreaseItemQuantity(currentOrder.getOrderId(), itemId, 1);
        refreshOrderItemsTable();
        updateBillSummary();
    }

    private void handleRemoveItem() {
        if (currentOrder == null)
            return;
        int row = orderItemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item from the order table.", "Select Item",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String itemId = (String) orderItemsTableModel.getValueAt(row, 0);
        orderManager.removeItemFromOrder(currentOrder.getOrderId(), itemId);
        refreshOrderItemsTable();
        updateBillSummary();
    }

    private void handleDispatchKitchen() {
        if (currentOrder == null)
            return;
        try {
            orderManager.dispatchToKitchen(currentOrder.getOrderId());
            orderStatusLabel.setText(currentOrder.getStatus());
            orderStatusLabel.setForeground(new Color(202, 138, 4)); // Yellow 600
            JOptionPane.showMessageDialog(this,
                    "Order #" + currentOrder.getOrderId() + " dispatched to Kitchen Display (PREPARING)!",
                    "Kitchen Dispatch", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleMarkReady() {
        if (currentOrder == null)
            return;
        try {
            orderManager.markOrderReady(currentOrder.getOrderId());
            orderStatusLabel.setText(currentOrder.getStatus());
            orderStatusLabel.setForeground(SUCCESS_COLOR);
            JOptionPane.showMessageDialog(this, "Order #" + currentOrder.getOrderId() + " marked READY for serving!",
                    "Order Ready", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleApplyCoupon() {
        if (currentOrder == null)
            return;
        String coupon = couponField.getText().trim();
        if (coupon.isEmpty())
            return;
        try {
            double discount = discountService.applyDiscountToOrder(currentOrder, coupon);
            updateBillSummary();
            JOptionPane.showMessageDialog(this,
                    "Coupon '" + coupon.toUpperCase() + "' applied! Discount: $" + String.format("%.2f", discount),
                    "Coupon Applied", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Coupon", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCashPayment() {
        if (currentOrder == null || currentOrder.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No active order items to pay for.", "Order Empty",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        double tip = getEnteredTip();
        double grandTotal = currentOrder.calculateGrandTotal(tip);

        String input = JOptionPane.showInputDialog(this,
                String.format("Total Due: $%.2f (Including $%.2f Tip)\nEnter Cash Tendered ($):", grandTotal, tip),
                String.format("%.2f", Math.ceil(grandTotal)));

        if (input == null || input.trim().isEmpty())
            return;

        try {
            double tendered = Double.parseDouble(input.trim());
            double change = paymentProcessor.processCashPayment(currentOrder, tendered, tip);
            finalizeOrderPayment("CASH", String.format("Change Returned: $%.2f", change));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Payment Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCardPayment() {
        if (currentOrder == null || currentOrder.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No active order items to pay for.", "Order Empty",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        double tip = getEnteredTip();
        double grandTotal = currentOrder.calculateGrandTotal(tip);

        String cardNum = JOptionPane.showInputDialog(this,
                String.format("Total Due: $%.2f\nEnter 16-Digit Card Number:", grandTotal),
                "4111222233334444");

        if (cardNum == null || cardNum.trim().isEmpty())
            return;

        try {
            String authCode = paymentProcessor.processCardPayment(currentOrder, cardNum.trim(), tip);
            finalizeOrderPayment("CARD", "Approval Code: " + authCode);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Card Declined", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleGiftCardPayment() {
        if (currentOrder == null || currentOrder.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No active order items to pay for.", "Order Empty",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        double tip = getEnteredTip();
        double grandTotal = currentOrder.calculateGrandTotal(tip);

        String cardCode = JOptionPane.showInputDialog(this,
                String.format("Total Due: $%.2f\nEnter Gift Card Code (e.g., GC-1001 [$50], GC-1002 [$100]):",
                        grandTotal),
                "GC-1002");

        if (cardCode == null || cardCode.trim().isEmpty())
            return;

        try {
            paymentProcessor.processGiftCardPayment(currentOrder, cardCode.trim(), tip);
            double remaining = paymentProcessor.getGiftCardBalance(cardCode.trim());
            finalizeOrderPayment("GIFT CARD", String.format("Remaining Card Balance: $%.2f", remaining));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gift Card Payment Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void finalizeOrderPayment(String method, String details) {
        orderStatusLabel.setText(currentOrder.getStatus());
        orderStatusLabel.setForeground(SUCCESS_COLOR);

        // Release Table
        tableManager.releaseTable(currentOrder.getTableNumber());

        JOptionPane.showMessageDialog(this,
                "Payment Successful via " + method + "!\n" + details + "\nTable #" + currentOrder.getTableNumber()
                        + " is now released and AVAILABLE.",
                "Receipt & Settlement", JOptionPane.INFORMATION_MESSAGE);

        refreshOrderItemsTable();
        updateBillSummary();
        refreshTablesGrid();
        refreshStaffTable();
    }

    private double getEnteredTip() {
        try {
            return Double.parseDouble(tipField.getText().trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void refreshOrderItemsTable() {
        orderItemsTableModel.setRowCount(0);
        if (currentOrder != null) {
            for (OrderItem oi : currentOrder.getItems()) {
                orderItemsTableModel.addRow(new Object[] {
                        oi.getMenuItem().getId(),
                        oi.getMenuItem().getName(),
                        String.format("$%.2f", oi.getMenuItem().getPrice()),
                        oi.getQuantity(),
                        String.format("$%.2f", oi.getTotalPrice())
                });
            }
        }
    }

    private void updateBillSummary() {
        if (currentOrder == null) {
            subtotalLabel.setText("$0.00");
            discountLabel.setText("-$0.00");
            taxLabel.setText("$0.00");
            grandTotalLabel.setText("$0.00");
            return;
        }
        double subtotal = currentOrder.calculateSubtotal();
        double discount = currentOrder.getDiscountAmount();
        double tax = currentOrder.calculateTax();
        double tip = getEnteredTip();
        double grandTotal = currentOrder.calculateGrandTotal(tip);

        subtotalLabel.setText(String.format("$%.2f", subtotal));
        discountLabel.setText(String.format("-$%.2f", discount));
        taxLabel.setText(String.format("$%.2f", tax));
        grandTotalLabel.setText(String.format("$%.2f", grandTotal));
    }

    // ==========================================
    // TAB 2: TABLE MANAGEMENT
    // ==========================================
    private JPanel createTablesTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JButton seatPartyBtn = new JButton("Seat Customer Party");
        styleSuccessButton(seatPartyBtn);
        seatPartyBtn.addActionListener(e -> handleSeatParty());
        topBar.add(seatPartyBtn);

        JButton releaseBtn = new JButton("Release Selected Table");
        releaseBtn.addActionListener(e -> handleReleaseTable());
        topBar.add(releaseBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTablesGrid());
        topBar.add(refreshBtn);

        panel.add(topBar, BorderLayout.NORTH);

        tablesGridPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        refreshTablesGrid();
        panel.add(new JScrollPane(tablesGridPanel), BorderLayout.CENTER);

        return panel;
    }

    private void refreshTablesGrid() {
        tablesGridPanel.removeAll();
        for (Table table : tableManager.getAllTables()) {
            JPanel card = new JPanel(new BorderLayout(8, 8));
            boolean isAvail = "AVAILABLE".equals(table.getStatus());
            card.setBackground(isAvail ? new Color(240, 253, 244) : new Color(254, 242, 242));
            card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(isAvail ? new Color(187, 247, 208) : new Color(254, 202, 202), 2),
                new EmptyBorder(15, 15, 15, 15)));

            JLabel title = new JLabel("Table #" + table.getTableNumber());
            title.setFont(TITLE_FONT);
            title.setForeground(PRIMARY_COLOR);

            JLabel capLabel = new JLabel("Max Capacity: " + table.getCapacity() + " Guests");
            capLabel.setFont(BODY_FONT);

            JLabel statusLabel = new JLabel(isAvail ? "● AVAILABLE" : "● OCCUPIED");
            statusLabel.setFont(BADGE_FONT);
            statusLabel.setForeground(isAvail ? SUCCESS_COLOR : DANGER_COLOR);

            String orderInfo = table.getCurrentOrder() != null ? "Active Order: " + table.getCurrentOrder().getOrderId()
                    : "No active order";
            JLabel orderLabel = new JLabel(orderInfo);
            orderLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));

            String serverName = (table.getCurrentOrder() != null && table.getCurrentOrder().getServerName() != null)
                    ? table.getCurrentOrder().getServerName()
                    : "Unassigned";
            JLabel serverLabel = new JLabel("Waiter/Server: " + serverName);
            serverLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            serverLabel.setForeground(PRIMARY_COLOR);

            JPanel content = new JPanel(new GridLayout(4, 1, 0, 4));
            content.setOpaque(false);
            content.add(capLabel);
            content.add(statusLabel);
            content.add(orderLabel);
            content.add(serverLabel);

            card.add(title, BorderLayout.NORTH);
            card.add(content, BorderLayout.CENTER);

            tablesGridPanel.add(card);
        }
        tablesGridPanel.revalidate();
        tablesGridPanel.repaint();
    }

    private void handleSeatParty() {
        String input = JOptionPane.showInputDialog(this, "Enter Party Size (1 - 8 guests):", "2");
        if (input == null || input.trim().isEmpty())
            return;
        try {
            int partySize = Integer.parseInt(input.trim());
            Table table = tableManager.seatCustomer(partySize, null);
            refreshTablesGrid();
            refreshStaffTable();
            JOptionPane.showMessageDialog(this, "Party of " + partySize + " seated at Table #" + table.getTableNumber()
                    + " (Capacity: " + table.getCapacity() + ")", "Seating Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Seat Party", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleReleaseTable() {
        String input = JOptionPane.showInputDialog(this, "Enter Table Number to Release (1 - 5):", "1");
        if (input == null || input.trim().isEmpty())
            return;
        try {
            int tableNum = Integer.parseInt(input.trim());
            tableManager.releaseTable(tableNum);
            refreshTablesGrid();
            refreshStaffTable();
            JOptionPane.showMessageDialog(this, "Table #" + tableNum + " released and marked AVAILABLE.",
                    "Table Released", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // TAB 3: RESERVATIONS
    // ==========================================
    private JPanel createReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));

        JButton newResBtn = new JButton("New Reservation");
        styleSuccessButton(newResBtn);
        newResBtn.addActionListener(e -> handleNewReservation());
        topBar.add(newResBtn);

        JButton seatResBtn = new JButton("Check-In & Seat");
        stylePrimaryButton(seatResBtn);
        seatResBtn.addActionListener(e -> handleSeatReservation());
        topBar.add(seatResBtn);

        JButton cancelResBtn = new JButton("Cancel Reservation");
        cancelResBtn.setForeground(DANGER_COLOR);
        cancelResBtn.addActionListener(e -> handleCancelReservation());
        topBar.add(cancelResBtn);

        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = { "Res ID", "Customer Name", "Phone", "Party Size", "Assigned Table", "Status" };
        resTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resTable = new JTable(resTableModel);
        resTable.setRowHeight(26);
        resTable.setFont(BODY_FONT);
        resTable.getTableHeader().setFont(SUBTITLE_FONT);

        panel.add(new JScrollPane(resTable), BorderLayout.CENTER);
        return panel;
    }

    private void handleNewReservation() {
        JTextField nameField = new JTextField(15);
        JTextField phoneField = new JTextField(12);
        JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 8, 1));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Customer Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone Number:"));
        form.add(phoneField);
        form.add(new JLabel("Party Size:"));
        form.add(sizeSpinner);

        int result = JOptionPane.showConfirmDialog(this, form, "Create Table Reservation",
                JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            int size = (Integer) sizeSpinner.getValue();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer name is required.", "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Reservation res = resManager.createReservation(name, phone, size);
                addReservationToTable(res);
                JOptionPane.showMessageDialog(this,
                        "Reservation Created!\nID: " + res.getReservationId() + "\nCustomer: " + res.getCustomerName()
                                + "\nAssigned Table #" + res.getTableNumber(),
                        "Reservation Confirmed", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Reservation Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleSeatReservation() {
        int row = resTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation from the table.", "Selection Required",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String resId = (String) resTableModel.getValueAt(row, 0);
        try {
            Table seated = resManager.checkInAndSeat(resId, null);
            refreshReservationsTable();
            JOptionPane.showMessageDialog(this,
                    "Reservation #" + resId + " checked in! Guests seated at Table #"
                            + (seated != null ? seated.getTableNumber() : "N/A"),
                    "Guest Seated", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCancelReservation() {
        int row = resTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation from the table.", "Selection Required",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String resId = (String) resTableModel.getValueAt(row, 0);
        boolean success = resManager.cancelReservation(resId);
        if (success) {
            refreshReservationsTable();
            JOptionPane.showMessageDialog(this, "Reservation #" + resId + " has been cancelled.",
                    "Reservation Cancelled", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshReservationsTable() {
        // Table refreshes dynamically via UI actions
        // Re-read current rows or update state
        for (int r = 0; r < resTableModel.getRowCount(); r++) {
            String id = (String) resTableModel.getValueAt(r, 0);
            Reservation res = resManager.getReservation(id);
            if (res != null) {
                resTableModel.setValueAt(res.getStatus(), r, 5);
            }
        }
    }

    // Helper to add row directly when created
    private void addReservationToTable(Reservation res) {
        resTableModel.addRow(new Object[] {
                res.getReservationId(),
                res.getCustomerName(),
                res.getPhone(),
                res.getPartySize(),
                "Table #" + res.getTableNumber(),
                res.getStatus()
        });
    }

    // ==========================================
    // TAB 4: INVENTORY MANAGEMENT
    // ==========================================
    private JPanel createInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));

        JComboBox<String> ingredientCombo = new JComboBox<>(
                new String[] { "Beef Patty", "Brioche Bun", "Cheese", "Pasta", "Lemon" });
        topBar.add(new JLabel("Ingredient:"));
        topBar.add(ingredientCombo);

        JSpinner restockSpinner = new JSpinner(new SpinnerNumberModel(20.0, 1.0, 500.0, 5.0));
        topBar.add(new JLabel("Add Units:"));
        topBar.add(restockSpinner);

        JButton restockBtn = new JButton("Restock Units");
        styleSuccessButton(restockBtn);
        restockBtn.addActionListener(e -> {
            String item = (String) ingredientCombo.getSelectedItem();
            double qty = (Double) restockSpinner.getValue();
            inventoryService.restock(item, qty);
            refreshInventoryTable();
            JOptionPane.showMessageDialog(this, "Restocked " + qty + " units of " + item + "!", "Inventory Restocked",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        topBar.add(restockBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshInventoryTable());
        topBar.add(refreshBtn);

        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = { "Ingredient Name", "Current Stock (Units)", "Stock Health Status" };
        inventoryTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventoryTable = new JTable(inventoryTableModel);
        inventoryTable.setRowHeight(26);
        inventoryTable.setFont(BODY_FONT);
        inventoryTable.getTableHeader().setFont(SUBTITLE_FONT);

        refreshInventoryTable();
        panel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        return panel;
    }

    private void refreshInventoryTable() {
        inventoryTableModel.setRowCount(0);
        String[] ingredients = { "Beef Patty", "Brioche Bun", "Cheese", "Pasta", "Lemon" };
        for (String ing : ingredients) {
            double stock = inventoryService.getStock(ing);
            boolean low = inventoryService.isLowStock(ing, 15.0);
            inventoryTableModel.addRow(new Object[] {
                    ing,
                    String.format("%.1f", stock),
                    low ? "LOW STOCK ALERT" : "HEALTHY"
            });
        }
    }

    // ==========================================
    // TAB 5: STAFF MANAGEMENT
    // ==========================================
    private JPanel createStaffTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));

        topBar.add(new JLabel("Role Filter:"));
        roleFilterCombo = new JComboBox<>(new String[] { "ALL", "WAITER", "CHEF", "MANAGER", "BARTENDER" });
        roleFilterCombo.addActionListener(e -> refreshStaffTable());
        topBar.add(roleFilterCombo);

        JButton addShiftBtn = new JButton("Schedule Shift");
        styleSuccessButton(addShiftBtn);
        addShiftBtn.addActionListener(e -> handleScheduleShift());
        topBar.add(addShiftBtn);

        JButton terminateBtn = new JButton("Terminate / Deactivate");
        terminateBtn.setForeground(DANGER_COLOR);
        terminateBtn.addActionListener(e -> handleTerminateStaff());
        topBar.add(terminateBtn);

        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = { "Employee ID", "Name", "Role", "Monthly Salary", "Status", "Current Table", "Scheduled Days" };
        staffTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        staffTable = new JTable(staffTableModel);
        staffTable.setRowHeight(26);
        staffTable.setFont(BODY_FONT);
        staffTable.getTableHeader().setFont(SUBTITLE_FONT);

        refreshStaffTable();
        panel.add(new JScrollPane(staffTable), BorderLayout.CENTER);

        return panel;
    }

    private void refreshStaffTable() {
        staffTableModel.setRowCount(0);
        String filter = (String) roleFilterCombo.getSelectedItem();
        List<Employee> list = "ALL".equals(filter) ? empManager.getAllEmployees()
                : empManager.getEmployeesByRole(filter);

        for (Employee e : list) {
            List<String> assignedTables = new ArrayList<>();
            for (Table table : tableManager.getAllTables()) {
                if (table.getCurrentOrder() != null && table.getCurrentOrder().getServerName() != null) {
                    if (table.getCurrentOrder().getServerName().equalsIgnoreCase(e.getName())
                            || e.getName().equalsIgnoreCase(table.getCurrentOrder().getServerName())) {
                        assignedTables.add("Table #" + table.getTableNumber());
                    }
                }
            }
            String currentTable = assignedTables.isEmpty() ? "None (Free)" : String.join(", ", assignedTables);

            staffTableModel.addRow(new Object[] {
                    e.getId(),
                    e.getName(),
                    e.getRole(),
                    String.format("$%.2f", e.getSalary()),
                    e.isActive() ? "ACTIVE" : "INACTIVE",
                    currentTable,
                    e.getScheduledDays().toString()
            });
        }
    }

    private void handleScheduleShift() {
        int row = staffTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee from the table.", "Selection Required",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String empId = (String) staffTableModel.getValueAt(row, 0);

        String dayInput = JOptionPane.showInputDialog(this, "Enter Shift Day Number (e.g., 1, 2, 3, 4...):", "1");
        if (dayInput == null || dayInput.trim().isEmpty())
            return;

        try {
            int day = Integer.parseInt(dayInput.trim());
            empManager.scheduleShift(empId, day);
            refreshStaffTable();
            JOptionPane.showMessageDialog(this, "Shift on Day #" + day + " scheduled for Employee " + empId + "!",
                    "Shift Scheduled", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Scheduling Policy Violation",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleTerminateStaff() {
        int row = staffTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee from the table.", "Selection Required",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String empId = (String) staffTableModel.getValueAt(row, 0);
        boolean success = empManager.terminateEmployee(empId);
        if (success) {
            refreshStaffTable();
            JOptionPane.showMessageDialog(this, "Employee " + empId + " marked INACTIVE.", "Employee Terminated",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private JPanel createFooterStatusPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(241, 245, 249));
        footer.setBorder(new EmptyBorder(6, 15, 6, 15));

        JLabel infoLabel = new JLabel("Savoria Management System • Ready for Operations & Unit Testing");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setForeground(new Color(100, 116, 139));
        footer.add(infoLabel, BorderLayout.WEST);

        JLabel versionLabel = new JLabel("v1.0.0 (Swing Desktop)");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        versionLabel.setForeground(new Color(100, 116, 139));
        footer.add(versionLabel, BorderLayout.EAST);

        return footer;
    }

    // ==========================================
    // UI Helpers & Wrappers
    // ==========================================
    private static class MenuItemWrapper {
        private final MenuItem item;

        public MenuItemWrapper(MenuItem item) {
            this.item = item;
        }

        public MenuItem getItem() {
            return item;
        }

        @Override
        public String toString() {
            return String.format("%s - $%.2f (%s)", item.getName(), item.getPrice(), item.getCategory());
        }
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setForeground(PRIMARY_COLOR);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    private void styleSuccessButton(JButton btn) {
        btn.setForeground(SUCCESS_COLOR);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            RestaurantGUI gui = new RestaurantGUI();
            gui.setVisible(true);
        });
    }
}
