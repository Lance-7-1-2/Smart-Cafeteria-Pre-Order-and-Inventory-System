# GU Smart Cafeteria Pre-Order & Inventory System

**Greenfield University (GU) Smart Cafeteria System** — A Java-based application that digitizes cafeteria operations, enabling students and staff to pre-order meals, manage inventory, process payments, and generate sales reports.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Requirements](#system-requirements)
- [Installation & Setup](#installation--setup)
- [Running the Application](#running-the-application)
- [Using the Application](#using-the-application)
- [Docker Deployment](#docker-deployment)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Design Patterns](#design-patterns)
- [Data Persistence](#data-persistence)
- [Version Control](#version-control)
- [License](#license)

---

## 🎯 Overview

Greenfield University is a mid-sized private university with 5,000 students and staff. The main cafeteria serves over 1,200 meals daily during peak hours. Previously, all orders were taken manually at the counter, and inventory was managed on paper or spreadsheets. This led to:

- Long queues during peak hours
- Food waste due to over-production
- Frequent stock-outs of popular items
- No way for students to pre-order meals in advance
- Lack of real-time sales and inventory data for management

This system solves these problems by digitizing the entire cafeteria workflow.

---

## ✨ Features

### Customer Features
- Browse daily menu with prices
- Place pre-orders (Dine-In, Takeaway, Online)
- Track order status in real-time
- Multiple payment methods (Cash, Mobile Money, Card)
- Order history persistence

### Kitchen Features
- View all pending orders
- Confirm, prepare, and mark orders as ready
- Cancel orders when necessary
- Real-time order status updates

### Admin Features
- View inventory levels with low-stock alerts
- Generate sales reports with revenue breakdown
- Track transactions by payment method
- Monitor completed orders

### Technical Features
- **4 Design Patterns**: Singleton, Observer, Factory Method, Strategy
- **File-based persistence**: Orders and sales survive restarts
- **Dockerized**: Runs in isolated containers
- **Git version control**: Full commit history
- **JUnit 5 testing**: 35 automated tests with 100% pass rate

---

## 💻 System Requirements

- **Java**: JDK 11 or higher
- **Maven**: 3.6+ (for building from source)
- **Docker**: 20.10+ (optional, for containerized deployment)
- **Git**: 2.0+ (optional, for version control)
- **Operating System**: Linux, macOS, or Windows

---

## 📥 Installation & Setup

### Option 1: Download Pre-built JAR (Quickest)

If a pre-built JAR is available:

```bash
# Download the JAR file
wget https://your-repo-url/gu-smart-cafeteria-1.0.0.jar

# Run it
java -jar gu-smart-cafeteria-1.0.0.jar
```

### Option 2: Clone and Build from Source

```bash
# 1. Clone the repository
git clone https://github.com/your-username/GU_SmartCafeteria.git
cd GU_SmartCafeteria

# 2. Build the project
mvn clean package -DskipTests

# 3. Run the application
java -jar target/gu-smart-cafeteria-1.0.0.jar
```

### Option 3: Download as ZIP

1. Download the project ZIP from GitHub
2. Extract it to your desired location
3. Open a terminal in the extracted folder
4. Run:
   ```bash
   mvn clean package -DskipTests
   java -jar target/gu-smart-cafeteria-1.0.0.jar
   ```

---

## 🚀 Running the Application

### Standard Java Execution

```bash
cd /path/to/GU_SmartCafeteria
java -jar target/gu-smart-cafeteria-1.0.0.jar
```

The application will:
- Create a `data/` folder in the current directory
- Load any previously saved orders and sales
- Display the main menu

### First-Time Startup

On first run, you'll see:
```
╔══════════════════════════════════════════════════════════╗
║     GREENFIELD UNIVERSITY — SMART CAFETERIA SYSTEM       ║
║          Pre-Order & Inventory Management v1.0           ║
╚══════════════════════════════════════════════════════════╝

  ┌─────────────────────────────────┐
  │           MAIN MENU             │
  ├─────────────────────────────────┤
  │  1. Customer Panel              │
  │  2. Kitchen Panel               │
  │  3. Admin Panel                 │
  │  0. Exit                        │
  └─────────────────────────────────┘
  Enter choice:
```

---

## 📖 Using the Application

### 1️⃣ Customer Panel

**Place a Pre-Order:**
1. Select `1. Customer Panel` → `2. Place Pre-Order`
2. Enter your Student/Staff ID (e.g., `STU-001`)
3. Choose order type: `1=Dine-In`, `2=Takeaway`, `3=Online`
4. Browse the menu and enter item IDs (e.g., `M004` for Jollof Rice)
5. Enter quantity for each item
6. Type `done` when finished
7. **Save your Order ID** — you'll need it to track and pay

**Track Your Order:**
1. Select `1. Customer Panel` → `4. Track My Order`
2. Enter your Order ID (e.g., `DI-20260514-1003`)
3. See current status:
   - ⏳ **PENDING** — Waiting for kitchen confirmation
   - ✔ **CONFIRMED** — Kitchen will start preparing soon
   - 🍳 **PREPARING** — Being cooked right now
   - 🔔 **READY** — Ready for payment and collection
   - ✅ **COMPLETED** — Paid and collected

**Pay for Your Order:**
1. Select `1. Customer Panel` → `3. Pay for Order`
2. Enter your Order ID
3. Order must be **READY** before payment is accepted
4. Choose payment method:
   - `1` = Cash (enter amount)
   - `2` = Mobile Money (enter phone number)
   - `3` = Card
5. Receive your receipt

---

### 2️⃣ Kitchen Panel

**View Pending Orders:**
- Select `2. Kitchen Panel` → `1. View Pending Orders`
- See all orders waiting for action

**Process Orders:**
1. `2. Confirm Order` → Enter Order ID → Status becomes **CONFIRMED**
2. `3. Start Preparing Order` → Enter Order ID → Status becomes **PREPARING**
3. `4. Mark Order as Ready` → Enter Order ID → Status becomes **READY**

**Cancel an Order:**
- Select `5. Cancel Order` → Enter Order ID
- Note: Cannot cancel orders already being prepared

---

### 3️⃣ Admin Panel

**View Inventory:**
- Select `3. Admin Panel` → `1. View Inventory`
- See all stock levels
- Low-stock items are flagged with `*** LOW STOCK ***`

**Sales Report:**
- Select `3. Admin Panel` → `2. Sales Report`
- View total revenue, transaction count
- Revenue breakdown by payment method
- All completed sales since first use

---

## 🐳 Docker Deployment

### Build the Docker Image

```bash
cd /path/to/GU_SmartCafeteria
docker build -t gu-smart-cafeteria:1.0.0 .
```

### Run with Docker (No Persistence)

```bash
docker run -it --rm gu-smart-cafeteria:1.0.0
```

**Note:** Data is lost when the container stops.

### Run with Docker (With Persistence)

```bash
docker run -it --rm -v $(pwd)/data:/app/data gu-smart-cafeteria:1.0.0
```

This mounts your local `data/` folder into the container so orders and sales persist between runs.

### Using Docker Compose

```bash
# Start the application
docker compose up --build

# Stop and remove
docker compose down
```

**Important:** The interactive UI requires `-it` flag. Docker Compose in detached mode (`-d`) won't work well for this console-based app.

---

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

**Expected Output:**
```
Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Test Coverage

- **TC-01**: Model Tests (7 tests)
- **TC-02**: Singleton Pattern Tests (3 tests)
- **TC-03**: Factory Pattern Tests (4 tests)
- **TC-04**: Strategy Pattern Tests (5 tests)
- **TC-05**: Observer Pattern Tests (3 tests)
- **TC-06**: OrderService Tests (6 tests)
- **TC-07**: MenuService Tests (5 tests)
- **TC-08**: ReportService Tests (2 tests)

---

## 📁 Project Structure

```
GU_SmartCafeteria/
├── src/
│   ├── main/java/com/gu/cafeteria/
│   │   ├── models/              # Domain models (Order, MenuItem, User, etc.)
│   │   ├── patterns/
│   │   │   ├── singleton/       # InventoryManager (Singleton)
│   │   │   ├── observer/        # OrderNotifier, Observers (Observer)
│   │   │   ├── factory/         # OrderFactory (Factory Method)
│   │   │   └── strategy/        # PaymentStrategy implementations (Strategy)
│   │   ├── services/            # Business logic (OrderService, MenuService, etc.)
│   │   ├── persistence/         # DataStore (CSV file persistence)
│   │   ├── ui/                  # ConsoleUI (interactive terminal interface)
│   │   └── Main.java            # Application entry point
│   └── test/java/com/gu/cafeteria/
│       └── CafeteriaSystemTest.java  # JUnit 5 test suite (35 tests)
├── data/                        # Auto-created on first run
│   ├── orders.csv               # Persisted orders
│   └── sales.csv                # Persisted sales records
├── Dockerfile                   # Multi-stage Docker build
├── docker-compose.yml           # Docker Compose configuration
├── pom.xml                      # Maven build configuration
├── .gitignore                   # Git ignore rules
└── README.md                    # This file
```

---

## 🎨 Design Patterns

### 1. Singleton Pattern
**Class:** `InventoryManager`

**Purpose:** Ensures only ONE shared inventory state exists across the entire application. Multiple instances would cause stock inconsistencies.

**Implementation:**
```java
InventoryManager inventory = InventoryManager.getInstance();
```

---

### 2. Observer Pattern
**Classes:** `OrderNotifier` (Subject), `KitchenDisplay`, `CustomerNotification`, `LowStockAlert` (Observers)

**Purpose:** Automatically notifies all interested parties (kitchen screen, customer SMS, stock alerts) whenever an order status changes — no tight coupling between components.

**Implementation:**
```java
OrderNotifier notifier = new OrderNotifier();
notifier.addObserver(new KitchenDisplay());
notifier.addObserver(new CustomerNotification());
notifier.notifyObservers(order);  // All observers are updated
```

---

### 3. Factory Method Pattern
**Class:** `OrderFactory`

**Purpose:** Centralizes order creation with auto-generated unique IDs. Clients never call `new Order(...)` directly. New order types can be added without changing existing code.

**Implementation:**
```java
Order order = OrderFactory.createDineInOrder("STU-001");
Order order = OrderFactory.createTakeawayOrder("STU-002");
Order order = OrderFactory.createOnlineOrder("STU-003");
```

---

### 4. Strategy Pattern
**Interface:** `PaymentStrategy`  
**Implementations:** `CashPayment`, `MobileMoneyPayment`, `CardPayment`

**Purpose:** Payment algorithms are pluggable at runtime. Adding a new payment method (e.g., cryptocurrency) requires zero changes to `OrderService`.

**Implementation:**
```java
PaymentStrategy strategy = new MobileMoneyPayment("0244001001");
orderService.processPayment(orderId, strategy, amount);
```

---

## 💾 Data Persistence

### How It Works

All orders and sales are saved to CSV files in the `data/` directory:

- **`data/orders.csv`** — Every order is written immediately when placed, and updated on every status/payment change
- **`data/sales.csv`** — Every completed paid sale is appended

### CSV Format

**orders.csv:**
```
orderId|customerId|type|status|paid|paymentMethod|itemId:qty;itemId:qty...
DI-20260514-1003|STU-001|DINE_IN|COMPLETED|true|Cash|M004:1;M009:2
```

**sales.csv:**
```
orderId|customerId|amount|paymentMethod
DI-20260514-1003|STU-001|37.00|Cash
```

### Persistence Guarantees

- ✅ Orders survive application restarts
- ✅ Sales reports accumulate across all sessions
- ✅ Track orders from previous sessions
- ✅ No data loss on unexpected shutdown (writes are immediate)

---

## 🔧 Version Control

### Git Repository

The project uses Git for version control. View commit history:

```bash
git log --oneline
```

**Key Commits:**
- Initial commit with all 4 phases (OO Design, Prototype, Docker, Tests)
- Added file persistence for orders and sales
- Split UI into Customer/Kitchen/Admin panels
- Fixed test isolation with temp DataStore

### Clone the Repository

```bash
git clone https://github.com/your-username/GU_SmartCafeteria.git
cd GU_SmartCafeteria
```

---

## 🛠️ Troubleshooting

### Issue: "Cannot find or load main class"
**Solution:** Rebuild the JAR:
```bash
mvn clean package -DskipTests
```

### Issue: Tests fail with "expected: <0> but was: <4>"
**Solution:** Old test data in `data/` folder. Delete it:
```bash
rm -rf data/
mvn clean test
```

### Issue: Docker container starts but freezes
**Solution:** Always use `-it` flag for interactive mode:
```bash
docker run -it --rm gu-smart-cafeteria:1.0.0
```

### Issue: Data not persisting in Docker
**Solution:** Mount a volume:
```bash
docker run -it --rm -v $(pwd)/data:/app/data gu-smart-cafeteria:1.0.0
```

---

## 📞 Support

For issues, questions, or contributions:

- **Email:** gu-cafeteria@greenfield.edu
- **GitHub Issues:** [Create an issue](https://github.com/your-username/GU_SmartCafeteria/issues)
- **Documentation:** See `docs/` folder for UML diagrams and test plan

---

## 📄 License

This project is developed as a school project for Greenfield University.

**Academic Use Only** — Not licensed for commercial use.

---

## 👥 Contributors

- **GU Cafeteria Dev Team**
- Greenfield University Computer Science Department

---

## 🎓 Academic Context

This project fulfills the requirements for:

- **Phase 1:** System Analysis & OO Design (Use Case, Class, Activity, Sequence, Component Diagrams)
- **Phase 2:** Software Prototype with Design Patterns (Singleton, Observer, Factory, Strategy)
- **Phase 3:** Dockerization & Version Control (Git)
- **Phase 4:** Test Plan & JUnit 5 Test Suite (35 automated tests)

**Programming Standards:** Follows Google Java Style Guide

---

## 🚀 Quick Start Summary

```bash
# 1. Clone or download the project
git clone https://github.com/your-username/GU_SmartCafeteria.git
cd GU_SmartCafeteria

# 2. Build
mvn clean package -DskipTests

# 3. Run
java -jar target/gu-smart-cafeteria-1.0.0.jar

# 4. Use the app
# - Customer Panel: Place orders, track status, pay
# - Kitchen Panel: Confirm, prepare, mark ready
# - Admin Panel: View inventory and sales reports
```

---

**Enjoy using the GU Smart Cafeteria System! 🍽️**
