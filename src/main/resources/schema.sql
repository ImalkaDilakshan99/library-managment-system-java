-- MySQL schema used by the com.library.repository.mysql implementations.
CREATE DATABASE IF NOT EXISTS library_management;
USE library_management;

CREATE TABLE IF NOT EXISTS categories (
  category_id VARCHAR(40) PRIMARY KEY,
  name VARCHAR(120) NOT NULL UNIQUE,
  description TEXT
);
CREATE TABLE IF NOT EXISTS authors (
  author_id VARCHAR(40) PRIMARY KEY,
  name VARCHAR(160) NOT NULL,
  biography TEXT
);
CREATE TABLE IF NOT EXISTS books (
  book_id VARCHAR(40) PRIMARY KEY,
  isbn VARCHAR(20) NOT NULL UNIQUE,
  title VARCHAR(255) NOT NULL,
  category_id VARCHAR(40) NOT NULL,
  publisher VARCHAR(180),
  publication_year INT NOT NULL,
  FOREIGN KEY (category_id) REFERENCES categories(category_id)
);
CREATE TABLE IF NOT EXISTS book_authors (
  book_id VARCHAR(40) NOT NULL,
  author_id VARCHAR(40) NOT NULL,
  PRIMARY KEY (book_id, author_id),
  FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
  FOREIGN KEY (author_id) REFERENCES authors(author_id)
);
CREATE TABLE IF NOT EXISTS members (
  member_id VARCHAR(40) PRIMARY KEY,
  name VARCHAR(160) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  phone VARCHAR(40),
  address VARCHAR(500),
  registered_date DATE NOT NULL
);
CREATE TABLE IF NOT EXISTS book_copies (
  copy_id VARCHAR(40) PRIMARY KEY,
  book_id VARCHAR(40) NOT NULL,
  status ENUM('AVAILABLE','BORROWED','RESERVED','LOST','DAMAGED') NOT NULL DEFAULT 'AVAILABLE',
  FOREIGN KEY (book_id) REFERENCES books(book_id)
);
CREATE TABLE IF NOT EXISTS loans (
  loan_id VARCHAR(40) PRIMARY KEY,
  member_id VARCHAR(40) NOT NULL,
  copy_id VARCHAR(40) NOT NULL,
  borrow_date DATE NOT NULL,
  due_date DATE NOT NULL,
  return_date DATE,
  status ENUM('ACTIVE','RETURNED','OVERDUE') NOT NULL DEFAULT 'ACTIVE',
  FOREIGN KEY (member_id) REFERENCES members(member_id),
  FOREIGN KEY (copy_id) REFERENCES book_copies(copy_id)
);
CREATE TABLE IF NOT EXISTS fines (
  fine_id VARCHAR(40) PRIMARY KEY,
  loan_id VARCHAR(40) NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  assessed_date DATE NOT NULL,
  paid_date DATE,
  status ENUM('UNPAID','PARTIALLY_PAID','PAID','WAIVED') NOT NULL DEFAULT 'UNPAID',
  FOREIGN KEY (loan_id) REFERENCES loans(loan_id)
);
CREATE TABLE IF NOT EXISTS reservations (
  reservation_id VARCHAR(40) PRIMARY KEY,
  member_id VARCHAR(40) NOT NULL,
  book_id VARCHAR(40) NOT NULL,
  reservation_date DATE NOT NULL,
  expiry_date DATE,
  status ENUM('WAITING','READY_FOR_PICKUP','COMPLETED','CANCELLED','EXPIRED') NOT NULL DEFAULT 'WAITING',
  FOREIGN KEY (member_id) REFERENCES members(member_id),
  FOREIGN KEY (book_id) REFERENCES books(book_id)
);
