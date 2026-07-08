# Delicious — Online Food Ordering Web App

A Java Servlet-based web application that lets users register, log in, browse a restaurant menu, place orders, make payments, and view their order history. Built with core Java EE (Servlets), JSP/HTML, and MySQL, following the classic NetBeans/Apache Tomcat web project structure.

## Features

- **User Registration & Login** — New users can register with name, email, and password; existing users log in with session-based authentication.
- **Session Management** — A servlet filter (`SessionFilter`) protects pages so only logged-in users can access the menu and ordering flow; sessions expire after 30 minutes of inactivity.
- **Menu Browsing** — Displays the restaurant menu (item name, description, price) fetched dynamically from the database.
- **Order Placement** — Users select item quantities and place an order; order details are stored per user with a timestamp.
- **Order Retrieval (JSON API)** — `GetOrderServ` returns the current in-session order as JSON for dynamic rendering on the client side.
- **Payment Flow** — Users choose a payment method to complete checkout; order status is updated to "PAID" in the database.
- **Order History** — Logged-in users can view all past orders with item, quantity, date, and payment status.
- **Logout** — Invalidates the session and redirects to the login page.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java (Servlets, JDBC) |
| Frontend | HTML, CSS |
| Backend Server | Apache Tomcat (Servlet API 3.1) |
| Database | MySQL |
| Build Tool | Apache Ant (NetBeans project) |
| IDE | NetBeans |

## Project Structure

```
Delicious/
├── src/java/Register/
│   ├── Register.java          # Handles new user registration
│   ├── LoginServ.java         # Authenticates users and starts a session
│   ├── LogoutServ.java        # Invalidates session and logs the user out
│   ├── SessionFilter.java     # Restricts access to authenticated users
│   ├── MenuServlet.java       # Fetches and renders the menu from the DB
│   ├── OrderServ.java         # Processes and stores placed orders
│   ├── GetOrderServ.java      # Returns the current order as JSON
│   ├── OrderHistoryServ.java  # Displays a user's past orders
│   └── PaymentServ.java       # Updates payment status for an order
├── web/
│   ├── index.html                 # Login page
│   ├── reg.html                   # Registration page
│   ├── menu.html                  # Menu page
│   ├── payment.html               # Payment page
│   ├── payment-confirmation.html  # Payment success page
│   ├── order-confirmation.html    # Order success page
│   ├── my-orders.html             # Order history page
│   └── WEB-INF/web.xml            # Servlet mappings and session config
├── build.xml                  # Ant build script
├── nbproject/                 # NetBeans project configuration
└── dist/Delicious.war         # Packaged web application archive
```

## Servlet Endpoints

| Servlet | URL Pattern | Purpose |
|---|---|---|
| `Register` | `/Register` | Registers a new user |
| `LoginServ` | `/LoginServ` | Authenticates a user and creates a session |
| `LogoutServ` | `/logout` | Ends the session |
| `MenuServlet` | `/MenuServlet` | Displays the food menu |
| `OrderServ` | `/OrderServ` | Places an order |
| `GetOrderServ` | `/GetOrderServ` | Returns the current order as JSON |
| `OrderHistoryServ` | `/OrderHistoryServ` | Shows a user's order history |
| `PaymentServ` | `/PaymentServ` | Processes payment for an order |

## Database Schema (Expected Tables)

The app expects a MySQL database named **`delicious`** with at least the following tables:

- **`user`** — `uname`, `uemail`, `upassword`
- **`menu`** — `item_id`, `name`, `description`, `price`
- **`orders`** — `order_id`, `user_email`, `item_id`, `quantity`, `order_date`, `payment_status`, `payment_method`

## Setup & Installation

### Prerequisites
- JDK 8
- Apache Tomcat 8/9 (or any Servlet 3.1-compatible container)
- MySQL Server
- NetBeans IDE (recommended, since this is a NetBeans web project) or Apache Ant

### Steps

1. **Clone the repository** and open the `Delicious` folder as a project in NetBeans (or use Ant directly).
2. **Create the MySQL database:**
   ```sql
   CREATE DATABASE delicious;
   ```
   Create the `user`, `menu`, and `orders` tables as described in the schema above, and add a few sample rows to `menu` so the app has items to display.
3. **Configure the database connection** — the servlets currently connect using:
   ```java
   jdbc:mysql://localhost:3306/delicious, username: root, password: root
   ```
   Update these credentials in each servlet (or centralize them) to match your local MySQL setup.
4. **Add the MySQL JDBC driver** (`mysql-connector-java`) to the project's libraries if not already present — a copy is bundled under `build/web/WEB-INF/lib/`.
5. **Build and deploy:**
   - In NetBeans: right-click the project → **Run**, or
   - Via Ant: `ant dist` to generate `dist/Delicious.war`, then deploy the WAR file to Tomcat's `webapps` folder.
6. **Access the app** at `http://localhost:8080/Delicious/index.html`.

## Usage Flow

1. Register a new account on `reg.html`.
2. Log in on `index.html`.
3. Browse the menu and select item quantities.
4. Place the order — you'll be redirected to the payment page.
5. Choose a payment method to complete the order.
6. View your past orders anytime under "My Orders."
7. Log out to end the session.

## Known Limitations / Future Improvements

- Database credentials are hardcoded in each servlet — move these to a shared config file or environment variables.
- `Register.java` builds its SQL insert using string concatenation, which is vulnerable to SQL injection; other servlets already use `PreparedStatement` and this one should be updated to match.
- No password hashing — passwords are currently stored and compared in plain text.
- Uses the legacy `com.mysql.jdbc.Driver` class; consider migrating to `com.mysql.cj.jdbc.Driver` for current MySQL Connector/J versions.
- No input validation/error messaging on the registration and login forms beyond basic alerts.
- `SessionFilter`'s `init()`/`destroy()` methods throw `UnsupportedOperationException` and should be implemented properly for production use.

## Author

Tarun Vanka
