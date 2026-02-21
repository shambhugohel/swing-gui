package com.swingd.assertj;

import com.swingd.App;
import org.assertj.swing.data.TableCell;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.*;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AssertJ-Swing test suite for the Inventory Manager GUI.
 * Run with: {@code mvn test -pl . -Dtest=AssertJSwingInventoryTest}
 */
@RunWith(GUITestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING) // tests execute in alphabetical order
public class AssertJSwingInventoryTest extends AssertJSwingJUnitTestCase {

    private FrameFixture window;

    // ── Setup / Teardown ──────────────────────────────────────────────────────

    @Override
    protected void onSetUp() {
        // Create the App on the EDT via GuiActionRunner (thread-safe)
        App frame = GuiActionRunner.execute(App::new);

        // Wrap it in AssertJ-Swing's FrameFixture
        window = new FrameFixture(robot(), frame);
        window.show(); // makes the frame visible and gives focus
    }

    @Override
    protected void onTearDown() {
        if (window != null) {
            window.cleanUp();
            window = null;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 1: Verify application title and window visibility
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 1 – Window opens with correct title.
     * Demonstrates: window title assertion, component visibility.
     */
    @Test
    public void step01_windowOpensWithCorrectTitle() {
        // Assert the JFrame title text
        window.requireTitle("Inventory Manager - GUI Test POC");

        // Assert the navigation bar is visible
        window.panel("navigationBar").requireVisible();

        // Assert sidebar components are visible
        window.label("statusLabel").requireVisible();
        window.label("countLabel").requireVisible();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 2: Verify pre-loaded table data (seed data assertions)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 2 – Table contains correct initial seed data.
     * Demonstrates: JTable cell-by-cell data assertion.
     */
    @Test
    public void step02_tableContainsInitialSeedData() {
        // The default card is the table view; confirm it is present
        JTableFixture table = window.table("inventoryTable");
        table.requireVisible();

        // Verify row count
        assertThat(table.rowCount()).isEqualTo(3);

        // Verify each row's data
        table.requireContents(new String[][] {
                { "101", "MacBook Pro", "Electronics", "1999.99" },
                { "102", "Logitech Mouse", "Peripherals", "49.99" },
                { "103", "Dell Monitor", "Electronics", "349.00" }
        });

        // Verify individual cells by position
        assertThat(table.valueAt(TableCell.row(0).column(1))).isEqualTo("MacBook Pro");
        assertThat(table.valueAt(TableCell.row(1).column(2))).isEqualTo("Peripherals");
        assertThat(table.valueAt(TableCell.row(2).column(3))).isEqualTo("349.00");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 3: Verify sidebar statistics match data
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 3 – Sidebar labels show correct values.
     * Demonstrates: label text assertion, status checks.
     */
    @Test
    public void step03_sidebarShowsCorrectStatistics() {
        window.label("statusLabel").requireText("● Online");
        window.label("countLabel").requireText("Total Items: 3");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 4: Navigate to the form view
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 4 – Clicking "Add Product" nav button shows the form.
     * Demonstrates: button click, card navigation, form field visibility.
     */
    @Test
    public void step04_navigationToFormViaNominalButton() {
        window.button("navFormButton").click();

        // The form panel should now be visible
        window.panel("entryFormPanel").requireVisible();

        // Form fields must be empty and ready
        window.textBox("productNameInput").requireEmpty();
        window.textBox("priceInput").requireEmpty();

        // Combo should default to first item
        window.comboBox("categoryComboBox").requireSelection("Electronics");

        // ID label shows placeholder
        window.label("productIdInput").requireText("(auto-generated)");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 5: Validation – save blank form shows error
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 5 – Submitting blank form triggers inline validation message.
     * Demonstrates: validation label assertion, dialog NOT shown on error.
     */
    @Test
    public void step05_saveBlankFormShowsValidationError() {
        window.button("navFormButton").click();
        window.button("saveProductButton").click();

        // Validation label must display the error text (no dialog pops up)
        window.label("validationLabel")
                .requireText("[!] Product name is required.");

        // Table should still have 3 rows (nothing was added)
        window.button("navViewButton").click();
        assertThat(window.table("inventoryTable").rowCount()).isEqualTo(3);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 6: Validation – save without price shows error
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 6 – Name provided but price empty triggers price validation.
     * Demonstrates: sequential field entry and partial validation.
     */
    @Test
    public void step06_saveMissingPriceShowsValidationError() {
        window.button("navFormButton").click();
        window.textBox("productNameInput").enterText("Test Product");
        // leave priceInput blank
        window.button("saveProductButton").click();

        window.label("validationLabel").requireText("[!] Price is required.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 7: Validation – invalid price (negative) shows error
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 7 – Non-numeric price triggers number-format error.
     * Demonstrates: text entry, error text assertion.
     */
    @Test
    public void step07_saveInvalidPriceShowsValidationError() {
        window.button("navFormButton").click();
        window.textBox("productNameInput").enterText("Test Product");
        window.textBox("priceInput").enterText("not-a-number");
        window.button("saveProductButton").click();

        window.label("validationLabel")
                .requireText("[!] Price must be a positive number.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 8: Successfully add a new product end-to-end
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 8 – Add a new product, confirm dialog, verify table row added.
     * Demonstrates: full happy-path form submission, dialog dismissal,
     * table row-count increment, and data assertion.
     */
    @Test
    public void step08_addNewProductHappyPath() {
        window.button("navFormButton").click();

        window.textBox("productNameInput").enterText("Ergonomic Chair");
        window.comboBox("categoryComboBox").selectItem("Furniture");
        window.textBox("priceInput").enterText("299.50");

        window.button("saveProductButton").click();

        // Dismiss the confirmation dialog – just click OK (multi-line message
        // strings are unreliable with JOptionPane's internal label splitting)
        window.optionPane().okButton().click();

        // Now on table view – verify row was added
        JTableFixture table = window.table("inventoryTable");
        assertThat(table.rowCount()).isEqualTo(4);

        // Verify the new row's data
        assertThat(table.valueAt(TableCell.row(3).column(0))).isEqualTo("104");
        assertThat(table.valueAt(TableCell.row(3).column(1))).isEqualTo("Ergonomic Chair");
        assertThat(table.valueAt(TableCell.row(3).column(2))).isEqualTo("Furniture");
        assertThat(table.valueAt(TableCell.row(3).column(3))).isEqualTo("299.50");

        // Count label updated
        window.label("countLabel").requireText("Total Items: 4");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 9: Add a second product – auto-incrementing ID
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 9 – Second product gets ID 105 (auto-increment).
     * Demonstrates: sequential action chaining and ID verification.
     */
    @Test
    public void step09_secondProductGetsAutoIncrementedId() {
        // Add product #104 first
        addProduct("Ergonomic Chair", "Furniture", "299.50");
        window.optionPane().okButton().click();

        // Add product #105
        window.button("navFormButton").click();
        window.textBox("productNameInput").enterText("Standing Desk");
        window.comboBox("categoryComboBox").selectItem("Furniture");
        window.textBox("priceInput").enterText("549.00");
        window.button("saveProductButton").click();

        window.optionPane().okButton().click();

        JTableFixture table = window.table("inventoryTable");
        assertThat(table.rowCount()).isEqualTo(5);
        assertThat(table.valueAt(TableCell.row(4).column(0))).isEqualTo("105");
        assertThat(table.valueAt(TableCell.row(4).column(1))).isEqualTo("Standing Desk");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 10: Edit an existing row
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 10 – Select a row, click Edit, update the name, confirm update.
     * Demonstrates: row selection, edit mode detection via label text,
     * in-place update assertion, no duplicate rows.
     */
    @Test
    public void step10_editExistingRow() {
        // Select row index 1 (Logitech Mouse)
        window.table("inventoryTable").selectRows(1);
        window.button("editButton").click();

        // Form should be in edit mode
        window.panel("entryFormPanel").requireVisible();
        assertThat(window.label("productIdInput").text()).contains("editing");

        // Field pre-filled with existing data
        window.textBox("productNameInput").requireText("Logitech Mouse");
        window.textBox("priceInput").requireText("49.99");
        window.comboBox("categoryComboBox").requireSelection("Peripherals");

        // Clear name and type updated value
        window.textBox("productNameInput").deleteText().enterText("Logitech MX Master 3");

        window.button("saveProductButton").click();

        // Dismiss the update dialog
        window.optionPane().okButton().click();

        // Verify in table – row count unchanged
        JTableFixture table = window.table("inventoryTable");
        assertThat(table.rowCount()).isEqualTo(3);
        assertThat(table.valueAt(TableCell.row(1).column(1))).isEqualTo("Logitech MX Master 3");
        assertThat(table.valueAt(TableCell.row(1).column(3))).isEqualTo("49.99"); // price unchanged
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 11: Delete a row with confirmation
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 11 – Select a row, click Delete, confirm, verify row removed.
     * Demonstrates: confirmation dialog (YES), count label update.
     */
    @Test
    public void step11_deleteRowWithConfirmation() {
        // Select row 0 (MacBook Pro, ID 101)
        window.table("inventoryTable").selectRows(0);
        window.button("deleteButton").click();

        // Confirm deletion
        window.optionPane().yesButton().click();

        JTableFixture table = window.table("inventoryTable");
        assertThat(table.rowCount()).isEqualTo(2);

        // MacBook Pro row must be gone
        for (int row = 0; row < table.rowCount(); row++) {
            assertThat(table.valueAt(TableCell.row(row).column(0))).isNotEqualTo("101");
        }

        window.label("countLabel").requireText("Total Items: 2");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 12: Cancel a delete (choose No in dialog)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 12 – User cancels delete; table must remain unchanged.
     * Demonstrates: confirmation dialog (NO) and data-unchanged assertion.
     */
    @Test
    public void step12_cancelDeleteKeepsDataIntact() {
        window.table("inventoryTable").selectRows(0);
        window.button("deleteButton").click();

        // Click NO
        window.optionPane().noButton().click();

        // Table still has 3 rows
        assertThat(window.table("inventoryTable").rowCount()).isEqualTo(3);
        window.label("countLabel").requireText("Total Items: 3");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 13: Delete with no row selected shows warning
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 13 – Delete without selection shows a warning dialog.
     * Demonstrates: error/warning dialog assertion.
     */
    @Test
    public void step13_deleteWithNoSelectionShowsWarning() {
        window.button("deleteButton").click();

        window.optionPane()
                .requireMessage("Please select a row in the table first.")
                .okButton().click();

        // Table unchanged
        assertThat(window.table("inventoryTable").rowCount()).isEqualTo(3);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 14: Navigate to Search view and filter results
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 14 – Navigate to search, type "Electronics", verify filtered results.
     * Demonstrates: text entry into search field, row-filter assertion.
     */
    @Test
    public void step14_searchFilterByCategory() {
        window.button("navSearchButton").click();
        window.panel("searchCard").requireVisible();

        window.textBox("searchInput").enterText("Electronics");

        // After filter, the search result table should show 2 rows (both Electronics)
        JTableFixture resultTable = window.table("searchResultTable");
        assertThat(resultTable.rowCount()).isEqualTo(2);

        // Both visible rows should have "Electronics" in column 2
        assertThat(resultTable.valueAt(TableCell.row(0).column(2))).isEqualTo("Electronics");
        assertThat(resultTable.valueAt(TableCell.row(1).column(2))).isEqualTo("Electronics");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 15: Search by product name (partial match)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 15 – Search by partial product name "Mac" returns 1 result.
     * Demonstrates: partial/regex filter, single row assertion.
     */
    @Test
    public void step15_searchByPartialProductName() {
        window.button("navSearchButton").click();
        window.textBox("searchInput").enterText("Mac");

        JTableFixture resultTable = window.table("searchResultTable");
        assertThat(resultTable.rowCount()).isEqualTo(1);
        assertThat(resultTable.valueAt(TableCell.row(0).column(1))).isEqualTo("MacBook Pro");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 16: Clear search restores all rows
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 16 – Click "Clear" resets filter; all rows re-appear.
     * Demonstrates: button click to reset state, full-data assertion.
     */
    @Test
    public void step16_clearSearchRestoresAllRows() {
        window.button("navSearchButton").click();
        window.textBox("searchInput").enterText("Mac");

        // Only 1 row visible
        assertThat(window.table("searchResultTable").rowCount()).isEqualTo(1);

        // Clear
        window.button("clearSearchButton").click();

        // All 3 rows back
        assertThat(window.table("searchResultTable").rowCount()).isEqualTo(3);
        window.textBox("searchInput").requireEmpty();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 17: Category drop-down shows all expected options
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 17 – Verify combo-box contains exact list of categories.
     * Demonstrates: combo-box contents assertion.
     */
    @Test
    public void step17_categoryComboContainsExpectedOptions() {
        window.button("navFormButton").click();
        window.comboBox("categoryComboBox").requireItemCount(4);
        window.comboBox("categoryComboBox").requireVisible();

        String[] items = window.comboBox("categoryComboBox").contents();
        assertThat(items).containsExactly("Electronics", "Peripherals", "Office", "Furniture");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 18: Status bar updated after add
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 18 – Status bar text reflects last operation outcome.
     * Demonstrates: bottom-bar label content assertion, end-to-end operation.
     */
    @Test
    public void step18_statusBarUpdatedAfterAddProduct() {
        addProduct("Wireless Keyboard", "Peripherals", "79.99");
        window.optionPane().okButton().click();

        JLabelFixture bar = window.label("statusBar");
        assertThat(bar.text()).contains("104").contains("added successfully");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 19: Table is read-only – cell not editable via double-click on cell
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 19 – Table cells must not be directly editable (isCellEditable = false).
     * Demonstrates: model-level behaviour assertion through AssertJ.
     */
    @Test
    public void step19_tableCellsAreNotDirectlyEditable() {
        JTableFixture table = window.table("inventoryTable");
        // AssertJ-Swing's cell-editor check: click the cell and assert no editor
        // appears
        // We verify via the model flag exposed by requireNotEditable
        table.requireNotEditable(TableCell.row(0).column(0));
        table.requireNotEditable(TableCell.row(0).column(1));
        table.requireNotEditable(TableCell.row(1).column(2));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 20: Full end-to-end scenario – add, search, edit, delete
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * STEP 20 – End-to-end scenario that combines add → search → edit → delete.
     * Demonstrates: realistic multi-step test that mirrors a human tester's script.
     */
    @Test
    public void step20_endToEndAddSearchEditDelete() {
        // 1. Add a product
        addProduct("Test Laptop", "Electronics", "899.00");
        window.optionPane().okButton().click();

        // 2. Search for it
        window.button("navSearchButton").click();
        window.textBox("searchInput").enterText("Test Laptop");
        assertThat(window.table("searchResultTable").rowCount()).isEqualTo(1);

        // 3. Clear search and go back to table
        window.button("clearSearchButton").click();
        window.button("navViewButton").click();

        // 4. Edit the new row (last row = index 3)
        window.table("inventoryTable").selectRows(3);
        window.button("editButton").click();
        window.textBox("productNameInput").deleteText().enterText("Test Laptop v2");
        window.textBox("priceInput").deleteText().enterText("959.00");
        window.button("saveProductButton").click();
        window.optionPane().okButton().click();

        assertThat(window.table("inventoryTable").valueAt(TableCell.row(3).column(1)))
                .isEqualTo("Test Laptop v2");
        assertThat(window.table("inventoryTable").valueAt(TableCell.row(3).column(3)))
                .isEqualTo("959.00");

        // 5. Delete it
        window.table("inventoryTable").selectRows(3);
        window.button("deleteButton").click();
        window.optionPane().yesButton().click();

        // Back to original 3 rows
        assertThat(window.table("inventoryTable").rowCount()).isEqualTo(3);
        window.label("countLabel").requireText("Total Items: 3");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helper
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Helper – navigate to form, fill all fields, click save.
     * Does NOT dismiss the resulting option pane.
     */
    private void addProduct(String name, String category, String price) {
        window.button("navFormButton").click();
        window.textBox("productNameInput").enterText(name);
        window.comboBox("categoryComboBox").selectItem(category);
        window.textBox("priceInput").enterText(price);
        window.button("saveProductButton").click();
    }
}
