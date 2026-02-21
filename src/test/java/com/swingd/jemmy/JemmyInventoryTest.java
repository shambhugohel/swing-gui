package com.swingd.jemmy;

import com.swingd.App;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;
import org.netbeans.jemmy.JemmyProperties;
import org.netbeans.jemmy.operators.*;
import org.netbeans.jemmy.util.NameComponentChooser;

import javax.swing.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Jemmy test suite for the Inventory Manager GUI.
 * Run with: {@code mvn test -pl . -Dtest=JemmyInventoryTest}
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class JemmyInventoryTest {

        private App appRef;
        private JFrameOperator mainFrame;
        private JButtonOperator navViewBtn;
        private JButtonOperator navFormBtn;
        private JButtonOperator navSearchBtn;
        private JButtonOperator deleteBtn;
        private JButtonOperator editBtn;

        @Before
        public void setUp() throws Exception {
                // Reduce default timeouts so tests fail fast when a component isn't found
                JemmyProperties.setCurrentTimeout("ComponentOperator.WaitComponentTimeout", 5000);
                JemmyProperties.setCurrentTimeout("DialogWaiter.WaitDialogTimeout", 5000);
                JemmyProperties.setCurrentTimeout("FrameWaiter.WaitFrameTimeout", 5000);

                // Launch the App on the EDT and capture the reference
                SwingUtilities.invokeAndWait(() -> {
                        appRef = new App();
                        appRef.setVisible(true);
                });

                mainFrame = new JFrameOperator(appRef);

                // Cache frequently used nav / sidebar operators
                navViewBtn = new JButtonOperator(mainFrame, new NameComponentChooser("navViewButton"));
                navFormBtn = new JButtonOperator(mainFrame, new NameComponentChooser("navFormButton"));
                navSearchBtn = new JButtonOperator(mainFrame, new NameComponentChooser("navSearchButton"));
                deleteBtn = new JButtonOperator(mainFrame, new NameComponentChooser("deleteButton"));
                editBtn = new JButtonOperator(mainFrame, new NameComponentChooser("editButton"));
        }

        @After
        public void tearDown() throws Exception {
                if (appRef != null) {
                        SwingUtilities.invokeAndWait(() -> {
                                appRef.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                                appRef.dispose();
                        });
                        appRef = null;
                }
                mainFrame = null;
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 1: Window title and visibility
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 1 – Window opens with expected title and correct initial count.
         */
        @Test
        public void step01_windowTitleIsCorrect() {
                assertThat(mainFrame.getTitle())
                                .isEqualTo("Inventory Manager - GUI Test POC");

                // Status and count labels must be present
                JLabelOperator statusLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("statusLabel"));
                JLabelOperator countLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("countLabel"));

                assertThat(statusLabel.getText()).isEqualTo("● Online");
                assertThat(countLabel.getText()).isEqualTo("Total Items: 3");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 2: Initial table data
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 2 – Table loaded with correct seed data (all cells).
         */
        @Test
        public void step02_tableInitialDataIsCorrect() {
                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));

                assertThat(table.getRowCount()).isEqualTo(3);

                // Row 0
                assertThat(table.getValueAt(0, 0)).hasToString("101");
                assertThat(table.getValueAt(0, 1)).hasToString("MacBook Pro");
                assertThat(table.getValueAt(0, 2)).hasToString("Electronics");
                assertThat(table.getValueAt(0, 3)).hasToString("1999.99");

                // Row 1
                assertThat(table.getValueAt(1, 0)).hasToString("102");
                assertThat(table.getValueAt(1, 1)).hasToString("Logitech Mouse");
                assertThat(table.getValueAt(1, 2)).hasToString("Peripherals");
                assertThat(table.getValueAt(1, 3)).hasToString("49.99");

                // Row 2
                assertThat(table.getValueAt(2, 0)).hasToString("103");
                assertThat(table.getValueAt(2, 1)).hasToString("Dell Monitor");
                assertThat(table.getValueAt(2, 2)).hasToString("Electronics");
                assertThat(table.getValueAt(2, 3)).hasToString("349.00");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 3: Navigate to form, verify empty state
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 3 – "Add Product" button navigates to empty form.
         */
        @Test
        public void step03_navigateToFormShowsEmptyFields() {
                navFormBtn.push();

                JTextFieldOperator nameField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("productNameInput"));
                JTextFieldOperator priceField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("priceInput"));
                JComboBoxOperator comboCat = new JComboBoxOperator(mainFrame,
                                new NameComponentChooser("categoryComboBox"));
                JLabelOperator idLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("productIdInput"));

                assertThat(nameField.getText()).isEmpty();
                assertThat(priceField.getText()).isEmpty();
                assertThat(comboCat.getSelectedItem()).hasToString("Electronics");
                assertThat(idLabel.getText()).isEqualTo("(auto-generated)");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 4: Validation – blank name
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 4 – Blank name triggers inline validation; no dialog shown.
         */
        @Test
        public void step04_blankNameShowsValidationError() {
                navFormBtn.push();
                JButtonOperator saveBtn = new JButtonOperator(mainFrame,
                                new NameComponentChooser("saveProductButton"));
                saveBtn.push();

                JLabelOperator validationLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("validationLabel"));
                assertThat(validationLabel.getText()).isEqualTo("[!] Product name is required.");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 5: Validation – blank price
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 5 – Name filled but price blank triggers price validation.
         */
        @Test
        public void step05_blankPriceShowsValidationError() {
                navFormBtn.push();

                JTextFieldOperator nameField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("productNameInput"));
                nameField.clearText();
                nameField.typeText("Test Product");

                JButtonOperator saveBtn = new JButtonOperator(mainFrame,
                                new NameComponentChooser("saveProductButton"));
                saveBtn.push();

                JLabelOperator validationLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("validationLabel"));
                assertThat(validationLabel.getText()).isEqualTo("[!] Price is required.");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 6: Validation – bad price format
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 6 – Non-numeric price shows format error.
         */
        @Test
        public void step06_invalidPriceShowsFormatError() {
                navFormBtn.push();

                fillFormFields("A Product", "Electronics", "abc");

                JButtonOperator saveBtn = new JButtonOperator(mainFrame,
                                new NameComponentChooser("saveProductButton"));
                saveBtn.push();

                JLabelOperator validationLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("validationLabel"));
                assertThat(validationLabel.getText()).isEqualTo("[!] Price must be a positive number.");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 7: Add new product – happy path
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 7 – Full valid form submission adds row and shows confirmation.
         */
        @Test
        public void step07_addNewProductHappyPath() {
                navFormBtn.push();
                fillFormFields("Ergonomic Chair", "Furniture", "299.50");

                JButtonOperator saveBtn = new JButtonOperator(mainFrame,
                                new NameComponentChooser("saveProductButton"));
                saveBtn.push();

                // Handle the JOptionPane dialog
                JDialogOperator dialog = new JDialogOperator(mainFrame);
                JButtonOperator okBtn = new JButtonOperator(dialog, "OK");
                okBtn.push();

                // Verify new row in table
                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));
                assertThat(table.getRowCount()).isEqualTo(4);
                assertThat(table.getValueAt(3, 0)).hasToString("104");
                assertThat(table.getValueAt(3, 1)).hasToString("Ergonomic Chair");
                assertThat(table.getValueAt(3, 2)).hasToString("Furniture");
                assertThat(table.getValueAt(3, 3)).hasToString("299.50");

                // Count label
                JLabelOperator countLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("countLabel"));
                assertThat(countLabel.getText()).isEqualTo("Total Items: 4");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 8: Auto-increment ID for second addition
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 8 – Second product receives ID 105.
         */
        @Test
        public void step08_autoIncrementIdForSecondProduct() {
                // Add ID 104
                addProductViaForm("First Product", "Office", "10.00");

                // Add ID 105
                navFormBtn.push();
                fillFormFields("Second Product", "Peripherals", "20.00");
                new JButtonOperator(mainFrame, new NameComponentChooser("saveProductButton")).push();
                new JButtonOperator(new JDialogOperator(mainFrame), "OK").push();

                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));
                assertThat(table.getRowCount()).isEqualTo(5);
                assertThat(table.getValueAt(4, 0)).hasToString("105");
                assertThat(table.getValueAt(4, 1)).hasToString("Second Product");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 9: Edit an existing row
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 9 – Select row, click Edit, modify, save; row updated in table.
         */
        @Test
        public void step09_editExistingRow() {
                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));

                // Select row 1 (Logitech Mouse)
                table.selectCell(1, 1);
                editBtn.push();

                // Form should be pre-filled
                JTextFieldOperator nameField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("productNameInput"));
                JTextFieldOperator priceField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("priceInput"));
                JLabelOperator idLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("productIdInput"));

                assertThat(nameField.getText()).isEqualTo("Logitech Mouse");
                assertThat(priceField.getText()).isEqualTo("49.99");
                assertThat(idLabel.getText()).contains("editing");

                // Update name
                nameField.clearText();
                nameField.typeText("Logitech MX Master 3");

                // Submit
                new JButtonOperator(mainFrame, new NameComponentChooser("saveProductButton")).push();
                new JButtonOperator(new JDialogOperator(mainFrame), "OK").push();

                // Verify in-place update
                assertThat(table.getRowCount()).isEqualTo(3); // no new row
                assertThat(table.getValueAt(1, 1)).hasToString("Logitech MX Master 3");
                assertThat(table.getValueAt(1, 3)).hasToString("49.99"); // price unchanged
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 10: Delete a row (confirmed)
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 10 – Select row, click Delete, confirm YES; row removed, count updated.
         */
        @Test
        public void step10_deleteRowConfirmed() {
                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));

                table.selectCell(0, 0); // Select MacBook Pro
                deleteBtn.push();

                // Confirm dialog – click Yes
                JDialogOperator confirmDialog = new JDialogOperator(mainFrame);
                new JButtonOperator(confirmDialog, "Yes").push();

                assertThat(table.getRowCount()).isEqualTo(2);

                // Ensure ID 101 no longer present
                for (int r = 0; r < table.getRowCount(); r++) {
                        assertThat(table.getValueAt(r, 0).toString()).isNotEqualTo("101");
                }

                JLabelOperator countLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("countLabel"));
                assertThat(countLabel.getText()).isEqualTo("Total Items: 2");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 11: Delete cancelled (No)
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 11 – Delete dialog cancelled; data unchanged.
         */
        @Test
        public void step11_deleteCancelledKeepsDataIntact() {
                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));
                table.selectCell(0, 0);
                deleteBtn.push();

                JDialogOperator confirmDialog = new JDialogOperator(mainFrame);
                new JButtonOperator(confirmDialog, "No").push();

                assertThat(table.getRowCount()).isEqualTo(3);
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 12: Delete with no row selected – warning dialog
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 12 – Delete without selection shows a warning dialog.
         */
        @Test
        public void step12_deleteWithNoSelectionShowsWarning() {
                deleteBtn.push();

                JDialogOperator warningDialog = new JDialogOperator(mainFrame);
                // Dialog must be visible
                assertThat(warningDialog.isVisible()).isTrue();

                // Dismiss
                new JButtonOperator(warningDialog, "OK").push();

                // Table unchanged
                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));
                assertThat(table.getRowCount()).isEqualTo(3);
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 13: Search / filter by category
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 13 – Navigate to search, filter by "Electronics", verify 2 results.
         */
        @Test
        public void step13_searchByCategoryFiltersResults() {
                navSearchBtn.push();

                JTextFieldOperator searchField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("searchInput"));
                searchField.typeText("Electronics");

                JTableOperator resultTable = new JTableOperator(mainFrame,
                                new NameComponentChooser("searchResultTable"));

                // Wait a moment for the live filter to kick in
                try {
                        Thread.sleep(300);
                } catch (InterruptedException ignored) {
                }

                assertThat(resultTable.getRowCount()).isEqualTo(2);
                assertThat(resultTable.getValueAt(0, 2)).hasToString("Electronics");
                assertThat(resultTable.getValueAt(1, 2)).hasToString("Electronics");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 14: Search by partial product name
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 14 – Partial name "Dell" returns 1 result.
         */
        @Test
        public void step14_searchByPartialNameReturnsSingleResult() {
                navSearchBtn.push();

                JTextFieldOperator searchField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("searchInput"));
                searchField.typeText("Dell");

                try {
                        Thread.sleep(300);
                } catch (InterruptedException ignored) {
                }

                JTableOperator resultTable = new JTableOperator(mainFrame,
                                new NameComponentChooser("searchResultTable"));
                assertThat(resultTable.getRowCount()).isEqualTo(1);
                assertThat(resultTable.getValueAt(0, 1)).hasToString("Dell Monitor");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 15: Clear search restores all rows
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 15 – "Clear" button resets filter; all rows visible again.
         */
        @Test
        public void step15_clearSearchRestoresAllRows() {
                navSearchBtn.push();

                JTextFieldOperator searchField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("searchInput"));
                searchField.typeText("Dell");

                try {
                        Thread.sleep(200);
                } catch (InterruptedException ignored) {
                }

                JButtonOperator clearBtn = new JButtonOperator(mainFrame,
                                new NameComponentChooser("clearSearchButton"));
                clearBtn.push();

                try {
                        Thread.sleep(200);
                } catch (InterruptedException ignored) {
                }

                JTableOperator resultTable = new JTableOperator(mainFrame,
                                new NameComponentChooser("searchResultTable"));
                assertThat(resultTable.getRowCount()).isEqualTo(3);
                assertThat(searchField.getText()).isEmpty();
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 16: Category combo-box contents
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 16 – Combo-box contains exactly the expected 4 categories.
         */
        @Test
        public void step16_categoryComboContainsExpectedItems() {
                navFormBtn.push();

                JComboBoxOperator combo = new JComboBoxOperator(mainFrame,
                                new NameComponentChooser("categoryComboBox"));

                assertThat(combo.getItemCount()).isEqualTo(4);

                String[] expected = { "Electronics", "Peripherals", "Office", "Furniture" };
                for (int i = 0; i < expected.length; i++) {
                        assertThat(combo.getItemAt(i)).hasToString(expected[i]);
                }
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 17: Status bar reflects last operation
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 17 – After adding a product, status bar reflects the operation.
         */
        @Test
        public void step17_statusBarReflectsLastOperation() {
                addProductViaForm("Wireless Mouse", "Peripherals", "39.99");

                JLabelOperator statusBar = new JLabelOperator(mainFrame,
                                new NameComponentChooser("statusBar"));
                assertThat(statusBar.getText())
                                .contains("104")
                                .contains("added successfully");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 18: Table not directly editable
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 18 – Table model reports cells as non-editable.
         */
        @Test
        public void step18_tableIsNotDirectlyEditable() {
                JTableOperator table = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));

                // Check model-level editability for all cells in row 0
                for (int col = 0; col < 4; col++) {
                        assertThat(table.getModel().isCellEditable(0, col))
                                        .as("Cell (0, %d) should not be editable", col)
                                        .isFalse();
                }
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Step 19: End-to-end – add → filter → edit → delete
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * STEP 19 – Full end-to-end flow combining multiple operations in sequence.
         */
        @Test
        public void step19_endToEndAddFilterEditDelete() {
                // 1. Add product
                addProductViaForm("Enterprise Switch", "Electronics", "1200.00");

                // 2. Search for it
                navSearchBtn.push();
                JTextFieldOperator searchField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("searchInput"));
                searchField.typeText("Enterprise");
                try {
                        Thread.sleep(300);
                } catch (InterruptedException ignored) {
                }

                JTableOperator searchTable = new JTableOperator(mainFrame,
                                new NameComponentChooser("searchResultTable"));
                assertThat(searchTable.getRowCount()).isEqualTo(1);
                assertThat(searchTable.getValueAt(0, 1)).hasToString("Enterprise Switch");

                // 3. Clear and return to main table
                new JButtonOperator(mainFrame, new NameComponentChooser("clearSearchButton")).push();
                navViewBtn.push();

                JTableOperator mainTable = new JTableOperator(mainFrame,
                                new NameComponentChooser("inventoryTable"));

                // 4. Edit last row
                mainTable.selectCell(3, 1);
                editBtn.push();

                JTextFieldOperator nameField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("productNameInput"));
                assertThat(nameField.getText()).isEqualTo("Enterprise Switch");

                nameField.clearText();
                nameField.typeText("Enterprise 48-Port Switch");

                new JButtonOperator(mainFrame, new NameComponentChooser("saveProductButton")).push();
                new JButtonOperator(new JDialogOperator(mainFrame), "OK").push();

                assertThat(mainTable.getValueAt(3, 1)).hasToString("Enterprise 48-Port Switch");

                // 5. Delete it
                mainTable.selectCell(3, 0);
                deleteBtn.push();
                new JButtonOperator(new JDialogOperator(mainFrame), "Yes").push();

                assertThat(mainTable.getRowCount()).isEqualTo(3);

                JLabelOperator countLabel = new JLabelOperator(mainFrame,
                                new NameComponentChooser("countLabel"));
                assertThat(countLabel.getText()).isEqualTo("Total Items: 3");
        }

        // ─────────────────────────────────────────────────────────────────────────
        // Private helpers
        // ─────────────────────────────────────────────────────────────────────────

        /**
         * Fill the Add/Edit form fields. Assumes the form card is already showing.
         */
        private void fillFormFields(String name, String category, String price) {
                JTextFieldOperator nameField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("productNameInput"));
                nameField.clearText();
                nameField.typeText(name);

                JComboBoxOperator combo = new JComboBoxOperator(mainFrame,
                                new NameComponentChooser("categoryComboBox"));
                combo.selectItem(category);

                JTextFieldOperator priceField = new JTextFieldOperator(mainFrame,
                                new NameComponentChooser("priceInput"));
                priceField.clearText();
                priceField.typeText(price);
        }

        /**
         * Navigate to the form, fill fields, click save, and dismiss the success
         * dialog.
         */
        private void addProductViaForm(String name, String category, String price) {
                navFormBtn.push();
                fillFormFields(name, category, price);
                new JButtonOperator(mainFrame, new NameComponentChooser("saveProductButton")).push();
                new JButtonOperator(new JDialogOperator(mainFrame), "OK").push();
        }
}
