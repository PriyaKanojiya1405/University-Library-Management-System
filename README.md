# University Library Management System

A desktop-based Library Management System developed using Java Swing and MySQL. The application helps universities manage books, members, book issues, and returns through an easy-to-use graphical interface.

## Features

### Admin
- Admin Login
- Admin Dashboard
- Manage Books
- Manage Members
- Issue and Return Books

### Members
- Member Login
- Member Dashboard
- Search Books
- View Issued Books
- Manage Member Profile

### Security
- Password hashing using PBKDF2WithHmacSHA256
- Random salt generation
- Environment variables for database credentials

## Technologies Used

- Java 25
- Java Swing
- MySQL
- JDBC
- MySQL Connector/J
- Git and GitHub

## Project Structure

```text
LibraryManagementSystem/
│
├── src/
│   ├── DBConnection.java
│   ├── LoginFrame.java
│   ├── AdminDashboard.java
│   ├── MemberLoginFrame.java
│   ├── MemberDashboard.java
│   ├── ManageBooksFrame.java
│   ├── ManageMembersFrame.java
│   ├── IssueReturnFrame.java
│   └── PasswordUtil.java
│
├── lib/
│   └── mysql-connector-j-26.10.0.jar
│
├── resources/
│   └── university.jpg
│
├── university.jpg
├── .gitignore
└── README.md
```

## Requirements

- Java JDK 25 or compatible version
- MySQL Server
- MySQL Connector/J

## Database Configuration

Create a MySQL database named:

```sql
CREATE DATABASE library_db;
```

Create the required application tables using your project's database schema.

Configure these Windows environment variables:

| Variable | Value |
|---|---|
| DB_URL | jdbc:mysql://localhost:3306/library_db |
| DB_USER | Your MySQL username |
| DB_PASSWORD | Your MySQL password |

**Important:** Never upload your actual database password to GitHub.

Restart VS Code after setting environment variables.

## How to Run

Open the project folder in VS Code and run these commands in the terminal:

### 1. Compile the Java files

```powershell
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d classes src\*.java
```

### 2. Run the application

```powershell
java -cp "classes;lib\mysql-connector-j-26.10.0.jar" LoginFrame
```

## Project Purpose

This project was developed as a college project to demonstrate Java Swing GUI development, MySQL database connectivity, JDBC, and basic application security.

## Author

**Priya Kanojiya**
**& Priyansh Chitransh**

## Repository

[University Library Management System](https://github.com/PriyaKanojiya1405/University-Library-Management-System)
