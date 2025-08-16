# 🏦 ATM Management System (Java + JDBC)

This project is **Task-3** of the **OIB-SIP Java Internship**.  
It is a **console-based ATM Management System** implemented in **Java** using **JDBC** and **MySQL**.  

The system allows users to log in using their **card number and PIN** and perform ATM operations like withdrawing, depositing, transferring money, and viewing transaction history.

---

## 📌 Features  

✅ User authentication with **card number + PIN**  
✅ Withdraw money with balance validation  
✅ Deposit money to the account  
✅ Transfer funds between accounts with transaction safety (**rollback on failure**)  
✅ View transaction history in descending order of time  
✅ Proper error handling with JDBC and transactions  

---

## 🛠️ Tech Stack  

- **Language**: Java  
- **Database**: MySQL  
- **Connectivity**: JDBC  

---

## 📂 Database Setup  

Before running the project, create the required database and tables in MySQL.  

```sql
CREATE DATABASE ATM_db;

USE ATM_db;

-- Table for storing user card and account mapping
CREATE TABLE user_cards (
    card_number VARCHAR(16) PRIMARY KEY,
    pin VARCHAR(10) NOT NULL,
    account_number VARCHAR(20) NOT NULL
);

-- Table for storing account balances
CREATE TABLE accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    balance DECIMAL(15,2) DEFAULT 0
);

-- Table for storing transaction history
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 🚀 How to Run  

1. **Clone the repository**  
   ```bash
   git clone https://github.com/your-username/ATMSystem.git
   cd ATMSystem
   ```

2. **Configure MySQL credentials**  
   Update your MySQL **username & password** inside the `ATM.java` file.  

3. **Compile the Java program**  
   ```bash
   javac ATM.java
   ```

4. **Run the program**  
   ```bash
   java ATM
   ```

---

## 📸 Sample Output  

```
Welcome to ATM
Enter your 16 digit card number: 1234567812345678
User found
Enter your pin: ****
Login successful
Choose what to do:
 1- Withdraw Money 
 2- Deposit 
 3- Transfer 
 4- Transaction History 
 5- Quit

Enter choice: 1
Enter amount to withdraw: 500
Withdrawal of Rs.500 successful.
```

---

## 📌 Future Enhancements  

🔹 Add **user registration** (currently skipped, assuming part of the banking system).  
🔹 Add **mini-statement printing**.  
🔹 Add **daily withdrawal limit**.  
🔹 Implement a **GUI version** (Swing/JavaFX).  

---

## 🤝 Contributing  

Contributions are welcome! Feel free to fork this repo and create a pull request with improvements.  

---

## 📜 License  

This project is licensed under the **MIT License** – you are free to use, modify, and distribute it.  
