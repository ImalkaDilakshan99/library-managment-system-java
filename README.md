# Library Management System

A console-based Library Management System written in **Java 17** and backed by **MySQL** via JDBC. Designed around a clean, layered object-oriented architecture, it separates presentation, business logic, domain models, and data persistence using the Repository pattern and constructor dependency injection.

---

## Table of Contents

- [Features](#features)
- [Architecture & Design](#architecture--design)
- [Domain Rules & Policies](#domain-rules--policies)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [1. Clone the Repository](#1-clone-the-repository)
  - [2. Set Up the MySQL Database](#2-set-up-the-mysql-database)
  - [3. Configure Database Credentials](#3-configure-database-credentials)
  - [4. Build & Run](#4-build--run)
- [Running Tests](#running-tests)

---

## Features

The application launches with a role-based `MainMenu` offering dedicated portals for **Members** and **Librarians**:

### Member Portal
- **Catalog Search & Discovery**: Search books by title, author, category, or ISBN; view detailed book information; browse all available books.
- **Borrowing & Loans**: Borrow available book copies, return books, renew active loans, and inspect active, overdue, or historical loans.
- **Reservations**: Reserve unavailable books, view personal reservations, and cancel active reservations.
- **Fines**: View itemized fine records, paid amounts, remaining balances, and total outstanding fines.
- **Profile Management**: View and update personal details and view a borrowing summary.

### Librarian Portal
- **Catalog Management**: Full CRUD and keyword search for **Books**, **Authors**, **Categories**, and physical **Book Copies** (including status tracking and availability checks).
- **Member Management**: Register, view, search, update, and remove library members.
- **Loan Management**: Issue loans, process returns, renew loans, filter active/overdue loans, and view borrowing history or individual loan details.
- **Fine Management**: Assess overdue fines for loans, inspect unpaid/member fines, and record full or partial fine payments.
- **Reservation Management**: Create reservations, update reservation statuses (including pickup expiry dates), cancel reservations, and inspect the FIFO waiting queue per book.

---

## Architecture & Design

The codebase follows a **layered architecture** and **SOLID** principles, manually wired at startup in [`Main.java`](src/main/java/com/library/Main.java):

1. **Presentation Layer (`com.library.presentation`)**
   - Role menus (`MainMenu`, `MemberMenu`, `LibrarianMenu`) and focused submenus under `presentation.member` and `presentation.librarian`.
   - Input validation and formatted console output handled by `ConsoleInput` and `ConsoleUI` (including `ConsoleUI.runSafely(...)` for user-friendly error handling without exposing stack traces).
2. **Service Layer (`com.library.service`)**
   - Encapsulates validation and business rules (`BookService`, `AuthorService`, `CategoryService`, `BookCopyService`, `MemberService`, `LoanService`, `FineService`, `ReservationService`).
   - Services depend on repository interfaces rather than concrete database classes (**Dependency Inversion Principle**).
3. **Repository Layer (`com.library.repository` & `com.library.repository.mysql`)**
   - Clean data-access interfaces (`BookRepository`, `LoanRepository`, etc.) implemented using JDBC in `com.library.repository.mysql.*Impl`, sharing connection/error helpers via `JdbcRepositorySupport`.
4. **Domain Model & Exceptions (`com.library.model`, `com.library.exception`)**
   - Entities and enums: `Book`, `Author`, `Category`, `BookCopy` (`CopyStatus`), `Member`, `Loan` (`LoanStatus`), `Fine` (`FineStatus`), `Reservation` (`ReservationStatus`).
   - Domain exceptions: `BookNotAvailableException`, `LoanLimitExceededException`.
5. **Notification Abstraction (`com.library.notification`)**
   - `NotificationSender` interface with a `ConsoleNotificationSender` implementation for decoupled member notifications.

---

## Domain Rules & Policies

- **Loan Period**: `14` days per borrow or renewal (`LOAN_PERIOD_DAYS = 14`).
- **Borrowing Limit**: Maximum of `5` active or overdue loans per member (`MAX_ACTIVE_LOANS = 5`).
- **Renewals**: Only loans with `ACTIVE` status can be renewed.
- **Overdue Fines**: Assessed at `Rs. 10.00` per overdue day (`FINE_RATE = 10.00`). Supports `UNPAID`, `PARTIALLY_PAID`, `PAID`, and `WAIVED` states with partial payment tracking.
- **Reservations**:
  - Allowed only when no physical copy of the book is currently `AVAILABLE`.
  - Prevents duplicate active (`WAITING` or `READY_FOR_PICKUP`) reservations for the same member and book.
  - Managed in **FIFO** order by reservation date, with a default `3`-day pickup window (`PICKUP_EXPIRY_DAYS = 3`) once marked `READY_FOR_PICKUP`.

---

## Tech Stack

- **Language**: Java 17
- **Build Tool**: Apache Maven
- **Database**: MySQL (JDBC via `mysql-connector-j` `9.5.0`)
- **Testing**: JUnit 5 (`junit-jupiter` `5.11.0`)

---

## Project Structure

```text
library-management-system/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/library/
    │   │   ├── Main.java                 # Application entry point & dependency wiring
    │   │   ├── database/                 # JDBC DatabaseConnection loader
    │   │   ├── exception/                # Domain-specific runtime exceptions
    │   │   ├── model/                    # Domain entities and status enums
    │   │   ├── notification/             # NotificationSender abstraction & console impl
    │   │   ├── presentation/             # Console menus (member, librarian, util)
    │   │   ├── repository/               # Repository interfaces & MySQL JDBC impls
    │   │   └── service/                  # Business logic & validation services
    │   └── resources/
    │       ├── db.properties             # Local DB connection settings (git-ignored)
    │       ├── schema.sql                # Full MySQL database schema
    │       └── migrations/
    │           └── V2__partial_fine_payments.sql
    └── test/
        └── java/com/library/
            └── AppTest.java
```

---

## Database Schema

[`src/main/resources/schema.sql`](src/main/resources/schema.sql) creates the `library_management` database with the following tables:

| Table | Purpose |
| :--- | :--- |
| `categories` | Book categories (`category_id`, `name`, `description`) |
| `authors` | Author profiles (`author_id`, `name`, `biography`) |
| `books` | Catalog titles (`book_id`, unique `isbn`, `title`, `category_id`, `publisher`, `publication_year`) |
| `book_authors` | Many-to-many join table between `books` and `authors` |
| `members` | Registered library members (`member_id`, `name`, unique `email`, `phone`, `address`, `registered_date`) |
| `book_copies` | Physical copies with status (`AVAILABLE`, `BORROWED`, `RESERVED`, `LOST`, `DAMAGED`) |
| `loans` | Borrowing records (`ACTIVE`, `RETURNED`, `OVERDUE`) |
| `fines` | Overdue fines with partial payment support (`UNPAID`, `PARTIALLY_PAID`, `PAID`, `WAIVED`) |
| `reservations` | Book reservation queue (`WAITING`, `READY_FOR_PICKUP`, `COMPLETED`, `CANCELLED`, `EXPIRED`) |

> **Upgrading an existing database?** Run [`src/main/resources/migrations/V2__partial_fine_payments.sql`](src/main/resources/migrations/V2__partial_fine_payments.sql) if your `fines` table was created before `paid_amount` and `PARTIALLY_PAID` support were added.

---

## Getting Started

### Prerequisites

- **JDK 17** or higher
- **Apache Maven 3.8+**
- **MySQL Server 8.0+**

### 1. Clone the Repository

```bash
git clone <repository-url>
cd library-management-system
```

### 2. Set Up the MySQL Database

Execute [`src/main/resources/schema.sql`](src/main/resources/schema.sql) against your MySQL instance:

```bash
mysql -u root -p < src/main/resources/schema.sql
```

### 3. Configure Database Credentials

`src/main/resources/db.properties` is ignored by Git (`.gitignore`). Create or update `src/main/resources/db.properties` with your MySQL connection details:

```properties
db.url=jdbc:mysql://localhost:3306/library_management
db.username=your_mysql_username
db.password=your_mysql_password
```

### 4. Build & Run

Compile the project with Maven:

```bash
mvn clean compile
```

Run the application from your IDE using `com.library.Main`, or from the command line after copying dependencies:

```bash
mvn dependency:copy-dependencies -DoutputDirectory=target/lib
java -cp "target/classes;target/lib/*" com.library.Main
```

*(On Linux/macOS, replace `;` with `:` in the `-cp` argument: `java -cp "target/classes:target/lib/*" com.library.Main`.)*

---

## Running Tests

```bash
mvn test
```
