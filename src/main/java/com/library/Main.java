
package com.library;

import java.util.Scanner;
import com.library.presentation.MainMenu;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        MainMenu mainMenu = new MainMenu(scanner);

        mainMenu.display();

        scanner.close();
    }
}
