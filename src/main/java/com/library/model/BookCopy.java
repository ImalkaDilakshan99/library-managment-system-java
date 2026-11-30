
package com.library.model;

public class BookCopy {

    private String copyId;
    private Book book;
    private CopyStatus status;

    public BookCopy(String copyId, Book book, CopyStatus status) {
        this.copyId = copyId;
        this.book = book;
        this.status = status;
    }

    public String getCopyId() {
        return copyId;
    }

    public Book getBook() {
        return book;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public void setStatus(CopyStatus status) {
        this.status = status;
    }
}
