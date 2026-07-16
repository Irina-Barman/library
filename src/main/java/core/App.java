package core;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    private static final String MSG_INPUT_USER_NAME = "Введите имя пользователя: ";
    private static final String MSG_INPUT_BOOK_NAME = "Введите название книги: ";

    // Вспомогательный класс для пункта меню
        private record MenuItem(String description, Runnable action) {
    }

    public void run() {
        BookManager manager = new BookManager();
        manager.loadData(); // загрузка данных
        Scanner scanner = new Scanner(System.in);

        // Список пунктов меню (порядок определяет нумерацию)
        List<MenuItem> menu = getMenuItems(scanner, manager);

        // ----- Основной цикл -----
        while (true) {
            Terminal.writeLine("\n=== Меню управления библиотекой ===");
            // Вывод пунктов меню с автоматической нумерацией
            for (int i = 0; i < menu.size(); i++) {
                Terminal.writeLine((i + 1) + ". " + menu.get(i).description);
            }
            Terminal.writeLine("0. Выход");
            Terminal.write("Выберите действие: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                Terminal.writeLine("Ошибка: введите число от 0 до " + menu.size() + ".");
                continue;
            }

            if (choice == 0) {
                Terminal.writeLine("Работа завершена.");
                break;
            }

            if (choice >= 1 && choice <= menu.size()) {
                menu.get(choice - 1).action.run();
            } else {
                Terminal.writeLine("Неверный пункт меню. Выберите число от 0 до " + menu.size() + ".");
            }
        }
        manager.saveData(); // сохраняем данные в файл

        scanner.close();
    }

    private static List<MenuItem> getMenuItems(Scanner scanner, BookManager manager) {
        List<MenuItem> menu = new ArrayList<>();


        // Заполняем меню. При добавлении нового пункта просто дописываем его в конец.
        menu.add(new MenuItem("Добавить книгу", () -> {
            String title = getStringInput(MSG_INPUT_BOOK_NAME, scanner);
            manager.addBook(title);
        }));

        menu.add(new MenuItem("Удалить книгу", () -> {
            String title = getStringInput("Введите название книги для удаления: ", scanner);
            manager.removeBook(title);
        }));

        menu.add(new MenuItem("Поиск книги", () -> {
            String query = getStringInput("Введите название или часть названия: ", scanner);
            manager.searchBook(query);
        }));

        menu.add(new MenuItem("Показать все книги в библиотеке", manager::displayAllBooks));

        menu.add((new MenuItem("Показать всех пользователей", manager::displayAllUsers)));

        menu.add(new MenuItem("Добавить пользователя", () -> {
            String name = getStringInput(MSG_INPUT_USER_NAME, scanner);
            manager.addUser(name);
        }));

        menu.add(new MenuItem("Удалить пользователя", () -> {
            String name = getStringInput(MSG_INPUT_USER_NAME, scanner);
            manager.removeUser(name);
        }));


        menu.add(new MenuItem("Выдать книгу", () -> {
            String user = getStringInput(MSG_INPUT_USER_NAME, scanner);
            String book = getStringInput(MSG_INPUT_BOOK_NAME, scanner);
            manager.borrowBook(book, user);
        }));

        menu.add(new MenuItem("Показать книги пользователя", () -> {
            String user = getStringInput(MSG_INPUT_USER_NAME, scanner);
            manager.displayUserBooks(user);
        }));

        menu.add(new MenuItem("Вернуть книгу", () -> {
            String user = getStringInput(MSG_INPUT_USER_NAME, scanner);
            String book = getStringInput(MSG_INPUT_BOOK_NAME, scanner);
            manager.returnBook(book, user);
        }));
        return menu;
    }

    private static String getStringInput(String prompt, Scanner scanner) {
        Terminal.write(prompt);
        return scanner.nextLine().trim();
    }
}