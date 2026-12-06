
package com.library;

import com.library.presentation.MainMenu;
import com.library.presentation.MemberMenu;
import com.library.presentation.LibrarianMenu;
import com.library.presentation.librarian.BookManagementMenu;
import com.library.repository.mysql.AuthorRepositoryImpl;
import com.library.repository.mysql.BookRepositoryImpl;
import com.library.repository.mysql.CategoryRepositoryImpl;
import com.library.service.AuthorService;
import com.library.service.BookService;
import com.library.service.CategoryService;

public class Main {

    public static void main(String[] args) {

        // Create menu objects
        MemberMenu memberMenu = new MemberMenu();
        // Build the book feature through constructor injection.
        BookService bookService = new BookService(new BookRepositoryImpl());
        AuthorService authorService = new AuthorService(new AuthorRepositoryImpl());
        CategoryService categoryService = new CategoryService(new CategoryRepositoryImpl());
        BookManagementMenu bookManagementMenu = new BookManagementMenu(
                bookService,
                authorService,
                categoryService
        );
        LibrarianMenu librarianMenu = new LibrarianMenu(bookManagementMenu);

        // Inject dependencies into MainMenu
        MainMenu mainMenu = new MainMenu(
                memberMenu,
                librarianMenu
        );

        // Start application
        mainMenu.display();
    }
}
