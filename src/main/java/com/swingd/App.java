package com.swingd;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * SwingDemo application designed as a POC
 * for GUI test tooling evaluation (AssertJ-Swing, Jemmy, Squish).
 */
public class App extends JFrame {

    // ── Layout ──────────────────────────────────────────────────────────────
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel centerCardPanel = new JPanel(cardLayout);

    // ── Table ────────────────────────────────────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable dataTable;
    private TableRowSorter<DefaultTableModel> rowSorter;

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JLabel lblStatus;
    private JLabel lblCount;

    // ── Form fields ───────────────────────────────────────────────────────────
    private JTextField productNameInput;
    private JLabel productIdInput; // displays the auto-generated ID
    private JComboBox<String> categoryComboBox;
    private JTextField priceInput;
    private JLabel validationLabel;
    private boolean isEditMode = false;
    private int editingRow = -1;

    // ── Bottom bar ────────────────────────────────────────────────────────────
    private JLabel statusBar;

    // ── Search ────────────────────────────────────────────────────────────────
    private JTextField searchInput;

    // ── ID counter ───────────────────────────────────────────────────────────
    private int nextId = 104;

    // ─────────────────────────────────────────────────────────────────────────
    public App() {
        setTitle("Inventory Manager - GUI Test POC");
        setSize(860, 580);
        setMinimumSize(new Dimension(760, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        buildNavBar();
        buildSidebar();
        buildCenterPanel();
        buildStatusBar();

        setVisible(false); // caller decides when to show
    }

    // ─── Navigation Bar ───────────────────────────────────────────────────────
    private void buildNavBar() {
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 7));
        navBar.setName("navigationBar");
        navBar.setBackground(new Color(30, 55, 100));

        JButton btnView = makeNavButton("View Table", "navViewButton");
        JButton btnAdd = makeNavButton("Add Product", "navFormButton");
        JButton btnSearch = makeNavButton("Search", "navSearchButton");

        navBar.add(btnView);
        navBar.add(btnAdd);
        navBar.add(btnSearch);
        add(navBar, BorderLayout.NORTH);

        btnView.addActionListener(e -> showCard("VIEW_TABLE"));
        btnAdd.addActionListener(e -> {
            resetForm();
            showCard("ADD_FORM");
        });
        btnSearch.addActionListener(e -> showCard("SEARCH_VIEW"));
    }

    private JButton makeNavButton(String text, String name) {
        JButton b = new JButton(text);
        b.setName(name);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(55, 90, 160));
        // opaque=true required on macOS Aqua LAF for setBackground() to take effect
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setContentAreaFilled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ─── Sidebar ──────────────────────────────────────────────────────────────
    private void buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setName("sidebarPanel");
        sidebar.setBackground(new Color(245, 247, 252));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(16, 12, 16, 12)));
        sidebar.setPreferredSize(new Dimension(160, 0));

        lblStatus = new JLabel("● Online");
        lblStatus.setName("statusLabel");
        lblStatus.setForeground(new Color(30, 160, 60));
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 13));

        lblCount = new JLabel("Total Items: 3");
        lblCount.setName("countLabel");
        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel lblSystem = new JLabel("SYSTEM INFO");
        lblSystem.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblSystem.setForeground(Color.GRAY);

        sidebar.add(lblSystem);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(lblStatus);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(lblCount);
        sidebar.add(Box.createVerticalGlue());

        // Delete / Edit action buttons (operate on table selection)
        JButton deleteButton = new JButton("Delete Row");
        deleteButton.setName("deleteButton");
        deleteButton.setForeground(new Color(180, 30, 30));
        deleteButton.addActionListener(e -> deleteSelectedRow());

        JButton editButton = new JButton("Edit Row");
        editButton.setName("editButton");
        editButton.addActionListener(e -> loadRowForEdit());

        sidebar.add(deleteButton);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(editButton);

        add(sidebar, BorderLayout.WEST);
    }

    // ─── Center CardLayout ────────────────────────────────────────────────────
    private void buildCenterPanel() {
        centerCardPanel.setName("centerCardPanel");
        centerCardPanel.add(buildTableCard(), "VIEW_TABLE");
        centerCardPanel.add(buildFormCard(), "ADD_FORM");
        centerCardPanel.add(buildSearchCard(), "SEARCH_VIEW");
        add(centerCardPanel, BorderLayout.CENTER);
    }

    // ─── Card A: Table View ───────────────────────────────────────────────────
    private JPanel buildTableCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setName("tableCard");
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = { "ID", "Product Name", "Category", "Price (£)" };
        Object[][] data = {
                { "101", "MacBook Pro", "Electronics", "1999.99" },
                { "102", "Logitech Mouse", "Peripherals", "49.99" },
                { "103", "Dell Monitor", "Electronics", "349.00" }
        };
        tableModel = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        dataTable = new JTable(tableModel);
        dataTable.setName("inventoryTable");
        dataTable.setRowHeight(26);
        dataTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dataTable.getTableHeader().setReorderingAllowed(false);

        rowSorter = new TableRowSorter<>(tableModel);
        dataTable.setRowSorter(rowSorter);

        // Double-click to load for editing
        dataTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2)
                    loadRowForEdit();
            }
        });

        panel.add(new JScrollPane(dataTable), BorderLayout.CENTER);

        JLabel hint = new JLabel("Tip: double-click a row to edit it  |  use sidebar buttons to delete or edit");
        hint.setName("tableHintLabel");
        hint.setForeground(Color.GRAY);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        panel.add(hint, BorderLayout.SOUTH);

        return panel;
    }

    // ─── Card B: Add / Edit Form ──────────────────────────────────────────────
    private JPanel buildFormCard() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setName("formWrapper");

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setName("entryFormPanel");
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 140, 200)),
                "Product Entry Form",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Generated ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Product ID:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        productIdInput = new JLabel("(auto-generated)");
        productIdInput.setName("productIdInput");
        productIdInput.setForeground(Color.GRAY);
        productIdInput.setFont(new Font("Monospaced", Font.ITALIC, 12));
        formPanel.add(productIdInput, gbc);

        // Row 1: Product Name
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Product Name: *"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        productNameInput = new JTextField(20);
        productNameInput.setName("productNameInput");
        formPanel.add(productNameInput, gbc);

        // Row 2: Category
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Category: *"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        categoryComboBox = new JComboBox<>(new String[] { "Electronics", "Peripherals", "Office", "Furniture" });
        categoryComboBox.setName("categoryComboBox");
        formPanel.add(categoryComboBox, gbc);

        // Row 3: Price
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Price (£): *"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        priceInput = new JTextField(10);
        priceInput.setName("priceInput");
        formPanel.add(priceInput, gbc);

        // Row 4: Validation message
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        validationLabel = new JLabel(" ");
        validationLabel.setName("validationLabel");
        validationLabel.setForeground(new Color(190, 30, 30));
        validationLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        formPanel.add(validationLabel, gbc);

        // Row 5: Save button
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JButton btnSave = new JButton("Save Product");
        btnSave.setName("saveProductButton");
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSave.setBackground(new Color(40, 120, 200));
        btnSave.setForeground(Color.WHITE);
        // setOpaque + setContentAreaFilled required on macOS Aqua LAF
        // for custom background + foreground to actually render on JButton
        btnSave.setOpaque(true);
        btnSave.setContentAreaFilled(true);
        btnSave.setBorderPainted(false);
        btnSave.setFocusPainted(false);
        btnSave.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        formPanel.add(btnSave, gbc);

        btnSave.addActionListener(e -> saveProduct());

        wrapper.add(formPanel, BorderLayout.NORTH);
        return wrapper;
    }

    // ─── Card C: Search / Filter View ─────────────────────────────────────────
    private JPanel buildSearchCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setName("searchCard");
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setName("searchBarPanel");

        searchBar.add(new JLabel("Search:"));
        searchInput = new JTextField(20);
        searchInput.setName("searchInput");
        searchBar.add(searchInput);

        JButton searchButton = new JButton("Filter");
        searchButton.setName("searchButton");
        JButton clearSearchButton = new JButton("Clear");
        clearSearchButton.setName("clearSearchButton");

        searchBar.add(searchButton);
        searchBar.add(clearSearchButton);
        panel.add(searchBar, BorderLayout.NORTH);

        // Results table reuses same model + sorter
        JTable searchResultTable = new JTable(tableModel);
        searchResultTable.setName("searchResultTable");
        searchResultTable.setRowSorter(rowSorter);
        searchResultTable.setRowHeight(26);
        searchResultTable.setEnabled(false); // read-only view
        panel.add(new JScrollPane(searchResultTable), BorderLayout.CENTER);

        searchButton.addActionListener(e -> applySearch(searchInput.getText().trim()));
        clearSearchButton.addActionListener(e -> {
            searchInput.setText("");
            applySearch("");
        });
        // live filter as user types
        searchInput.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applySearch(searchInput.getText().trim());
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applySearch(searchInput.getText().trim());
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applySearch(searchInput.getText().trim());
            }
        });

        return panel;
    }

    // ─── Bottom Status Bar ────────────────────────────────────────────────────
    private void buildStatusBar() {
        statusBar = new JLabel(" Ready", SwingConstants.LEFT);
        statusBar.setName("statusBar");
        statusBar.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusBar.setForeground(Color.DARK_GRAY);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        add(statusBar, BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Business Logic
    // ─────────────────────────────────────────────────────────────────────────

    private void saveProduct() {
        String name = productNameInput.getText().trim();
        String cat = (String) categoryComboBox.getSelectedItem();
        String price = priceInput.getText().trim();

        // Validation
        if (name.isEmpty()) {
            validationLabel.setText("[!] Product name is required.");
            setStatus("Validation failed – name is empty.");
            return;
        }
        if (price.isEmpty()) {
            validationLabel.setText("[!] Price is required.");
            setStatus("Validation failed – price is empty.");
            return;
        }
        try {
            double p = Double.parseDouble(price);
            if (p < 0)
                throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            validationLabel.setText("[!] Price must be a positive number.");
            setStatus("Validation failed – invalid price.");
            return;
        }

        validationLabel.setText(" ");

        if (isEditMode && editingRow >= 0) {
            // Update existing row
            String id = (String) tableModel.getValueAt(editingRow, 0);
            tableModel.setValueAt(id, editingRow, 0);
            tableModel.setValueAt(name, editingRow, 1);
            tableModel.setValueAt(cat, editingRow, 2);
            tableModel.setValueAt(price, editingRow, 3);
            lblCount.setText("Total Items: " + tableModel.getRowCount());
            setStatus("Product [" + id + "] updated successfully.");
            JOptionPane.showMessageDialog(this,
                    "Product updated!\nID: " + id + "\nName: " + name,
                    "Updated", JOptionPane.INFORMATION_MESSAGE);
            isEditMode = false;
            editingRow = -1;
        } else {
            // Add new row
            String newId = String.valueOf(nextId++);
            tableModel.addRow(new Object[] { newId, name, cat, price });
            lblCount.setText("Total Items: " + tableModel.getRowCount());
            setStatus("Product [" + newId + "] added successfully.");
            JOptionPane.showMessageDialog(this,
                    "Product saved!\nID: " + newId + "\nName: " + name,
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        }

        resetForm();
        showCard("VIEW_TABLE");
    }

    private void deleteSelectedRow() {
        int viewRow = dataTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a row in the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            setStatus("Delete failed – no row selected.");
            return;
        }
        int modelRow = dataTable.convertRowIndexToModel(viewRow);
        String id = (String) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete product [" + id + "] " + name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.removeRow(modelRow);
            lblCount.setText("Total Items: " + tableModel.getRowCount());
            setStatus("Product [" + id + "] deleted.");
        }
    }

    private void loadRowForEdit() {
        showCard("VIEW_TABLE");
        int viewRow = dataTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a row to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = dataTable.convertRowIndexToModel(viewRow);
        isEditMode = true;
        editingRow = modelRow;
        String id = (String) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);
        String cat = (String) tableModel.getValueAt(modelRow, 2);
        String price = (String) tableModel.getValueAt(modelRow, 3);

        productIdInput.setText("ID: " + id + " (editing)");
        productIdInput.setForeground(new Color(180, 80, 0));
        productNameInput.setText(name);
        categoryComboBox.setSelectedItem(cat);
        priceInput.setText(price);
        validationLabel.setText(" ");
        setStatus("Editing product [" + id + "] – " + name);
        showCard("ADD_FORM");
    }

    private void resetForm() {
        isEditMode = false;
        editingRow = -1;
        productIdInput.setText("(auto-generated)");
        productIdInput.setForeground(Color.GRAY);
        productNameInput.setText("");
        categoryComboBox.setSelectedIndex(0);
        priceInput.setText("");
        validationLabel.setText(" ");
    }

    private void applySearch(String text) {
        if (text.isEmpty()) {
            rowSorter.setRowFilter(null);
            setStatus("Search cleared – showing all " + tableModel.getRowCount() + " items.");
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            setStatus("Filtering by \"" + text + "\".");
        }
    }

    private void showCard(String name) {
        cardLayout.show(centerCardPanel, name);
    }

    private void setStatus(String msg) {
        statusBar.setText(" " + msg);
    }

    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            App app = new App();
            app.setVisible(true);
        });
    }
}