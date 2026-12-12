# MediTrack – Pharmacy Management System

## 1. Project Introduction
MediTrack is a Java-based Pharmacy Management System designed to manage medicine records, monitor stock, sell medicines and generate bills.

## 2. Technologies Used
- Java
- Java Swing
- MySQL
- JDBC
- MySQL Connector/J
- File Handling

## 3. Main Features
1. Add new medicines.
2. View and manage medicine records.
3. Search medicines.
4. Update medicine details.
5. Delete medicine records.
6. Sell medicines and update stock.
7. Check available stock.
8. Generate and save bills as text files.
9. Display low-stock alerts.

## 4. Database
Database name: `meditrack_db`

Table: `medicines`

Fields:
- medicine_id
- name
- category
- price
- quantity
- expiry_date

## 5. Project Structure
- `database` – Database connection.
- `gui` – Swing user interface screens.
- `model` – Medicine classes.
- `service` – Pharmacy operations and stock alerts.
- `bills` – Generated bill files.
- `Main.java` – Application entry point.

## 6. How to Run
1. Start the MySQL server.
2. Create the `meditrack_db` database and `medicines` table.
3. Configure the MySQL password in `DBConnection.java`.
4. Ensure MySQL Connector/J is inside the `lib` folder.
5. Compile and run the Java project using VS Code terminal.

## 7. Conclusion
MediTrack simplifies pharmacy operations through medicine management, stock monitoring, database connectivity and billing.
