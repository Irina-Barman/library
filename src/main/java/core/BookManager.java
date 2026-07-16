package core;

import java.util.ArrayList;
import java.util.HashMap;

public class BookManager {
    private final ArrayList<String> bookList;
    private final HashMap<String, ArrayList<String>> usersAndBooks;
    private final String msgBookNameIsEmpty = "Название книги не может быть пустым.";
    private final String msgUserNameIsEmpty = "Имя пользователя не может быть пустым.";

    public BookManager() {
        bookList = new ArrayList<>();
        usersAndBooks = new HashMap<>();
    }

    // ---------- Управление данными ----------
    public void loadData() {
        FileManager.LibraryData data = FileManager.loadFromFile(FileManager.fileName);
        if (data != null) {
            bookList.addAll(data.books());
            usersAndBooks.putAll(data.users());
        } else {
            initializeLibrary();
        }
    }

    public void saveData() {
        FileManager.saveToFile(bookList, usersAndBooks);
    }

    // ---------- Управление книгами ----------
    public void addBook(String book) {
        if (isNotValidInput(book, msgBookNameIsEmpty)) {
            return;
        }
        bookList.add(book);
        Terminal.writeLine("Книга \"" + book + "\" добавлена.");
    }

    public void removeBook(String book) {
        if (isNotValidInput(book, msgBookNameIsEmpty)) {
            return;
        }
        String exactBook = findBookIgnoreCase(book);
        if (exactBook != null) {
            bookList.remove(exactBook);
            Terminal.writeLine("Книга удалена из библиотеки.");
        } else {
            Terminal.writeLine("Книга не найдена.");
        }
    }

    public void searchBook(String query) {
        if (isNotValidInput(query, "Введите хотя бы один символ для поиска.")) {
            return;
        }
        String lowerQuery = query.toLowerCase();
        ArrayList<String> found = new ArrayList<>();
        for (String book : bookList) {
            if (book.toLowerCase().contains(lowerQuery)) {
                found.add(book);
            }
        }
        if (found.isEmpty()) {
            Terminal.writeLine("Книги, содержащие \"" + query + "\", не найдены.");
        } else {
            Terminal.writeLine("Найденные книги: " + found);
        }
    }

    public void displayAllBooks() {
        if (bookList.isEmpty()) {
            Terminal.writeLine("Библиотека пуста.");
        } else {
            Terminal.writeLine("Список всех книг: ");
            for (String book : bookList) {
                Terminal.writeLine(" >> " + book);
            }
        }
    }

    // ---------- Управление пользователями ----------
    public void addUser(String userName) {
        if (isNotValidInput(userName, msgUserNameIsEmpty)) {
            return;
        }
        if (findUserKeyIgnoreCase(userName) != null) {
            Terminal.writeLine("Пользователь с таким именем уже существует.");
        } else {
            usersAndBooks.put(userName, new ArrayList<>());
            Terminal.writeLine("Пользователь \"" + userName + "\" добавлен.");
        }
    }

    public void removeUser(String userName) {
        if (isNotValidInput(userName, msgUserNameIsEmpty)) {
            return;
        }
        String exactKey = findUserKeyIgnoreCase(userName);
        if (exactKey == null) {
            Terminal.writeLine("Пользователь не найден.");
            return;
        }
        ArrayList<String> books = usersAndBooks.remove(exactKey);
        if (books != null && !books.isEmpty()) {
            bookList.addAll(books);
        }
        Terminal.writeLine("Пользователь \"" + exactKey + "\" удалён.");
    }

    public void displayAllUsers() {
        if (!usersAndBooks.isEmpty()) {
            Terminal.writeLine("Список пользователей: ");
            for (String userName : usersAndBooks.keySet()) {
                Terminal.writeLine(" >> " + userName);
            }
        } else {
            Terminal.writeLine("Список пуст");
        }
    }

    public void displayUserBooks(String userName) {
        if (isNotValidInput(userName, msgUserNameIsEmpty)) {
            return;
        }
        String exactKey = findUserKeyIgnoreCase(userName);
        if (exactKey == null) {
            Terminal.writeLine("Пользователь не найден.");
            return;
        }
        ArrayList<String> books = usersAndBooks.get(exactKey);
        if (books.isEmpty()) {
            Terminal.writeLine("У пользователя \"" + exactKey + "\" нет книг.");
        } else {
            Terminal.writeLine("Книги пользователя \"" + exactKey + "\": ");
            for (String book : books) {
                Terminal.writeLine(" >> " + book);
            }
        }
    }

    // ---------- Операции выдачи / возврата ----------
    public void borrowBook(String book, String userName) {
        if (isNotValidInput(book, msgBookNameIsEmpty)) {
            return;
        }
        if (isNotValidInput(userName, msgUserNameIsEmpty)) {
            return;
        }
        String exactUser = findUserKeyIgnoreCase(userName);
        if (exactUser == null) {
            Terminal.writeLine("Пользователь не найден. Сначала добавьте его.");
            return;
        }
        String exactBook = findBookIgnoreCase(book);
        if (exactBook == null) {
            Terminal.writeLine("Книги \"" + book + "\" нет в библиотеке.");
            return;
        }
        // Выдаём
        usersAndBooks.get(exactUser).add(exactBook);
        bookList.remove(exactBook);
        Terminal.writeLine("Книга \"" + exactBook + "\" выдана пользователю \"" + exactUser + "\".");
    }

    public void returnBook(String book, String userName) {
        if (isNotValidInput(book, msgBookNameIsEmpty)) {
            return;
        }
        if (isNotValidInput(userName, msgUserNameIsEmpty)) {
            return;
        }

        // 1. Проверяем, что пользователь существует
        String exactUser = findUserKeyIgnoreCase(userName);
        if (exactUser == null) {
            Terminal.writeLine("Пользователь не найден.");
            return;
        }

        // 2. Проверяем, что книга есть у пользователя (не в библиотеке!)
        ArrayList<String> userBooks = usersAndBooks.get(exactUser);
        String exactBook = findBookInUserListIgnoreCase(userBooks, book); // Новый метод!

        if (exactBook == null) {
            Terminal.writeLine("У пользователя \"" + exactUser + "\" нет книги \"" + book + "\".");
            return;
        }

        // 3. Возвращаем книгу пользователя в библиотеку
        userBooks.remove(exactBook);
        bookList.add(exactBook);
        Terminal.writeLine("Книга \"" + exactBook + "\" возвращена пользователем \"" + exactUser + "\".");
    }


    // ---------- Вспомогательные методы ----------
    private boolean isNotValidInput(String input, String errorMessage) {
        if (input == null || input.trim().isEmpty()) {
            Terminal.writeLine(errorMessage);
            return true;
        }
        return false;
    }


    public boolean isBookAvailable(String book) {
        return findBookIgnoreCase(book) != null;
    }

    public ArrayList<String> getUserByName(String userName) {
        String exactKey = findUserKeyIgnoreCase(userName);
        return exactKey != null ? usersAndBooks.get(exactKey) : null;
    }

    // ---------- Регистронезависимые вспомогательные методы ----------
    private String findBookIgnoreCase(String title) {
        for (String b : bookList) {
            if (b.equalsIgnoreCase(title)) {
                return b;
            }
        }
        return null;
    }

    private String findUserKeyIgnoreCase(String userName) {
        for (String key : usersAndBooks.keySet()) {
            if (key.equalsIgnoreCase(userName)) {
                return key;
            }
        }
        return null;
    }

    private String findBookInUserListIgnoreCase(ArrayList<String> books, String title) {
        if (books == null) return null;
        for (String b : books) {
            if (b.equalsIgnoreCase(title)) {
                return b;
            }
        }
        return null;
    }


    // ---------- Инициализация тестовыми данными ----------
    public void initializeLibrary() {
        if (bookList.isEmpty() && usersAndBooks.isEmpty()) {
            addBook("Война и Мир");
            addBook("Преступление и Наказание");
            addBook("1984");
            addBook("Гарри Поттер");
            addBook("Золотая рыбка");

            addUser("Алиса");
            addUser("Боб");
            addUser("Чарли");

            borrowBook("Война и Мир", "Алиса");
            borrowBook("Преступление и Наказание", "Боб");
            borrowBook("Гарри Поттер", "Чарли");
        }
    }
}