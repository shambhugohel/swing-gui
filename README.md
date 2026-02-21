# Swing GUI Test POC – Tool Evaluation

**Java Swing** demo application and matching test suites
that allow to compare GUI test tooling side-by-side before committing
to one for live legacy systems.

---

## 📐 Application Overview

The demo is an **Inventory Manager** – a realistic, multi-screen Swing app:

| Screen | Card Key | What It Tests |
|---|---|---|
| **Table View** | `VIEW_TABLE` | Data display, selection, sorting |
| **Add / Edit Form** | `ADD_FORM` | Input fields, validation, save / update |
| **Search View** | `SEARCH_VIEW` | Live text filter, clear |

### Named Components (test handles)

| Name | Component | Purpose |
|---|---|---|
| `navigationBar` | JPanel | Top nav strip |
| `navViewButton` | JButton | Switch to table view |
| `navFormButton` | JButton | Switch to add/edit form |
| `navSearchButton` | JButton | Switch to search screen |
| `inventoryTable` | JTable | Product list |
| `productIdInput` | JLabel | Auto-generated / editing ID |
| `productNameInput` | JTextField | Product name |
| `categoryComboBox` | JComboBox | Category selector |
| `priceInput` | JTextField | Price (£) |
| `saveProductButton` | JButton | Save / update product |
| `deleteButton` | JButton | Delete selected row |
| `editButton` | JButton | Load selected row into form |
| `searchInput` | JTextField | Filter text |
| `searchButton` | JButton | Trigger filter |
| `clearSearchButton` | JButton | Clear filter |
| `statusLabel` | JLabel | "● Online" system status |
| `countLabel` | JLabel | Total item count |
| `statusBar` | JLabel | Bottom operation log |
| `validationLabel` | JLabel | Inline form errors |
| `searchResultTable` | JTable | Filtered view (same model) |

---

## 🧪 Test Suites

### 1. AssertJ-Swing (`src/test/java/com/swingd/assertj/`)

| Step | Test Method | What It Covers |
|---|---|---|
| 01 | `step01_windowOpensWithCorrectTitle` | Window title, nav/sidebar visible |
| 02 | `step02_tableContainsInitialSeedData` | Cell-by-cell data assertion on all 3 rows |
| 03 | `step03_sidebarShowsCorrectStatistics` | Label text assertions |
| 04 | `step04_navigationToFormViaNominalButton` | Card switch, empty form state |
| 05 | `step05_saveBlankFormShowsValidationError` | Blank-name validation |
| 06 | `step06_saveMissingPriceShowsValidationError` | Blank-price validation |
| 07 | `step07_saveInvalidPriceShowsValidationError` | Non-numeric price validation |
| 08 | `step08_addNewProductHappyPath` | Full add flow + dialog dismiss + row assertion |
| 09 | `step09_secondProductGetsAutoIncrementedId` | ID auto-increment (104 → 105) |
| 10 | `step10_editExistingRow` | Select → Edit → Modify → Update in-place |
| 11 | `step11_deleteRowWithConfirmation` | Select → Delete → YES → row removed |
| 12 | `step12_cancelDeleteKeepsDataIntact` | Select → Delete → NO → data unchanged |
| 13 | `step13_deleteWithNoSelectionShowsWarning` | Warning dialog when no row selected |
| 14 | `step14_searchFilterByCategory` | Filter by "Electronics" → 2 rows |
| 15 | `step15_searchByPartialProductName` | Partial name "Mac" → 1 row |
| 16 | `step16_clearSearchRestoresAllRows` | Clear filter → all 3 rows |
| 17 | `step17_categoryComboContainsExpectedOptions` | Combo contents exact match |
| 18 | `step18_statusBarUpdatedAfterAdd` | Status bar text after add |
| 19 | `step19_tableCellsAreNotDirectlyEditable` | `requireNotEditable` assertion |
| 20 | `step20_endToEndAddSearchEditDelete` | Full realistic multi-step scenario |

**AssertJ-Swing API highlights used:**
```java
window.table("inventoryTable").requireContents(...)        // full grid assertion
window.table(...).valueAt(TableCell.row(0).column(1))      // single cell
window.label("countLabel").requireText("Total Items: 4")   // label text
window.optionPane().requireMessage(...).okButton().click()  // dialog handling
window.comboBox(...).requireItemCount(4)                   // combo count
window.table(...).requireNotEditable(TableCell.row(0).column(0))
```

---

### 2. Jemmy (`src/test/java/com/swingd/jemmy/`)

| Step | Test Method | What It Covers |
|---|---|---|
| 01 | `step01_windowTitleIsCorrect` | Frame title + label text |
| 02 | `step02_tableInitialDataIsCorrect` | All cells via `getValueAt()` |
| 03 | `step03_navigateToFormShowsEmptyFields` | Empty form state after nav |
| 04 | `step04_blankNameShowsValidationError` | Name-required validation |
| 05 | `step05_blankPriceShowsValidationError` | Price-required validation |
| 06 | `step06_invalidPriceShowsFormatError` | Non-numeric price |
| 07 | `step07_addNewProductHappyPath` | Full add with JDialogOperator |
| 08 | `step08_autoIncrementIdForSecondProduct` | ID 104 → 105 |
| 09 | `step09_editExistingRow` | Select → Edit → Modify → Update |
| 10 | `step10_deleteRowConfirmed` | Delete YES |
| 11 | `step11_deleteCancelledKeepsDataIntact` | Delete NO |
| 12 | `step12_deleteWithNoSelectionShowsWarning` | Warning dialog |
| 13 | `step13_searchByCategoryFiltersResults` | Category filter |
| 14 | `step14_searchByPartialNameReturnsSingleResult` | Partial name filter |
| 15 | `step15_clearSearchRestoresAllRows` | Clear filter |
| 16 | `step16_categoryComboContainsExpectedItems` | Combo contents |
| 17 | `step17_statusBarReflectsLastOperation` | Status bar text |
| 18 | `step18_tableIsNotDirectlyEditable` | Model-level edit flag |
| 19 | `step19_endToEndAddFilterEditDelete` | Full multi-step scenario |

**Jemmy API highlights used:**
```java
new JTableOperator(frame, new NameComponentChooser("inventoryTable"))
table.getValueAt(0, 1)                       // model-level cell read
table.selectCell(1, 0)                       // select row
new JDialogOperator(frame)                   // grab any open dialog
new JButtonOperator(dialog, "Yes").push()    // push by button text
new JComboBoxOperator(...).selectItem("Furniture")
new JTextFieldOperator(...).clearText().typeText(...)
```

---

## 🚀 Running the Tests

### Prerequisites
- Java 8+
- Maven 3.6+
- A display is required (not headless). On macOS, simply run from your terminal.

### Run all tests
```bash
mvn test
```

### Run only AssertJ-Swing tests
```bash
mvn test -Dtest="com.swingd.assertj.*"
```

### Run only Jemmy tests
```bash
mvn test -Dtest="com.swingd.jemmy.*"
```

### Run a single test method
```bash
mvn test -Dtest="AssertJSwingInventoryTest#step08_addNewProductHappyPath"
```

### Run the application (see the GUI)
```bash
mvn package -DskipTests
java -jar target/swing-gui-test-1.0-SNAPSHOT.jar
```

---

## ⚖️ Tool Comparison Summary

| Criterion | AssertJ-Swing | Jemmy |
|---|---|---|
| **API style** | Fluent / chained | Operator objects |
| **Component lookup** | Name, type, text matchers | Name (NameComponentChooser) or index |
| **Table assertions** | `requireContents`, `valueAt` | `getValueAt` (model-level) |
| **Dialog handling** | Automatic intercept (`optionPane()`) | `JDialogOperator`, explicit |
| **Validation errors** | `requireText` on label | `getText()` + AssertJ assertion |
| **EDT thread safety** | Built-in (`GuiActionRunner`, `robot`) | Requires `SwingUtilities.invokeAndWait` |
| **Test class setup** | Extend `AssertJSwingJUnitTestCase` | Plain JUnit `@Before / @After` |
| **Readability** | ★★★★★ | ★★★☆☆ |
| **Legacy compatibility** | ★★★★☆ | ★★★★★ (lower-level, more flexible) |
| **CI / headless support** | Needs `java.awt.headless=false` | Same |
| **Squish parity** | Medium (name-based) | High (same name-based lookup as Squish) |

### Recommendation for
- **AssertJ-Swing**: Preferred for new test authoring. Highly readable, fluent assertions,
  excellent JUnit 4/5 integration. Best for teams that value maintainability.
- **Jemmy**: More verbose but exposes lower-level control. Good when component hierarchy
  is complex or when replicating Squish-style scripts. Strong for legacy apps with
  complex custom components.
- **Squish** (next phase): Proprietary, cross-platform, scriptable in Python/JavaScript.
  Best evaluated after confirming the open-source tools meet functional coverage.

---

## 📁 Project Structure

```
swing-gui-test/
├── pom.xml
└── src/
    ├── main/java/com/swingd/
    │   └── App.java                          ← The demo Swing application
    └── test/java/com/swingd/
        ├── assertj/
        │   └── AssertJSwingInventoryTest.java ← 20 AssertJ-Swing step tests
        └── jemmy/
            └── JemmyInventoryTest.java        ← 19 Jemmy step tests
```
