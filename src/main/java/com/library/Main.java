
package com.library;

import com.library.database.DatabaseConnection;
import com.library.presentation.LibrarianMenu;
import com.library.presentation.MainMenu;
import com.library.presentation.MemberMenu;
import com.library.presentation.librarian.AuthorManagementMenu;
import com.library.presentation.librarian.BookCopyManagementMenu;
import com.library.presentation.librarian.BookManagementMenu;
import com.library.presentation.librarian.CategoryManagementMenu;
import com.library.presentation.librarian.FineManagementMenu;
import com.library.presentation.librarian.LoanManagementMenu;
import com.library.presentation.librarian.MemberManagementMenu;
import com.library.presentation.librarian.ReservationManagementMenu;
import com.library.presentation.member.MemberBookMenu;
import com.library.presentation.member.MemberLoanMenu;
import com.library.presentation.member.MemberProfileMenu;
import com.library.presentation.member.MemberReservationMenu;
import com.library.presentation.util.ConsoleUI;
import com.library.repository.AuthorRepository;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import com.library.repository.FineRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import com.library.repository.ReservationRepository;
import com.library.repository.mysql.AuthorRepositoryImpl;
import com.library.repository.mysql.BookCopyRepositoryImpl;
import com.library.repository.mysql.BookRepositoryImpl;
import com.library.repository.mysql.CategoryRepositoryImpl;
import com.library.repository.mysql.FineRepositoryImpl;
import com.library.repository.mysql.LoanRepositoryImpl;
import com.library.repository.mysql.MemberRepositoryImpl;
import com.library.repository.mysql.ReservationRepositoryImpl;
import com.library.service.AuthorService;
import com.library.service.BookCopyService;
import com.library.service.BookService;
import com.library.service.CategoryService;
import com.library.service.FineService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.service.ReservationService;

public class Main {

    public static void main(String[] args) {

        // 1. Initialize database configuration
        try {
            Class.forName(DatabaseConnection.class.getName());
        } catch (ClassNotFoundException | ExceptionInInitializerError | IllegalStateException e) {
            ConsoleUI.showError("Failed to initialize database configuration.");
            return;
        }

        // 2. Create repository implementations
        BookRepository bookRepository = new BookRepositoryImpl();
        AuthorRepository authorRepository = new AuthorRepositoryImpl();
        CategoryRepository categoryRepository = new CategoryRepositoryImpl();
        BookCopyRepository bookCopyRepository = new BookCopyRepositoryImpl();
        MemberRepository memberRepository = new MemberRepositoryImpl();
        LoanRepository loanRepository = new LoanRepositoryImpl();
        FineRepository fineRepository = new FineRepositoryImpl();
        ReservationRepository reservationRepository = new ReservationRepositoryImpl();

        // 3. Create service objects
        BookService bookService = new BookService(bookRepository);
        AuthorService authorService = new AuthorService(authorRepository);
        CategoryService categoryService = new CategoryService(categoryRepository);
        BookCopyService bookCopyService = new BookCopyService(bookCopyRepository, bookRepository);
        MemberService memberService = new MemberService(memberRepository);
        LoanService loanService = new LoanService(loanRepository, bookCopyRepository, memberRepository);
        FineService fineService = new FineService(fineRepository, loanRepository);
        ReservationService reservationService = new ReservationService(
                reservationRepository, bookRepository, memberRepository, bookCopyRepository);

        // 4. Inject services into management menus
        BookManagementMenu bookManagementMenu = new BookManagementMenu(
                bookService, authorService, categoryService);
        AuthorManagementMenu authorManagementMenu = new AuthorManagementMenu(authorService);
        CategoryManagementMenu categoryManagementMenu = new CategoryManagementMenu(categoryService);
        BookCopyManagementMenu bookCopyManagementMenu = new BookCopyManagementMenu(
                bookCopyService, bookService);
        MemberManagementMenu memberManagementMenu = new MemberManagementMenu(
                memberService, loanService);
        LoanManagementMenu loanManagementMenu = new LoanManagementMenu(
                loanService, bookCopyService, memberService);
        FineManagementMenu fineManagementMenu = new FineManagementMenu(
                fineService, loanService, memberService);
        ReservationManagementMenu reservationManagementMenu = new ReservationManagementMenu(
                reservationService, bookService, memberService);

        MemberBookMenu memberBookMenu = new MemberBookMenu(bookService, bookCopyService);
        MemberLoanMenu memberLoanMenu = new MemberLoanMenu(
                loanService, bookCopyService, memberService);
        MemberReservationMenu memberReservationMenu = new MemberReservationMenu(
                reservationService, memberService);
        MemberProfileMenu memberProfileMenu = new MemberProfileMenu(
                memberService, loanService, fineService);

        // 5. Inject management menus into MemberMenu and LibrarianMenu
        MemberMenu memberMenu = new MemberMenu(
                memberBookMenu,
                memberLoanMenu,
                memberReservationMenu,
                memberProfileMenu,
                fineService,
                memberService
        );
        LibrarianMenu librarianMenu = new LibrarianMenu(
                bookManagementMenu,
                authorManagementMenu,
                categoryManagementMenu,
                bookCopyManagementMenu,
                memberManagementMenu,
                loanManagementMenu,
                fineManagementMenu,
                reservationManagementMenu
        );

        // 6. Inject both menus into MainMenu
        MainMenu mainMenu = new MainMenu(memberMenu, librarianMenu);

        // 7. Start the application
        mainMenu.display();
    }
}
