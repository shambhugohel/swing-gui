import * as names from 'names.js';

function main() {
    startApplication("swing-gui-test-1.0-SNAPSHOT.jar");
    
    try {
        step01_windowOpensWithCorrectTitle();
        step02_tableContainsInitialSeedData();
        step03_sidebarShowsCorrectStatistics();
        step04_navigationToFormViaNominalButton();
        step05_saveBlankFormShowsValidationError();
        step06_saveMissingPriceShowsValidationError();
        step07_saveInvalidPriceShowsValidationError();
        step08_addNewProductHappyPath();
        step09_secondProductGetsAutoIncrementedId();
        step10_editExistingRow();
        step11_deleteRowWithConfirmation();
        step12_cancelDeleteKeepsDataIntact();
        step13_deleteWithNoSelectionShowsWarning();
        step14_searchFilterByCategory();
        step15_searchByPartialProductName();
        step16_clearSearchRestoresAllRows();
        step17_categoryComboContainsExpectedOptions();
        step18_statusBarUpdatedAfterAddProduct();
        step19_tableCellsAreNotDirectlyEditable();
        step20_endToEndAddSearchEditDelete();
    } catch (e) {
        test.fail("Execution stopped due to error: " + e);
    } finally {
        closeWindow(waitForObject(names.inventoryManagerGUITestPOCApp));
    }
}

// ─────────────────────────────────────────────────────────────────────────
// Step 1: Verify application title and window visibility
// ─────────────────────────────────────────────────────────────────────────
function step01_windowOpensWithCorrectTitle() {
    var app = waitForObject(names.inventoryManagerGUITestPOCApp);
    test.compare(app.getTitle(), "Inventory Manager - GUI Test POC");
    
    test.verify(waitForObject(names.inventoryManagerGUITestPOCNavigationBarJPanel).visible, "Navigation bar is visible");
    test.verify(waitForObject(names.statusLabelJLabel).visible, "Status label is visible");
    test.verify(waitForObject(names.countLabelJLabel).visible, "Count label is visible");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 2: Verify pre-loaded table data
// ─────────────────────────────────────────────────────────────────────────
function step02_tableContainsInitialSeedData() {
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    test.verify(table.visible, "Table is visible");
    test.compare(table.getRowCount(), 3, "Table has 3 rows");

    // FIX: Using .getValueAt() to read the visual table, not the background model
    test.compare(table.getValueAt(0, 1).toString(), "MacBook Pro");
    test.compare(table.getValueAt(1, 2).toString(), "Peripherals");
    test.compare(table.getValueAt(2, 3).toString(), "349.00");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 3: Verify sidebar statistics match data
// ─────────────────────────────────────────────────────────────────────────
function step03_sidebarShowsCorrectStatistics() {
    test.compare(waitForObject(names.statusLabelJLabel).text, "● Online");
    test.compare(waitForObject(names.countLabelJLabel).text, "Total Items: 3");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 4: Navigate to the form view
// ─────────────────────────────────────────────────────────────────────────
function step04_navigationToFormViaNominalButton() {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCAddProductJButton));
    
    test.verify(waitForObject(names.inventoryManagerGUITestPOCEntryFormPanelJPanel).visible, "Form panel visible");
    test.compare(waitForObject(names.inventoryManagerGUITestPOCProductNameInputJTextField).text, "", "Product Name is empty");
    test.compare(waitForObject(names.inventoryManagerGUITestPOCPriceInputJTextField).text, "", "Price is empty");
    
    var combo = waitForObject(names.inventoryManagerGUITestPOCCategoryComboBoxJComboBox);
    test.compare(combo.getSelectedItem().toString(), "Electronics", "Default category is Electronics");
    test.compare(waitForObject(names.productIdInputJLabel).text, "(auto-generated)");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 5: Validation – save blank form shows error
// ─────────────────────────────────────────────────────────────────────────
function step05_saveBlankFormShowsValidationError() {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSaveProductJButton));
    test.compare(waitForObject(names.validationLabelJLabel).text, "[!] Product name is required.");
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCViewTableJButton));
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    test.compare(table.getRowCount(), 3, "Table row count remains 3");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 6: Validation – save without price shows error
// ─────────────────────────────────────────────────────────────────────────
function step06_saveMissingPriceShowsValidationError() {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCAddProductJButton));
    type(waitForObject(names.inventoryManagerGUITestPOCProductNameInputJTextField), "Test Product");
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSaveProductJButton));
    
    test.compare(waitForObject(names.validationLabelJLabel).text, "[!] Price is required.");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 7: Validation – invalid price (negative) shows error
// ─────────────────────────────────────────────────────────────────────────
function step07_saveInvalidPriceShowsValidationError() {
    type(waitForObject(names.inventoryManagerGUITestPOCPriceInputJTextField), "not-a-number");
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSaveProductJButton));
    
    test.compare(waitForObject(names.validationLabelJLabel).text, "[!] Price must be a positive number.");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 8: Successfully add a new product end-to-end
// ─────────────────────────────────────────────────────────────────────────
function step08_addNewProductHappyPath() {
    var nameInput = waitForObject(names.inventoryManagerGUITestPOCProductNameInputJTextField);
    type(nameInput, "<Ctrl+A>");
    type(nameInput, "<Backspace>");
    
    var priceInput = waitForObject(names.inventoryManagerGUITestPOCPriceInputJTextField);
    type(priceInput, "<Ctrl+A>");
    type(priceInput, "<Backspace>");
    
    type(nameInput, "Ergonomic Chair");
    mouseClick(waitForObject(names.inventoryManagerGUITestPOCCategoryComboBoxJComboBox));
    mouseClick(waitForObjectItem(names.inventoryManagerGUITestPOCComboBoxListJList, "Furniture"));
    type(priceInput, "299.50");
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSaveProductJButton));
    clickButton(waitForObject(names.savedOKJButton)); 
    
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    test.compare(table.getRowCount(), 4, "Table now has 4 rows");
    
    test.compare(table.getValueAt(3, 0).toString(), "104");
    test.compare(table.getValueAt(3, 1).toString(), "Ergonomic Chair");
    test.compare(table.getValueAt(3, 2).toString(), "Furniture");
    test.compare(table.getValueAt(3, 3).toString(), "299.50");
    
    test.compare(waitForObject(names.countLabelJLabel).text, "Total Items: 4");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 9: Add a second product – auto-incrementing ID
// ─────────────────────────────────────────────────────────────────────────
function step09_secondProductGetsAutoIncrementedId() {
    helper_addProduct("Standing Desk", "Furniture", "549.00");
    clickButton(waitForObject(names.savedOKJButton));
    
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    test.compare(table.getRowCount(), 5);
    test.compare(table.getValueAt(4, 0).toString(), "105");
    test.compare(table.getValueAt(4, 1).toString(), "Standing Desk");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 10: Edit an existing row
// ─────────────────────────────────────────────────────────────────────────
function step10_editExistingRow() {
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    mouseClick(waitForObjectItem(names.inventoryManagerGUITestPOCInventoryTableJTable, "1/0"), 5, 5, 0, Button.Button1); 
    clickButton(waitForObject(names.inventoryManagerGUITestPOCEditRowJButton));
    
    test.verify(waitForObject(names.inventoryManagerGUITestPOCEntryFormPanelJPanel).visible, "Form is visible");
    test.verify(waitForObject(names.productIdInputJLabel).text.indexOf("editing") !== -1, "ID Label indicates editing");
    
    test.compare(waitForObject(names.inventoryManagerGUITestPOCProductNameInputJTextField).text, "Logitech Mouse");
    
    var nameInput = waitForObject(names.inventoryManagerGUITestPOCProductNameInputJTextField);
    type(nameInput, "<Ctrl+A>");
    type(nameInput, "<Backspace>");
    type(nameInput, "Logitech MX Master 3");
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSaveProductJButton));
    clickButton(waitForObject(names.updatedOKJButton));
    
    test.compare(table.getRowCount(), 5); 
    test.compare(table.getValueAt(1, 1).toString(), "Logitech MX Master 3");
    test.compare(table.getValueAt(1, 3).toString(), "49.99");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 11: Delete a row with confirmation
// ─────────────────────────────────────────────────────────────────────────
function step11_deleteRowWithConfirmation() {
    mouseClick(waitForObjectItem(names.inventoryManagerGUITestPOCInventoryTableJTable, "0/0"), 5, 5, 0, Button.Button1); 
    clickButton(waitForObject(names.inventoryManagerGUITestPOCDeleteRowJButton));
    clickButton(waitForObject(names.confirmDeleteYesJButton)); 
    
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    test.compare(table.getRowCount(), 4); 
    
    for (var i = 0; i < table.getRowCount(); i++) {
        test.verify(table.getValueAt(i, 0).toString() !== "101", "MacBook Pro is gone");
    }
    test.compare(waitForObject(names.countLabelJLabel).text, "Total Items: 4");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 12: Cancel a delete (choose No in dialog)
// ─────────────────────────────────────────────────────────────────────────
function step12_cancelDeleteKeepsDataIntact() {
    mouseClick(waitForObjectItem(names.inventoryManagerGUITestPOCInventoryTableJTable, "0/0"), 5, 5, 0, Button.Button1);
    clickButton(waitForObject(names.inventoryManagerGUITestPOCDeleteRowJButton));
    clickButton(waitForObject(names.confirmDeleteNoJButton)); 
    
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    test.compare(table.getRowCount(), 4);
}

// ─────────────────────────────────────────────────────────────────────────
// Step 13: Delete with no row selected shows warning
// ─────────────────────────────────────────────────────────────────────────
function step13_deleteWithNoSelectionShowsWarning() {
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    table.clearSelection(); 
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCDeleteRowJButton));
    
    var optionPane = waitForObject(names.noSelectionJDialog); 
    test.verify(optionPane.visible, "Warning dialog appeared");
    clickButton(waitForObject(names.noSelectionOKJButton));
    
    test.compare(table.getRowCount(), 4);
}

// ─────────────────────────────────────────────────────────────────────────
// Step 14: Navigate to Search view and filter results
// ─────────────────────────────────────────────────────────────────────────
function step14_searchFilterByCategory() {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSearchJButton));
    test.verify(waitForObject(names.searchCardJPanel).visible);
    
    type(waitForObject(names.inventoryManagerGUITestPOCSearchInputJTextField), "Electronics");
    clickButton(waitForObject(names.inventoryManagerGUITestPOCFilterJButton));
    
    snooze(1.0);
    
    var resultTable = findObject(names.searchResultTableJTable);
    test.compare(resultTable.getRowCount(), 1); 
    // FIX: Removed .getModel() to respect the search filter view
    test.compare(resultTable.getValueAt(0, 2).toString(), "Electronics");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 15: Search by product name (partial match)
// ─────────────────────────────────────────────────────────────────────────
function step15_searchByPartialProductName() {
    var searchInput = waitForObject(names.inventoryManagerGUITestPOCSearchInputJTextField);
    type(searchInput, "<Ctrl+A>");
    type(searchInput, "<Backspace>");
    type(searchInput, "Desk"); 
    clickButton(waitForObject(names.inventoryManagerGUITestPOCFilterJButton));
    
    snooze(1.0); 
    
    var resultTable = findObject(names.searchResultTableJTable);
    test.compare(resultTable.getRowCount(), 1);
    // FIX: Removed .getModel() to respect the search filter view
    test.compare(resultTable.getValueAt(0, 1).toString(), "Standing Desk");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 16: Clear search restores all rows
// ─────────────────────────────────────────────────────────────────────────
function step16_clearSearchRestoresAllRows() {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCClearJButton));
    snooze(0.5);
    
    var resultTable = findObject(names.searchResultTableJTable);
    test.compare(resultTable.getRowCount(), 4);
    test.compare(waitForObject(names.inventoryManagerGUITestPOCSearchInputJTextField).text, "");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 17: Category drop-down shows all expected options
// ─────────────────────────────────────────────────────────────────────────
function step17_categoryComboContainsExpectedOptions() {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCAddProductJButton));
    var combo = waitForObject(names.inventoryManagerGUITestPOCCategoryComboBoxJComboBox);
    
    test.verify(combo.visible);
    test.compare(combo.getItemCount(), 4);
    
    test.compare(combo.getItemAt(0).toString(), "Electronics");
    test.compare(combo.getItemAt(1).toString(), "Peripherals");
    test.compare(combo.getItemAt(2).toString(), "Office");
    test.compare(combo.getItemAt(3).toString(), "Furniture");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 18: Status bar updated after add
// ─────────────────────────────────────────────────────────────────────────
function step18_statusBarUpdatedAfterAddProduct() {
    helper_addProduct("Wireless Keyboard", "Peripherals", "79.99");
    clickButton(waitForObject(names.savedOKJButton));
    
    var statusBarText = waitForObject(names.statusBarJLabel).text;
    test.verify(statusBarText.indexOf("106") !== -1);
    test.verify(statusBarText.indexOf("added successfully") !== -1);
}

// ─────────────────────────────────────────────────────────────────────────
// Step 19: Table is read-only
// ─────────────────────────────────────────────────────────────────────────
function step19_tableCellsAreNotDirectlyEditable() {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCViewTableJButton));
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    test.verify(table.isCellEditable(0, 0) == false, "Cell 0,0 is not editable");
    test.verify(table.isCellEditable(0, 1) == false, "Cell 0,1 is not editable");
}

// ─────────────────────────────────────────────────────────────────────────
// Step 20: Full end-to-end scenario
// ─────────────────────────────────────────────────────────────────────────
function step20_endToEndAddSearchEditDelete() {
    helper_addProduct("Test Laptop", "Electronics", "899.00");
    clickButton(waitForObject(names.savedOKJButton));
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSearchJButton));
    type(waitForObject(names.inventoryManagerGUITestPOCSearchInputJTextField), "Test Laptop");
    clickButton(waitForObject(names.inventoryManagerGUITestPOCFilterJButton));
    
    snooze(1.0);
    
    test.compare(findObject(names.searchResultTableJTable).getRowCount(), 1);
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCClearJButton));
    clickButton(waitForObject(names.inventoryManagerGUITestPOCViewTableJButton));
    
    var table = waitForObject(names.inventoryManagerGUITestPOCInventoryTableJTable);
    var lastRow = table.getRowCount() - 1; 
    
    mouseClick(waitForObjectItem(names.inventoryManagerGUITestPOCInventoryTableJTable, lastRow + "/0"), 5, 5, 0, Button.Button1);
    clickButton(waitForObject(names.inventoryManagerGUITestPOCEditRowJButton));
    
    var nameInput = waitForObject(names.inventoryManagerGUITestPOCProductNameInputJTextField);
    type(nameInput, "<Ctrl+A>");
    type(nameInput, "<Backspace>");
    type(nameInput, "Test Laptop v2");
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSaveProductJButton));
    clickButton(waitForObject(names.updatedOKJButton));
    
    test.compare(table.getValueAt(lastRow, 1).toString(), "Test Laptop v2");
    
    mouseClick(waitForObjectItem(names.inventoryManagerGUITestPOCInventoryTableJTable, lastRow + "/0"), 5, 5, 0, Button.Button1);
    clickButton(waitForObject(names.inventoryManagerGUITestPOCDeleteRowJButton));
    clickButton(waitForObject(names.confirmDeleteYesJButton));
}

// ─────────────────────────────────────────────────────────────────────────
// Helper Function
// ─────────────────────────────────────────────────────────────────────────
function helper_addProduct(name, category, price) {
    clickButton(waitForObject(names.inventoryManagerGUITestPOCAddProductJButton));
    
    var nameInput = waitForObject(names.inventoryManagerGUITestPOCProductNameInputJTextField);
    type(nameInput, "<Ctrl+A>");
    type(nameInput, "<Backspace>");
    type(nameInput, name);
    
    mouseClick(waitForObject(names.inventoryManagerGUITestPOCCategoryComboBoxJComboBox));
    mouseClick(waitForObjectItem(names.inventoryManagerGUITestPOCComboBoxListJList, category));
    
    var priceInput = waitForObject(names.inventoryManagerGUITestPOCPriceInputJTextField);
    type(priceInput, "<Ctrl+A>");
    type(priceInput, "<Backspace>");
    type(priceInput, price);
    
    clickButton(waitForObject(names.inventoryManagerGUITestPOCSaveProductJButton));
}