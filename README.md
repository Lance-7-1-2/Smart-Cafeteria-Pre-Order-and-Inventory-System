# GU Smart Cafeteria Pre-Order & Inventory System

**Greenfield University (GU) Smart Cafeteria System** — A Spring Boot web application that digitizes cafeteria operations. Students and staff can browse the daily menu, place pre-orders, pay online, and track their order status in real time. Kitchen staff manage the order queue through a live dashboard, and admins monitor inventory and sales reports — all from a browser.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Requirements](#system-requirements)
- [Installation & Setup](#installation--setup)
- [Running the Web App](#running-the-web-app)
- [Using the Web App](#using-the-web-app)
- [Docker Deployment](#docker-deployment)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Design Patterns](#design-patterns)
- [Data Persistence](#data-persistence)
- [Version Control](#version-control)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Overview

Greenfield University is a mid-sized private university with 5,000 students and staff. The main cafeteria serves over 1,200 meals daily during peak hours. Previously, all orders were taken manually at the counter and inventory was managed on paper. This led to:

- Long queues during peak hours
- Food waste due to over-production
- Frequent stock-outs of popular items
- No way for students to pre-order meals in advance
- Lack of real-time sales and inventory data for management

This system solves all of these problems by digitizing the entire cafeteria workflow through a web interface.

---

## ✨ Features

### Customer Features
- Browse the full menu grouped by category with prices
- Place pre-orders (Dine-In, Takeaway, Online) with a shopping cart
- Track order status in real time with a visual progress timeline
- Pay using Cash, Mobile Money, or Card

### Kitchen Features
- Live order queue showing all active orders
- One-click buttons to Confirm, Start Preparing, Mark Ready, or Cancel orders
- Color-coded order cards by status

### Admin Features
- Full inventory table with low-stock warnings
- Sales report with total revenue, transaction count, and breakdown by payment method

### Technical Features
- **Spring Boot** web application with embedded Tomcat server
- **REST API** backend with JSON responses
- **Thymeleaf + HTML/CSS/JS** frontend — no framework needed
- **4 Design Patterns**: Singleton, Observer, Factory Method, Strategy
- **File-based persistence**: Orders and sales survive restarts
- **Dockerized**: Runs in an isolated container
- **Git version control**: Full commit history
- **JUnit 5**: 35 automated tests, 100% pass rate

---

## 💻 System Requirements

| Requirement | Version |
|-------------|---------|
| Java JDK    | 17 or higher |
| Maven       | 3.6 or higher |
| Docker      | 20.10+ (optional) |
| Git         | 2.0+ (optional) |
| Browser     | Any modern browser (Chrome, Firefox, Edge) |
| OS          | Linux, macOS, or Windows |

---

## 📥 Installation & Setup

### Option 1: Clone from Git

```bash
git clone https://github.com/your-username/GU_SmartCafeteria.git
cd GU_SmartCafeteria
```

### Option 2: Download as ZIP

1. Download and extract the project ZIP
2. Open a terminal inside the extracted `GU_SmartCafeteria` folder

### Build the project

After cloning or extracting, run this once to compile and package:

```bash
mvn clean package -DskipTests
```

This creates `target/gu-smart-cafeteria-1.0.0.jar`.

---

## 🚀 Running the Web App

### Step 1 — Start the server

```bash
cd /home/lance/Documents/GU_SmartCafeteria
java -jar target/gu-smart-cafeteria-1.0.0.jar
```

You will see output like this in the terminal — this means it is running:

```
Tomcat started on port 8080 (http)
Started CafeteriaWebApplication in 3.4 seconds
```

The terminal will stay open and appear "stuck" — that is normal. The server is running and waiting for requests. **Do not close the terminal.**

### Step 2 — Open in your browser

Open any browser and go to:

```
http://localhost:8080
```

You will see the GU Smart Cafeteria landing page.

### Step 3 — Stop the server

When you are done, go back to the terminal and press `Ctrl + C` to stop the server.

---

## 📖 Using the Web App

The app has three panels accessible from the top navigation bar.

---

### 1️⃣ Customer Panel

Click **Customer** in the navbar.

#### View Menu
- Click the **Menu** tab to browse all available food items grouped by category with prices.

#### Place a Pre-Order
1. Click the **Place Order** tab
2. Enter your Student/Staff ID (e.g. `STU-001`)
3. Select order type: Dine-In, Takeaway, or Online
4. Click **Add** on any item to add it to your cart
5. Click **Add** again on the same item to increase quantity
6. Click the 🗑 trash icon to remove an item from the cart
7. Click **Place Order**
8. A green box will appear with your **Order ID** — write it down, you need it to track and pay

#### Track Your Order
1. Click the **Track Order** tab
2. Enter your Order ID (e.g. `DI-20260516-1003`)
3. Click **Track**
4. You will see your order details and a status timeline:
   - **PENDING** — Received, waiting for kitchen
   - **CONFIRMED** — Kitchen acknowledged your order
   - **PREPARING** — Being cooked right now
   - **READY** — Ready for payment and collection
   - **COMPLETED** — Paid and done

#### Pay for Your Order
1. Click the **Pay** tab
2. Enter your Order ID
3. Your order must be **READY** before payment is accepted
4. Choose a payment method:
   - **Cash** — enter the amount you are handing over
   - **Mobile Money** — enter your phone number
   - **Card** — payment is processed automatically
5. Click **Confirm Payment**
6. Your receipt will appear on screen

---

### 2️⃣ Kitchen Panel

Click **Kitchen** in the navbar.

- All active orders are displayed as cards, color-coded by status
- Click **Refresh Orders** to reload the latest orders
- Each card has action buttons depending on the current status:

| Current Status | Available Actions |
|----------------|-------------------|
| PENDING        | Confirm, Cancel   |
| CONFIRMED      | Start Preparing, Cancel |
| PREPARING      | Mark Ready        |
| READY          | *(waiting for customer payment)* |

- When you click an action button the order card updates immediately

---

### 3️⃣ Admin Panel

Click **Admin** in the navbar.

#### Inventory
- Click the **Inventory** tab
- See all stock items with current quantity, unit, and reorder level
- Items below their reorder level are flagged with **⚠ LOW STOCK** in red

#### Sales Report
- Click the **Sales Report** tab
- See summary cards showing:
  - Total revenue
  - Number of transactions
  - Revenue broken down by payment method
- Full transaction table below with Order ID, customer, amount, payment method, and date

---

## 🐳 Docker Deployment

### Build the image

```bash
cd /home/lance/Documents/GU_SmartCafeteria
docker build -t gu-smart-cafeteria:1.0.0 .
```

### Run the container

```bash
docker run -p 8080:8080 -v $(pwd)/data:/app/data gu-smart-cafeteria:1.0.0
```

Then open **http://localhost:8080** in your browser.

- `-p 8080:8080` — maps port 8080 on your machine to port 8080 in the container
- `-v $(pwd)/data:/app/data` — mounts your local `data/` folder so orders and sales persist after the container stops

### Using Docker Compose

```bash
# Build and start
docker compose up --build

# Stop and remove
docker compose down
```

Then open **http://localhost:8080**.

> **Note:** Unlike the old console app, the web app does NOT need the `-it` flag because it is a web server, not an interactive terminal program.

---

## 🧪 Testing

### Run all tests

```bash
mvn test
```

### Expected output

```
Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Test classes

| Test Class | Tests | What it covers |
|------------|-------|----------------|
| ModelTests | 7 | MenuItem, OrderItem, Order, InventoryItem |
| SingletonTests | 3 | InventoryManager singleton behaviour |
| FactoryTests | 4 | OrderFactory ID generation and types |
| StrategyTests | 5 | Cash, Mobile Money, Card payment |
| ObserverTests | 3 | OrderNotifier and observer notifications |
| OrderServiceTests | 6 | Full order lifecycle and business rules |
| MenuServiceTests | 5 | Menu loading, filtering, availability |
| ReportServiceTests | 2 | Revenue accumulation and unpaid filtering |

---

## 📁 Project Structure

```
GU_SmartCafeteria/
├── src/
│   ├── main/
│   │   ├── java/com/gu/cafeteria/
│   │   │   ├── models/              ← Domain models (Order, MenuItem, User, etc.)
│   │   │   ├── patterns/
│   │   │   │   ├── singleton/       ← InventoryManager
│   │   │   │   ├── observer/        ← OrderNotifier, KitchenDisplay, etc.
│   │   │   │   ├── factory/         ← OrderFactory
│   │   │   │   └── strategy/        ← CashPayment, MobileMoneyPayment, CardPayment
│   │   │   ├── services/            ← MenuService, OrderService, ReportService
│   │   │   ├── persistence/         ← DataStore (CSV file persistence)
│   │   │   ├── controller/          ← REST controllers (MenuController, OrderController, AdminController)
│   │   │   ├── CafeteriaConfig.java ← Spring Boot bean wiring
│   │   │   └── CafeteriaWebApplication.java ← Entry point
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/style.css    ← All styling
│   │       │   └── js/app.js        ← All frontend logic
│   │       ├── templates/
│   │       │   └── index.html       ← Main page (Thymeleaf)
│   │       └── application.properties
│   └── test/
│       └── java/com/gu/cafeteria/
│           └── CafeteriaSystemTest.java  ← 35 JUnit 5 tests
├── data/                            ← Auto-created on first run
│   ├── orders.csv                   ← Saved orders
│   └── sales.csv                    ← Saved sales records
├── Dockerfile                       ← Multi-stage Docker build
├── docker-compose.yml
├── pom.xml                          ← Spring Boot Maven build
├── .gitignore
└── README.md
```

---

## 🎨 Design Patterns

### 1. Singleton — `InventoryManager`
Ensures only one shared inventory state exists across the entire application. All services read and write the same stock data.
```java
InventoryManager inventory = InventoryManager.getInstance();
```

### 2. Observer — `OrderNotifier`
Automatically notifies the kitchen display, customer, and stock alert system whenever an order status changes — with no tight coupling between components.
```java
notifier.addObserver(new KitchenDisplay());
notifier.addObserver(new CustomerNotification());
notifier.notifyObservers(order);
```

### 3. Factory Method — `OrderFactory`
Centralises order creation with auto-generated unique IDs. Callers never use `new Order(...)` directly.
```java
Order order = OrderFactory.createDineInOrder("STU-001");
Order order = OrderFactory.createTakeawayOrder("STU-002");
Order order = OrderFactory.createOnlineOrder("STU-003");
```

### 4. Strategy — `PaymentStrategy`
Payment algorithms are swapped in at runtime. Adding a new payment method requires zero changes to `OrderService`.
```java
PaymentStrategy strategy = new MobileMoneyPayment("0244001001");
orderService.processPayment(orderId, strategy, amount);
```

---

## 💾 Data Persistence

All data is saved to the `data/` folder automatically:

| File | What it stores |
|------|----------------|
| `data/orders.csv` | Every order — written on placement, updated on every status change |
| `data/sales.csv` | Every completed paid sale — appended immediately |

Data survives restarts, so orders placed in one session can be tracked and paid in the next.

---

## 🔧 Version Control

```bash
# View full commit history
git log --oneline

# Check current status
git status
```

---

## 🛠️ Troubleshooting

| Problem | Solution |
|---------|----------|
| `mvn` not found | Install Maven: `sudo apt install maven` |
| `java` not found | Install Java 17: `sudo apt install openjdk-17-jdk` |
| Port 8080 already in use | Stop the other process or change port in `application.properties`: `server.port=9090` |
| Browser shows "This site can't be reached" | Make sure the terminal is still running — do not close it |
| Old data causing issues | Delete the data folder: `rm -rf data/` then restart |
| Docker image not found | Make sure you ran `docker build` from inside the `GU_SmartCafeteria` folder |

---

## 📞 Support

- **Email:** gu-cafeteria@greenfield.edu
- **GitHub Issues:** https://github.com/your-username/GU_SmartCafeteria/issues

---

## 🎓 Academic Context

| Phase | Content |
|-------|---------|
| Phase 1 | System Analysis & OO Design — Use Case, Class, Activity, Sequence, Component Diagrams |
| Phase 2 | Software Prototype with 4 Design Patterns — Singleton, Observer, Factory, Strategy |
| Phase 3 | Dockerization & Git Version Control |
| Phase 4 | Test Plan & JUnit 5 Test Suite (35 tests) |

**Programming Standards:** Google Java Style Guide

---

## 🚀 Quick Start

```bash
# 1. Go to the project folder
cd /home/lance/Documents/GU_SmartCafeteria

# 2. Build (only needed once, or after code changes)
mvn clean package -DskipTests

# 3. Start the server
java -jar target/gu-smart-cafeteria-1.0.0.jar

# 4. Open your browser and go to:
#    http://localhost:8080
```

**Enjoy using the GU Smart Cafeteria System! 🍽️**
