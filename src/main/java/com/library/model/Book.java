
package com.library.model;

import java.util.ArrayList;
import java.util.List;

public class Book {

    private String bookId;
    private String isbn;
    private String title;
    private List<Author> authors;
    private Category category;
    private String publisher;
    private int publicationYear;

    public Book(
            String bookId,
            String isbn,
            String title,
            List<Author> authors,
            Category category,
            String publisher,
            int publicationYear) {

        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.authors = new ArrayList<>(authors);
        this.category = category;
        this.publisher = publisher;
        this.publicationYear = publicationYear;
    }

    public String getBookId() {
        return bookId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public List<Author> getAuthors() {
        return new ArrayList<>(authors);
    }

    public Category getCategory() {
        return category;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthors(List<Author> authors) {
        this.authors = new ArrayList<>(authors);
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }
}
