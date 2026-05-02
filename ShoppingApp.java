import java.sql.*;
import java.util.Scanner;

public class ShoppingApp{
    private static final String DB_URL = "jdbc:mysql://localhost:3306/shopping_db";    //shows where database is located
    private static final String DB_USER="root";    //username for database
    private static final String DB_PASSWORD="root";    //password for database

    private static Connection conn;  //this is a connection object that will be used to connect to the database.
    private static Scanner sc=new Scanner(System.in);    //this is the scanner object for taking input


    private static int CUSTOMER_ID;    //this is the customer id that will be used to identify the customer

    public static void main(String[] args){
        try{
            conn=DriverManager.getConnection(DB_URL,DB_USER,DB_PASSWORD);  //drivemanager -- class used to get connection to database. 
                                                                          //getconnection -- method used to get connection to database. it takes three parameters: url, username and password.
            System.out.println("Connected to the database successfully!");

            chooseCustomer();

            boolean running = true;
            while(running){
                System.out.println("\n========== SHOPPING MENU ==========");
                System.out.println("1. View / Edit Cart");
                System.out.println("2. View Cart");
                System.out.println("3. Checkout");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");
                int choice=readInt();
                switch(choice){
                    case 1: editCartMenu(); break;
                    case 2: viewCart(); break;
                    case 3: checkout(); break;
                    case 4: running=false; break;
                    default: System.out.println("Invalid choice enter a correct number:");
                }
            }
            System.out.println("Thank you for shopping");
        }
        catch(SQLException e){
            System.out.println("Error connecting to the database: " + e.getMessage());
            e.printStackTrace();  //prints out the stack trace of the exception -- optional but can be helpful for debugging if error.
        }
        finally{
            //this block will always run regraless of the exception
            closeResource();
        }
    }



    //DSIPLAYING CUSTOMERS AND CHOOSING CUSTOMER.
    private static void chooseCustomer() throws SQLException{
        String query="SELECT customer_id, name, wallet FROM customer";
        try(Statement st=conn.createStatement();
            ResultSet rs=st.executeQuery(query))
        {
            System.out.println("--- Available Customers ---");
            System.out.printf("%-5s %-15s %s%n", "ID", "Name", "Wallet (₹)");
            System.out.println("------------------------------------");

        
        while (rs.next()) {
                System.out.printf("%-5d %-15s %.2f%n",
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getDouble("wallet"));
            }
        }
        System.out.println("Enter your customer ID to continue:");
        CUSTOMER_ID=readInt();
        System.out.println("You logged in with customer ID: " + CUSTOMER_ID+"\n");
    }

    //SHOW PRODUCTS
    private static void showProducts() throws SQLException{
        String query="SELECT product_id,name,price,quantity FROM product order by product_id";
        try(Statement s=conn.createStatement();
            ResultSet rs=s.executeQuery(query)){
            System.out.println("\n--- Available Products ---");
            System.out.printf("%-5s %-20s %-12s %s%n", "ID", "Product", "Price (₹)", "Stock");
            System.out.println("-------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-12.2f %d%n",
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"));
            }   //at one moment rs points to one row of the result set.rs.next() moves the cursor to the next row.
            //rs.getInt("product_id") retrieves the value of the product_id column from the current row as an integer. 
            //similarly rs.getString and rs.getDouble retrieves the name and price of the product respectively.
        }
    }


    //EDIT CART MENU
    private static void editCartMenu() throws SQLException{
        boolean inMenu=true;
        while(inMenu){
            showProducts();
            System.out.println("\n--- Cart Actions ---");
            System.out.println("1. Add product to cart");
            System.out.println("2. Update quantity of product in cart");
            System.out.println("3. Remove product from cart");
            System.out.println("4. Back to main menu");
            System.out.print("Enter choice: ");
            int choice=readInt();

            switch (choice) {
                case 1: addToCart(); break;
                case 2: updateCartItem(); break;
                case 3: removeFromCart(); break;
                case 4: inMenu=false; break;
                default: System.out.println("Invalid choice enter a correct number:");
            }       
        }
    }


    //EDIT MENU -- ADD TO CART
    private static void addToCart() throws SQLException{
        System.out.println("Enter product id to add:");
        int productId=readInt();

        int available_stock=getProductStock(productId);
        if(available_stock<0){
            System.out.println("Invalid product ID.");
            return;
        }

        //checking if the product is already in the cart
        int existing_qty=getCartItemQty(productId);
        if(existing_qty>0){
            System.out.println("Product is already in the cart. Use update option to change quantity.");
            return;
        }
        System.out.println("Enter quantity to add:");
        int qty=readInt();
        if(qty<=0){
            System.out.println("Quantity must be positive");
            return;
        }
        if(qty>available_stock){
            System.out.println("Insufficient stock. Available quantity: " + available_stock);
            return;
        }

        String query = "INSERT INTO cartitem (customer_id, product_id, quantity) VALUES (?, ?, ?)";
        try(PreparedStatement ps=conn.prepareStatement(query)){
            ps.setInt(1, CUSTOMER_ID);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            int rowsAffected=ps.executeUpdate();
            if(rowsAffected>0){
                System.out.println("Product added to cart successfully.");
            }
            else{
                System.out.println("Failed to add product to cart.");
            }
        }
    }

    //UPDATING THE CART -- updating quantity of product to add or remove from cart.

    private static void updateCartItem() throws SQLException{
        viewCart();

        System.out.println("Enter product id to update:");
        int productId=readInt();

        int curr_qty=getCartItemQty(productId);
        if(curr_qty<=0){
            System.out.println("Product is not in the cart.");
            return;
        }
        int available_stock=getProductStock(productId);

        System.out.println("Current quantity in cart: " + curr_qty);
        System.out.println("Available stock: " + available_stock);
        System.out.println("Enter new quantity (0 to remove from cart):");

        int new_qty=readInt();

        if(new_qty<0){
            System.out.println("Quantity cannot be negative.");
            return;
        }
        if(new_qty==0){
            deleteCartItem(productId);
            System.out.println("Product removed from cart successfully.");
            return;
        }
        if(new_qty>available_stock){
            System.out.println("Insufficient stock. Available quantity: " + available_stock);
            return;
        }

        String query="UPDATE cartitem SET quantity = ? WHERE customer_id = ? AND product_id = ?";
        try(PreparedStatement ps=conn.prepareStatement(query)){
            ps.setInt(1, new_qty);
            ps.setInt(2, CUSTOMER_ID);
            ps.setInt(3, productId);
            int rowsAffected=ps.executeUpdate();
            if(rowsAffected>0){
                System.out.println("Cart updated successfully.");
            }
            else{
                System.out.println("Failed to update cart.");
            }
        }
    }
    private static void viewCart() throws SQLException{
        String query = "SELECT c.product_id, p.name, c.quantity, p.price, "
                   + "(c.quantity * p.price) AS total_price "
                   + "FROM cartitem c "
                   + "JOIN product p ON c.product_id = p.product_id "
                   + "WHERE c.customer_id = ?";

        try(PreparedStatement ps=conn.prepareStatement(query)){
            ps.setInt(1,CUSTOMER_ID);
            try(ResultSet rs=ps.executeQuery()){
                System.out.println("\n--- Your Cart ---");
                System.out.printf("%-5s %-20s %-8s %-12s %s%n",
                        "ID", "Product", "Qty", "Price (₹)", "Total (₹)");
                System.out.println("--------------------------------------------------------------");
                double totalCartValue=0;
                boolean emptyCart=true;

                while (rs.next()) {
                    emptyCart = false;
                    double totalPrice = rs.getDouble("total_price");
                    totalCartValue += totalPrice;
                    System.out.printf("%-5d %-20s %-8d %-12.2f %.2f%n",
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getInt("quantity"),
                            rs.getDouble("price"),
                            totalPrice);
                }
                if(emptyCart){
                    System.out.println("Your cart is empty.");
                }
                else{
                    System.out.println("--------------------------------------------------------------");
                    System.out.printf("%48s %.2f%n", "Grand Total (₹): ", totalCartValue);
                }
            }
        }
    }
    //1C REMOVE FROM CART
    private static void removeFromCart() throws SQLException{
        viewCart();
        System.out.println("Enter product id to remove:");
        int productId=readInt(); 

        int curr_qty=getCartItemQty(productId);
        if(curr_qty<=0){
            System.out.println("Product is not in the cart.");
            return;
        }
        deleteCartItem(productId);
        System.out.println("Product removed from cart successfully.");
    }



    //CHECKOUT
    private static void checkout() throws SQLException{
        viewCart();

        String fetchSql = "SELECT c.product_id, c.quantity, p.price, p.quantity AS stock, p.name "
                        + "FROM cartitem c "
                        + "JOIN product p ON c.product_id = p.product_id "
                        + "WHERE c.customer_id = ?";

        try(PreparedStatement ps=conn.prepareStatement(fetchSql)){
            ps.setInt(1,CUSTOMER_ID);
            try(ResultSet rs=ps.executeQuery()){
                java.util.List<int[]> items=new java.util.ArrayList<>();  //list of array of integers -- each array -- [product_id, qty, stock]  qty of product in cart and stock available in inventory.
                java.util.List<Double>   prices = new java.util.ArrayList<>();
                java.util.List<String>   names  = new java.util.ArrayList<>();
                double totalAmount=0;
                while(rs.next()){
                    int prod_id=rs.getInt("product_id");
                    int qty=rs.getInt("quantity");
                    double price=rs.getDouble("price");
                    int stock=rs.getInt("stock");
                    items.add(new int[]{prod_id, qty, stock});
                    prices.add(price);
                    names.add(rs.getString("name"));
                    totalAmount+=qty*price;
                }
                if(items.isEmpty()){
                    System.out.println("Your cart is empty add items to checkout.");
                    return;
                }
                System.out.println("Total amount to pay: ₹" + totalAmount);

                double wallet=getWalletBalance();
                System.out.println("Your current wallet balance: ₹" + wallet);

                if(wallet<totalAmount){
                    System.out.println("Insufficient wallet balance. Please remove some items from cart or add funds to wallet.");
                    return;
                }
                //confirming stock for each item before processing.
                for (int i = 0; i < items.size(); i++) {
                    int[] item = items.get(i);
                    if (item[1] > item[2]) {   // qty > stock
                        System.out.println("Insufficient stock for '" + names.get(i)
                                + "' (requested: " + item[1] + ", available: " + item[2] + ")");
                        System.out.println("Please update your cart and try again.");
                        return;
                    }
                }
                System.out.print("Proceed with checkout? (y/n): ");
                String confirm = sc.nextLine().trim();
                if (!confirm.equalsIgnoreCase("y")) {
                    System.out.println("Checkout cancelled.");
                    return;
                }

                conn.setAutoCommit(false);
                try {
                    //Deduct wallet
                    String walletSql = "UPDATE customer SET wallet = wallet - ? WHERE customer_id = ?";
                    try (PreparedStatement ps2 = conn.prepareStatement(walletSql)) {
                        ps2.setDouble(1, totalAmount);
                        ps2.setInt(2, CUSTOMER_ID);
                        ps2.executeUpdate();
                    }

                    //Reduce product inventory
                    String stockSql = "UPDATE product SET quantity = quantity - ? WHERE product_id = ?";
                    try (PreparedStatement ps3 = conn.prepareStatement(stockSql)) {
                        for (int[] item : items) {
                            ps3.setInt(1, item[1]); // qty
                            ps3.setInt(2, item[0]); // product_id
                            ps3.executeUpdate();
                        }
                    }

                    //creating order
                    String orderSql = "INSERT INTO orders (customer_id, total_amount) VALUES (?, ?)";
                    int orderId;
                    try (PreparedStatement ops = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {  //returns the auto incremented key after inserting the record in the order table;
                        ops.setInt(1, CUSTOMER_ID);
                        ops.setDouble(2, totalAmount);
                        ops.executeUpdate();
                        try (ResultSet keys = ops.getGeneratedKeys()) {
                            keys.next();
                            orderId = keys.getInt(1);  //store the generated order id in orderId variable.
                        }
                    }

                    //inserting order items
                    String oiSql = "INSERT INTO order_item (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement oips = conn.prepareStatement(oiSql)) {
                        for (int i = 0; i < items.size(); i++) {
                            oips.setInt(1, orderId);
                            oips.setInt(2, items.get(i)[0]);
                            oips.setInt(3, items.get(i)[1]);
                            oips.setDouble(4, prices.get(i));
                            oips.executeUpdate();
                        }
                    }

                    //clearing the cart
                    String clearSql = "DELETE FROM cartitem WHERE customer_id = ?";
                    try (PreparedStatement cps = conn.prepareStatement(clearSql)) {
                        cps.setInt(1, CUSTOMER_ID);
                        cps.executeUpdate();
                    }

                    // ── COMMIT ──
                    conn.commit();
                    System.out.println("\n✔ Checkout successful!");
                    System.out.println("  Order ID  : " + orderId);
                    System.out.printf("  Amount    : ₹%.2f%n", totalAmount);
                    System.out.printf("  Remaining : ₹%.2f%n", wallet - totalAmount);

                } catch (SQLException e) {
                    conn.rollback();
                    System.out.println("Checkout failed: " + e.getMessage());
                    e.printStackTrace();
                }
                 finally {
                    conn.setAutoCommit(true);
                }
            }
        }
    }



    private static int readInt(){
        while(!sc.hasNextInt()){
            System.out.println("Enter a valid integer:");
            sc.next();
        }
        int val=sc.nextInt();
        sc.nextLine(); // consume the newline character so that it doesn't interfere with the next input
        return val;
    }

    private static int getProductStock(int productId) throws SQLException{
        String query="SELECT quantity FROM product WHERE product_id=?";
        try(PreparedStatement ps=conn.prepareStatement(query)){
            ps.setInt(1, productId);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){
                    return rs.getInt("quantity");
                }
            }
        }
        return -1;
    }

    private static int getCartItemQty(int productId) throws SQLException{
        String query="SELECT quantity FROM cartitem where customer_id=? and product_id=?";
        try(PreparedStatement ps=conn.prepareStatement(query)){
            ps.setInt(1, CUSTOMER_ID);
            ps.setInt(2, productId);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){  //rs.next() moves the cursor to the next row of the result.
                    return rs.getInt("quantity");
                }
            }
        }
        return 0;
    }


    private static void deleteCartItem(int productId) throws SQLException{
        String query = "DELETE FROM cartitem WHERE customer_id = ? AND product_id = ?";
        try(PreparedStatement ps=conn.prepareStatement(query)){
            ps.setInt(1,CUSTOMER_ID);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    private static double getWalletBalance() throws SQLException{
        String sql = "SELECT wallet FROM customer WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, CUSTOMER_ID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("wallet");
                return 0;
            }
        }
    }
    private static void closeResource(){
        try{
            if(conn!=null&& !conn.isClosed()){
                conn.close();
                System.out.println("Database connection closed.");
            }
        }
        catch(SQLException e){
            System.out.println("Error closing the database connection: " + e.getMessage());
            e.printStackTrace();
        }
        sc.close();
    }
}