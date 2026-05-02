# Shopping App - JDBC MySQL E-Commerce System

A command-line e-commerce shopping application built with **Java**, **JDBC**, **MySQL Connector**, and **MySQL** database. This project demonstrates core database operations including customer management, product catalog, shopping cart functionality, and secure checkout with transactions.

## Features

- **Customer Management**: Browse available customers with wallet balances
- **Product Catalog**: View all available products with prices and stock information
- **Shopping Cart**: Add, update, and remove products from cart
- **Order Management**: Complete checkout process with real-time inventory updates
- **Transaction Safety**: ACID-compliant transactions ensure data consistency during checkout
- **Wallet System**: Customers have wallet balances for purchases
- **Stock Management**: Automatic inventory updates on purchase

## Tech Stack

- **Java**: Core application logic
- **JDBC**: Database connectivity and operations
- **MySQL**: Relational database
- **MySQL Connector/J**: JDBC driver for MySQL (v9.6.0)

## Project Structure

```
jdbc-shopping-app/
├── ShoppingApp.java          # Main application class
├── ShoppingApp.class         # Compiled Java class
├── setup.sql                 # Database schema and sample data
├── lib/
│   └── mysql-connector-j-9.6.0.jar  # MySQL JDBC driver
├── command_line.txt          # Command line instructions
└── README.md                 # This file
```

## Database Schema

### Tables

- **customer**: Stores customer information (id, name, wallet balance)
- **product**: Product catalog (id, name, price, quantity)
- **cartitem**: Shopping cart items (customer_id, product_id, quantity)
- **orders**: Order records (id, customer_id, total_amount, date)
- **order_item**: Individual items in orders (order_id, product_id, quantity, price)

## Getting Started

### Prerequisites

- Java Development Kit (JDK 8 or higher)
- MySQL Server running locally
- MySQL JDBC Driver (included in `lib/` directory)

### Setup Instructions

1. **Create Database**
   ```bash
   mysql -u root -p < setup.sql
   ```
   This will:
   - Create `shopping_db` database
   - Create all necessary tables
   - Insert sample customers and products

2. **Compile the Application**
   ```bash
   javac -cp lib/mysql-connector-j-9.6.0.jar ShoppingApp.java
   ```

3. **Run the Application**
   ```bash
   java -cp .:lib/mysql-connector-j-9.6.0.jar ShoppingApp
   ```
   On Windows:
   ```bash
   java -cp .;lib/mysql-connector-j-9.6.0.jar ShoppingApp
   ```

## Usage

### Main Menu Options

1. **View / Edit Cart** - Add new products, update quantities, or remove items
2. **View Cart** - Display current cart contents with total price
3. **Checkout** - Process purchase, deduct from wallet, update inventory, create order
4. **Exit** - Close the application

### Example Workflow

1. Launch the app and select a customer ID
2. View available products
3. Add products to cart with desired quantities
4. Update cart items as needed
5. Proceed to checkout
6. Confirm purchase with wallet balance

## Key Features Explained

### Transaction Management
- Uses database transactions (`setAutoCommit(false)`) to ensure atomicity
- Rollback capability if any operation fails during checkout
- Protects against partial updates

### Prepared Statements
- All SQL queries use prepared statements to prevent SQL injection
- Parameterized queries for safe data handling

### Error Handling
- Comprehensive try-catch blocks for SQLExceptions
- Graceful error messages for users
- Resource cleanup in finally blocks

### Input Validation
- Validates product existence and stock availability
- Checks wallet balance before checkout
- Prevents negative quantities
- Validates customer selection

## Database Connection

The application connects to MySQL with the following default credentials:
- **URL**: `jdbc:mysql://localhost:3306/shopping_db`
- **Username**: `root`
- **Password**: `root`

⚠️ **Note**: For production use, change these credentials and use environment variables instead.

## Sample Data

The `setup.sql` file includes:
- 3 sample customers with varying wallet balances
- 5 sample products with prices and stock quantities

## Troubleshooting

### Connection Issues
- Verify MySQL server is running
- Check database credentials match `setup.sql` configuration
- Ensure JDBC driver is in the correct path

### Compilation Errors
- Ensure JDBC driver JAR is in the `lib/` directory
- Check Java version is 8 or higher
- Use correct classpath separator (`:` on Linux/Mac, `;` on Windows)

### Runtime Errors
- Check database tables are properly created via `setup.sql`
- Verify sample data exists
- Ensure sufficient disk space for database operations

## Future Enhancements

- User authentication and login system
- Order history and order tracking
- Product search and filtering
- Discount and coupon system
- Payment gateway integration
- Admin dashboard for inventory management
- GUI using Swing or JavaFX

## License

This project is open source and available for educational purposes.

## Author

Kkshiteej Tiwari

---

**Last Updated**: May 2, 2026
