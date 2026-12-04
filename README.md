# 🍽️ Savoria Restaurant Management System

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-informational)
![JUnit 5](https://img.shields.io/badge/tests-JUnit%205-25A162?logo=junit5&logoColor=white)
![Tests](https://img.shields.io/badge/33%20tests-passing-brightgreen)

A Java desktop point-of-sale and back-office app for a restaurant, together with a **unit-test suite designed with equivalence partitioning and boundary value analysis**. It was built for a Software Testing & Quality Assurance project.

## ✨ What the app does

| Tab | Features |
|---|---|
| **POS & Orders** | Take orders, add dishes, apply vouchers, take payment and give exact change |
| **Tables Floor** | Live table status: free, seated, reserved |
| **Reservations** | Book, seat and cancel reservations |
| **Inventory Stock** | Ingredient stock that is deducted automatically as dishes are ordered |
| **Staff Management** | Employees and shift rules (no one works 3 days in a row) |

It also runs as a text menu with `--cli`.

## 🧪 Test suite

33 JUnit 5 test cases across 7 modules, with a 100% pass rate.

| Module | What's covered |
|---|---|
| `DiscountService` | Percentage and fixed vouchers, minimum-spend boundaries, invalid codes |
| `OrderManager` | Adding items, stock deduction, blocking edits on paid orders |
| `PaymentProcessor` | Tax, tip, exact change, under-payment rejection |
| `InventoryService` | Zero-stock boundary, restocking |
| `ReservationManager` | Double-booking and capacity rules |
| `TableManager` | Table state transitions |
| `EmployeeManager` | Consecutive-shift rule |

Test design, cases and results are written up in the [testing report](docs/Savoria_Testing_Report.pdf).

## 🚀 Run it

Requires JDK 17+.

```bat
git clone https://github.com/tashfinn/Savoria-Restaurant-Management.git
cd Savoria-Restaurant-Management
run.bat
```

`build_jar.bat` packages a runnable `SavoriaRestaurant.jar`. In Eclipse or IntelliJ, open the folder and run the classes in `src/testing` as JUnit 5 tests.

## 📁 Structure

```
src/restaurant/   app: models, services, Swing GUI (RestaurantGUI), CLI (RestaurantApp)
src/testing/      JUnit 5 test classes
lib/              JUnit 5 jars used by run.bat
docs/             testing report
```

## 👥 Team

Team project at East West University. Contributor: **Miftahul Islam Tashfin** ([GitHub](https://github.com/tashfinn)).
