# Restaurant Ordering & Billing System

**“404 Not Found” · Group 4 · Object-Oriented Programming [BIC1224]**
*Order smarter. Bill faster.*

A Java Swing desktop application for **The Dining Hall** that manages menu items, customer orders, a FIFO kitchen queue, bills and receipts. It uses the colour scheme and typography of our presentation and needs **no external libraries**. It is plain Java SE 8+.

![Dashboard](screenshots/02-dashboard.png)

---

## 1. How to run

You need a **JDK, version 8 or newer**. Check it with `javac -version`.

> **First extract the zip** (right-click → *Extract All…*). The program cannot run from inside the zip.

| Option | Steps |
|---|---|
| **Easiest (Windows)** | Double-click **`Start (Windows).bat`**. It checks that Java is installed and tells you what to do if it isn't |
| **Easiest (macOS)** | Right-click **`Start (Mac).command`** → *Open* |
| **Any computer** | Double-click **`RestaurantSystem.jar`**, or run `java -jar RestaurantSystem.jar` in a terminal |
| **Windows (from source)** | Double-click **`run.bat`** |
| **macOS / Linux (from source)** | `./run.sh` |
| **IntelliJ IDEA** | *File → Open* → select the **`RestaurantOrderingBillingSystem` folder** (not a single file) → if asked, pick your JDK under *File → Project Structure → SDK* → choose **Restaurant System** in the run box at the top right → ▶ |
| **NetBeans** | *New Project → Java with Existing Sources* → add the `src` folder → run `restaurant.Main` |
| **VS Code** | Install the *Extension Pack for Java* → *File → Open Folder* → select the **`RestaurantOrderingBillingSystem` folder** → *Run and Debug* (Ctrl+Shift+D) → **Restaurant System** → ▶. Do not use the Code Runner ▷ button on a single file |
| **Eclipse** | *New Java Project* → untick *default location* → choose this folder → run `restaurant.Main` |

**Demo accounts** (you can also click the tiles on the sign-in page to fill them in):

| Role | Username | Password | Can do |
|---|---|---|---|
| Manager | `admin` | `admin123` | Everything |
| Staff | `staff` | `staff123` | Take orders and bill; menu and settings are read-only |

On the first run the program creates a `data/` folder containing a 26-item menu and one week of sample orders, so the dashboard has data to show. You can reset it any time with **Settings → Restore demo data**.

**If it won't start:**

| What happens | Fix |
|---|---|
| Nothing happens, or "Windows can't open this file" | Java isn't installed. Install the free **Temurin 21 LTS** JDK from <https://adoptium.net> (tick *Add to PATH*), then try again |
| The `.jar` opens in WinRAR / 7-Zip | That program has taken over `.jar` files. Use **`Start (Windows).bat`** instead, or right-click the jar → *Open with* → *Java(TM) Platform SE binary* |
| `run.bat` says *'javac' is not recognized* | You have Java but not the JDK (compiler). Install the Temurin **JDK**, or just use the `.jar` / `Start` file, which only need Java |
| You opened the zip on a phone or tablet | Java desktop programs only run on a Windows, Mac or Linux computer |
| An online compiler (OnlineGDB, Programiz…) | Those can't show windows (GUI) or handle a multi-folder project. Use IntelliJ, NetBeans or Eclipse |
| macOS says it "can't be opened" | Right-click the file → *Open* → *Open* (only needed the first time) |

**Keyboard shortcuts:** `Ctrl+1` … `Ctrl+8` switch screens, and `Ctrl+N` opens a new order.

---

## 2. Suggested 5-minute live demo

This follows the *Demo scenario* on our *Expected outcomes* slide.

1. **Sign in** as `admin`. The *Dashboard* shows today's revenue, 7-day revenue and sales by category. Hover the charts to see exact values.
2. **New Order**, step 1 *Select menu items*: click **Chicken Burger**, **French Fries** and **Cola**. The step bar at the top moves forward as you go.
3. Step 2 *Enter quantities*: use **+ / −**, or type a number. Typing `0` or `abc` shows a friendly error.
4. Step 3 *Review order*: click **Review & bill**. Apply promo code **`FLAT50`**, choose **Cash**, enter **1000**.
   - The result is the receipt from our title slide: **600 + 5% service (30) − 50 = Tk 580**, change **Tk 420**.
5. Step 4 *Generate final bill*: click **Generate final bill**. The receipt opens, matching the title slide design. Use **Print** or **Save .txt**.
6. **Kitchen Queue**: the order joined the **tail** of the `Queue<Order>`. **Serve next order** always serves the **head** (FIFO).
7. **Menu Manager**: type `ch` and switch between *Contains · O(n)* and *Starts with · O(log n)*. The pill shows how many comparisons each search used. Try adding an item with price `-50` to show validation.
8. **Test Lab**: click **Run all tests**. All 47 normal, invalid and boundary tests pass live.
9. **About & Team**: shows team responsibilities, the data structures with live numbers, the OOP principles used and a class diagram.

---

## 3. What we promised on the slides, and where it is

| Slide promise | Where in the program |
|---|---|
| Create, view, update, remove menu items | *Menu Manager* screen, `MenuManager`, `MenuItemDialog` |
| Select multiple items and quantities | *New Order* screen, `Order.addItem()`, `QuantityStepper` |
| Calculate totals consistently and accurately | `BillCalculator` uses `BigDecimal` with HALF_UP rounding, never `double` |
| Readable receipt (item, quantity, price) | `ReceiptView` (screen and printer), `ReceiptFormatter` (.txt) |
| Appropriate object-oriented classes | 99 source files in packages `model`, `service`, `ui`, `util`, `test` |
| Test with normal, invalid and boundary inputs | **47 automated tests**: *Test Lab* screen or `test.bat` / `test.sh` |
| HashMap for O(1) lookup, ArrayList for display order | `MenuManager.itemsById`, `MenuManager.items` |
| ArrayList of OrderItem, Queue in the sequence placed | `Order.items`, `OrderManager.kitchenQueue` (`ArrayDeque`) |
| Linear or binary search, sort by name/price/category | `Algorithms.linearSearch / binarySearch / prefixSearch / mergeSort` (hand-written) |
| subtotal = Σ(price × qty), then tax and discount | `Order.getSubtotal()`, `BillCalculator.build()` |
| Invalid inputs handled safely | `Validator` plus a custom exception hierarchy. Every error appears next to the field, and the program never crashes |

---

## 4. OOP concepts used

| Concept | Example in our code |
|---|---|
| **Encapsulation** | All fields are private. `MenuItem.setPrice()` rejects ≤ 0 or > 100,000, and `Order` exposes an unmodifiable item list |
| **Inheritance** | `User → Manager, Staff` · `Discount → PercentageDiscount, FlatDiscount, NoDiscount` · `Payment → CashPayment, CardPayment, MobilePayment` |
| **Polymorphism** | `discount.apply(subtotal)`, `payment.validate(total)`, `payment.getChange()` and `user.canManageMenu()` each behave per subclass |
| **Abstraction** | Abstract classes `Discount`, `Payment` and `User`. Screens only know the `AppContext` interface |
| **Exceptions** | `RestaurantException` with subclasses `InvalidInputException`, `ItemNotFoundException`, `PaymentException`, `AuthenticationException` and `AccessDeniedException` |
| **Generics** | `Algorithms.mergeSort<T>`, `binarySearch<T>`, `SearchResult<T>` |
| **Enums with fields** | `Category` (name and colour), `MenuSort` (label and `Comparator`), `KitchenStatus`, `PaymentStatus` |
| **Design patterns** | Facade (`RestaurantSystem`), Observer (`DataListener`), Template Method (`Discount.apply`), Null Object (`NoDiscount`), Factory (`Payment.decode`) |

---

## 5. Project structure and module owners (from our Team slide)

```
src/restaurant/
├── Main.java                     entry point (GUI, or --test for the console test run)
├── model/        ← Nusaiba (MenuItem, Category) · Farhan (Order, OrderItem, statuses)
│                   Miraz (Bill, Discount*, Payment*) · Ramisa (User, Manager, Staff, Settings)
├── service/      ← Nusaiba (MenuManager, MenuSort) · Farhan (OrderManager)
│                   Miraz (BillCalculator, ReceiptFormatter, SalesAnalytics)
│                   Ramisa (RestaurantSystem facade, DataStore, AuthService, DemoData)
├── exception/    custom exception hierarchy
├── util/         Money (BigDecimal helpers), Validator, Algorithms (search/sort), CsvUtil
├── test/         ← Miraz: SystemTests (47 tests), mini assertion library (no JUnit needed)
└── ui/           ← Ramisa (MainFrame, Sidebar, integration)
    ├── screens/  Dashboard, Pos (New Order), Kitchen, Orders, Menu, Settings, TestLab, About
    ├── dialogs/  CheckoutDialog, ReceiptDialog, MenuItemDialog, Dialogs
    ├── charts/   ColumnChart, DonutChart, BarList (hand-drawn with Java2D)
    └── components/ rounded cards, buttons, fields, chips, table, toasts, receipt view …
```

**Colour scheme** (`ui/Theme.java`), taken directly from our presentation theme: ink `#17100E`, cocoa `#33241F`, cloud `#F2F3F5`, orange `#E4572E`, amber `#F2A93B`, green `#3E8E5A`, teal `#1F8A8A`, berry `#8E4162`, and the “404 Not Found” blue `#6D9EEB`. Headings use Cambria and body text uses Calibri, as on the slides.

---

## 6. Data files

Everything is saved automatically after each change, as readable text in `data/`:

| File | Contents |
|---|---|
| `menu.csv` | one row per menu item |
| `orders.csv` | `O` (order), `I` (item) and `B` (bill) rows |
| `settings.properties` | restaurant name, service charge %, VAT %, number of tables … |
| `receipts/Receipt_0042.txt` | saved receipts |

*Orders & Billing → Export sales report* writes a CSV that opens in Excel. Files are written to a temporary file first and then moved, so a crash cannot corrupt them. Damaged lines are skipped on load instead of crashing.

---

## 7. Screenshots

| | |
|---|---|
| ![Sign in](screenshots/01-login.png) | ![New order](screenshots/03-pos.png) |
| ![Checkout](screenshots/04-checkout.png) | ![Receipt](screenshots/05-receipt.png) |
| ![Kitchen queue](screenshots/06-kitchen.png) | ![Orders](screenshots/07-orders.png) |
| ![Menu manager](screenshots/08-menu.png) | ![Validation](screenshots/09-menu-dialog-error.png) |
| ![Test lab](screenshots/10-testlab.png) | ![About](screenshots/11-about.png) |
| ![Class diagram](screenshots/12-about-diagram.png) | ![Settings](screenshots/13-settings.png) |
