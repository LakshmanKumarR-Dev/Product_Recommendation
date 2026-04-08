# 🛍️ Recommenda — Product Recommendation System

A full-stack product recommendation system built with:
- **Frontend**: HTML5, CSS3, Vanilla JavaScript
- **Backend**: Java Servlets (Jakarta EE 4.0)
- **Database**: MySQL via JDBC
- **Server**: Apache Tomcat 10+

---

## 📁 Project Structure

```
product-recommendation-system/
│
├── frontend/
│   ├── index.html          ← Main SPA (3 pages: Home, Products, Admin)
│   ├── style.css           ← All styles (dark luxury theme)
│   └── app.js              ← Frontend logic, API calls, DOM updates
│
├── backend/
│   ├── pom.xml             ← Maven build file
│   └── src/main/
│       ├── java/com/recommenda/
│       │   ├── model/
│       │   │   └── Product.java            ← Data model + JSON serializer
│       │   ├── dao/
│       │   │   └── ProductDAO.java         ← All JDBC/SQL operations
│       │   ├── util/
│       │   │   └── DatabaseConnection.java ← JDBC singleton connection
│       │   └── servlet/
│       │       ├── ProductServlet.java     ← CRUD REST API
│       │       ├── RecommendationServlet.java ← Recommendation engine
│       │       └── StatsServlet.java       ← Admin statistics
│       └── webapp/
│           └── WEB-INF/
│               └── web.xml                ← Servlet deployment descriptor
│
└── database/
    └── schema.sql          ← DB schema + 28 sample products
```

---

## ⚙️ Setup Instructions

### Step 1 — Database Setup (MySQL)

```bash
# Log in to MySQL
mysql -u root -p

# Run the schema script
source /path/to/database/schema.sql
```

This creates `recommenda_db` with a `products` table and inserts 28 sample products.

---

### Step 2 — Configure Database Connection

Edit `backend/src/main/java/com/recommenda/util/DatabaseConnection.java`:

```java
private static final String DB_URL      = "jdbc:mysql://localhost:3306/recommenda_db";
private static final String DB_USER     = "root";
private static final String DB_PASSWORD = "YOUR_PASSWORD_HERE";
```

---

### Step 3 — Build the WAR file

```bash
cd backend
mvn clean package
```

This produces: `backend/target/ProductRecommendation.war`

---

### Step 4 — Deploy to Tomcat

1. Copy the WAR to Tomcat's webapps directory:
   ```bash
   cp target/ProductRecommendation.war /path/to/tomcat/webapps/
   ```

2. Start Tomcat:
   ```bash
   cd /path/to/tomcat
   ./bin/startup.sh        # Linux/Mac
   bin\startup.bat         # Windows
   ```

3. Copy the frontend files to the WAR's root:
   ```
   tomcat/webapps/ProductRecommendation/
   ├── index.html
   ├── style.css
   └── app.js
   ```

4. Open in browser:
   ```
   http://localhost:8080/ProductRecommendation/
   ```

---

## 🌐 REST API Reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/products` | List all products |
| `GET` | `/api/products?category=Electronics` | Filter by category |
| `GET` | `/api/products?minPrice=500&maxPrice=2000` | Filter by price range |
| `GET` | `/api/products?minRating=4` | Filter by minimum rating |
| `GET` | `/api/products?search=sony` | Search by name/description |
| `GET` | `/api/products?sort=rating` | Sort (name/price_asc/price_desc/rating) |
| `GET` | `/api/products?limit=8` | Limit results |
| `GET` | `/api/products/{id}` | Get product by ID |
| `POST` | `/api/products` | Add new product |
| `PUT` | `/api/products/{id}` | Update product |
| `DELETE` | `/api/products/{id}` | Delete product |
| `GET` | `/api/recommendations?category=Books&budget=low` | Get recommendations |
| `GET` | `/api/stats` | Admin statistics |

### POST /api/products — Request Body

```json
{
  "name": "Sony WH-1000XM5",
  "category": "Electronics",
  "price": 29990.00,
  "rating": 4.9,
  "description": "Industry-leading noise cancellation headphones.",
  "imageUrl": "https://example.com/image.jpg"
}
```

### GET /api/recommendations — Parameters

| Parameter | Values | Description |
|-----------|--------|-------------|
| `category` | Electronics, Fashion, Books, Sports, Home, Beauty | Filter by category |
| `budget` | `low` (<₹500), `mid` (₹500–2000), `high` (>₹2000) | Filter by budget tier |
| `limit` | number (default: 6) | Max results |

---

## 🖥️ Features

### Home Page
- Hero banner with preference selectors (category + budget)
- One-click recommendation generation
- Featured products grid (sorted by rating)
- Category quick-navigation pills

### Products Page
- Full product catalog with live filters
- Filter by: category, price range, minimum rating
- Sort by: name, price (asc/desc), rating
- Global search (debounced, 400ms)
- Product detail modal on click

### Admin Panel
- **Add Product**: Form to create new products
- **Manage Products**: Table with Edit and Delete actions
- **Statistics**: Dashboard with totals, averages, top category, highest-rated product

---

## 🔧 Technologies

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3 (custom variables), Vanilla JS (Fetch API) |
| Backend | Java 11+, Jakarta Servlet API 4.0 |
| Database | MySQL 8.x + JDBC (mysql-connector-j 8.3) |
| Build | Apache Maven 3.x |
| Server | Apache Tomcat 10.x |

---

## 🐛 Troubleshooting

| Problem | Solution |
|---------|----------|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Add MySQL connector JAR to `WEB-INF/lib/` or run `mvn package` |
| `Connection refused` on DB | Check MySQL is running and credentials in `DatabaseConnection.java` |
| `404` on API calls | Verify Tomcat is running and WAR is deployed correctly |
| CORS errors in browser | CORS headers are set in each servlet's `doGet`/`doPost` |
| Frontend shows "server running?" | Check that `API_BASE` in `app.js` matches your Tomcat context path |

---

## 📦 Dependencies

- **Java 11+**
- **Apache Tomcat 10.x**
- **MySQL 8.x**
- **mysql-connector-j 8.3.0** (auto-downloaded by Maven)
- **Maven 3.6+**

No other external libraries required — no Gson, no Jackson, no Spring.

---

*Built with ❤️ — Recommenda v1.0*
