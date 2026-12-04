# JAVA-P008 – Lab Equipment Checkout Guard

A simple **menu-driven console application** for managing lab equipment checkout in a college/university setting.

---

## Java Concepts Used

| Concept | Where It's Used |
|---------|----------------|
| **OOP** | `Equipment`, `Student`, `CheckoutRecord` classes (encapsulation, constructors, methods) |
| **HashMap** | Stores equipment & students in `CheckoutService` for fast lookup by ID |
| **ArrayList** | Stores all checkout records in `CheckoutService` |
| **Custom Exceptions** | `InvalidRequestException`, `EquipmentNotAvailableException`, `OverdueException` |
| **JDBC** | `DatabaseManager` + all DB operations in `CheckoutService` (PreparedStatement, ResultSet) |
| **Streams** | All 4 reports in `ReportGenerator` (filter, collect, groupingBy, forEach, sorted) |

---

## Project Structure

```
javaprojecteval1/
├── sql/
│   └── setup.sql                     ← Run this in MySQL first
├── src/
│   └── labguard/
│       ├── model/
│       │   ├── Equipment.java
│       │   ├── Student.java
│       │   └── CheckoutRecord.java
│       ├── exception/
│       │   ├── EquipmentNotAvailableException.java
│       │   ├── InvalidRequestException.java
│       │   └── OverdueException.java
│       ├── dao/
│       │   └── DatabaseManager.java
│       ├── service/
│       │   └── CheckoutService.java
│       ├── report/
│       │   └── ReportGenerator.java
│       └── Main.java
└── README.md
```

---

## How to Set Up & Run

### Step 1: Set Up MySQL Database
1. Open **MySQL** (via XAMPP, MySQL Workbench, or command line)
2. Run the SQL file:
   ```sql
   source sql/setup.sql;
   ```

### Step 2: Edit Database Credentials
Open `src/labguard/dao/DatabaseManager.java` and update:
```java
private static final String URL  = "jdbc:mysql://localhost:3306/lab_equipment_db";
private static final String USER = "root";
private static final String PASS = "";   // your MySQL password
```

### Step 3: Download MySQL Connector JAR
Download `mysql-connector-j-8.x.x.jar` from:
https://dev.mysql.com/downloads/connector/j/

Place it in the project root folder.

### Step 4: Compile
```bash
cd src
javac -cp "../mysql-connector-j-8.x.x.jar" -d ../out labguard/exception/*.java labguard/model/*.java labguard/dao/*.java labguard/service/*.java labguard/report/*.java labguard/Main.java
```

### Step 5: Run
```bash
cd ../out
java -cp ".;../mysql-connector-j-8.x.x.jar" labguard.Main
```

---

## Menu Options

```
 1.  View All Equipment
 2.  View All Students
 3.  Add New Equipment
 4.  Add New Student
 5.  Checkout Equipment
 6.  Return Equipment
 7.  View All Checkout Records
 8.  Report: Equipment Usage
 9.  Report: Overdue Items
10.  Report: Maintenance Required
11.  Report: Currently Checked Out
 0.  Exit
```
