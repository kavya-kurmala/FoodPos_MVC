# FoodPOS (MVC, Java console)

A point-of-sale system for a restaurant, built in the Model-View-Controller pattern.
Needs JDK 8 or newer. No external libraries.

## Run

- Linux / macOS: `./run.sh`
- Windows: `run.bat`
- Or manually: `javac -d out $(find src -name "*.java")` then `java -cp out com.foodpos.Main`

First run creates sample data (menu, ingredients, discounts) and two accounts:

| Role    | Username | Password    |
|---------|----------|-------------|
| Admin   | admin    | admin123    |
| Cashier | cashier  | cashier123  |

Change these after the first login (Main menu -> Change my password / Users).
Data is saved to `foodpos-data.ser` in the folder you run from. Delete that file to reset everything.

## Structure

```
src/com/foodpos/
  Main.java                  wires everything together, login/session loop, save/load, seed data
  util/                      ConsoleInput, BaseView, Money, DataStore
  admin/        AdminModel, AdminView, AdminController          login, users, passwords
  fooditem/     FoodItemModel, FoodItemView, FoodItemController menu, prices, availability, recipes
  ingredient/   IngredientModel, IngredientView, IngredientController   stock, restock, low-stock alerts
  customer/     CustomerModel, CustomerView, CustomerController  customers, loyalty points
  discount/     DiscountModel, DiscountView, DiscountController  discount codes
  order/        OrderModel, OrderItemModel, OrderView, OrderController   cart, checkout, cancel, reports
  payment/      PaymentModel, PaymentView, PaymentController     cash/card/UPI, receipts, refunds
```

**Who does what**

- **Model**: data and business rules only (totals, tax, stock checks, password hashing). No printing or reading.
- **View**: console input/output only. No business rules.
- **Controller**: receives a View (and other controllers) through its constructor, owns the list of Models, and connects the two.

## Features

- Login with roles. Admin has full access; Cashier can only do orders, view the menu and manage customers.
- Menu management: add, update, delete, search, mark available/unavailable.
- Recipes: link ingredients to each menu item; stock is deducted when an order is paid.
- Inventory: add, restock, update, delete ingredients; low-stock alerts after each sale and a low-stock report.
- Customers: register (also during billing), search, update, delete; order history by phone number.
- Orders: cart (add/remove/view), walk-in or registered customer, stock check while adding, save unpaid orders and pay later.
- Discounts: percentage codes with minimum order value and expiry; activate/deactivate.
- Loyalty: earn 1 point per Rs. 10 paid, redeem 1 point = Rs. 1.
- Tax: 5% on the amount after discount and points.
- Payments: cash (with change), card and UPI (with reference), printed receipt.
- Cancel / refund (admin): refunds the payment, restores stock, reverses loyalty points.
- Reports: daily sales report (orders, sales, tax, discounts, top items, per payment method) and payment collection summary.
- User management (admin): add, delete, reset passwords. Passwords are stored as SHA-256 hashes.
- Data persists between runs.
