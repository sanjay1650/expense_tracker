# 📊 Expense Tracker (JavaFX + MySQL)

A simple and clean **JavaFX-based Expense Tracker** application connected to a **MySQL database**.  
This app allows users to add, update, delete, and view expenses with a neat UI and monthly analytics.

---

## 🚀 Features
- Add New Expenses  
- Edit & Update Existing Records  
- Delete Expenses  
- View All Expenses in TableView  
- Monthly Total Calculation  
- Clean and Simple JavaFX UI  
- MySQL Database Integration  
- Structured DAO + Model Architecture  

---

## 🛠️ Technologies Used
- **Java 17+**
- **JavaFX**
- **MySQL**
- **JDBC (mysql-connector-j.jar)**
- **MVC Structure**
- **VS Code / IntelliJ IDEA**

---

## 📁 Project Structure
```
expensetracker/
│── ExpenseUI.java
│── Expense.java
│── ExpenseDAO.java
│── Database.java
│── Main.java
```

---

## 🗄️ MySQL Database Setup

### 1️⃣ Create Database
```sql
CREATE DATABASE expensetracker;
USE expensetracker;
```

### 2️⃣ Create Table
```sql
CREATE TABLE expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    amount DOUBLE,
    category VARCHAR(50),
    date DATE,
    note VARCHAR(255)
);
```

---

## 🔌 JDBC Connection Setup

Place **mysql-connector-j.jar** in your project and add it to classpath.

### `Database.java`
```java
public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/expensetracker";
    private static final String USER = "root";
    private static final String PASS = "your_password";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch(Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
```

---

## ▶️ Running the Application

### 1. Ensure MySQL server is running  
### 2. Add `mysql-connector-j.jar` to your build path  
### 3. Run:
```java
public class Main {
    public static void main(String[] args) {
        Application.launch(ExpenseUI.class, args);
    }
}
```

---

## 📌 About the Project
This Expense Tracker project is designed to help users maintain a digital record of their spending with ease.  
It showcases:
- JavaFX UI development  
- Database CRUD operations  
- JDBC integration  
- Clean, maintainable code structure  

It is ideal for:
- College project submissions  
- Internship/project portfolios  
- Beginners learning JavaFX & MySQL  

---

## ✔️ License
This project is open-source and free to use.

