package com.library;

import com.library.model.*;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        Author author = new Author(
                "A001",
                "Robert C. Martin",
                "Software engineer and author"
        );

        Category category = new Category(
                "CAT01",
                "Programming",
                "Programming and software development books"
        );

        Book book = new Book(
                "B001",
                "9780132350884",
                "Clean Code",
                List.of(author),
                category,
                "Prentice Hall",
                2008
        );

        BookCopy copy = new BookCopy(
                "C001",
                book,
                CopyStatus.AVAILABLE
        );

        System.out.println("Book: " + copy.getBook().getTitle());
        System.out.println("Author: " + author.getName());
        System.out.println("Category: " + category.getName());
        System.out.println("Copy ID: " + copy.getCopyId());
        System.out.println("Status: " + copy.getStatus());
    }
}
