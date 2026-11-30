package com.library.model;

/**
 * Represents a physical copy of a book that can be loaned out.
 */
public class BookCopy {

    private int id;
    private Book book;
    private String barcode;
    private boolean available;

    public BookCopy() {
        this.available = true;
    }

    public BookCopy(int id, Book book, String barcode, boolean available) {
        this.id = id;
        this.book = book;
        this.barcode = barcode;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
