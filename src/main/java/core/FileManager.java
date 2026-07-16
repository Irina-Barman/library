package core;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

public class FileManager {
    public static final String fileName = "library.txt";
    private static final String sectionsUser = "USERS:";
    private static final String sectionsBooks = "BOOKS:";

    public static void saveToFile(ArrayList<String> books, HashMap<String, ArrayList<String>> users) {
        try (BufferedWriter buffer = new BufferedWriter(new FileWriter(fileName))) {
            buffer.write(sectionsBooks + "\n");
            for (String book : books) {
                buffer.write(book + "\n");
            }

            buffer.write("\n" + sectionsUser + "\n");
            for (String user : users.keySet()) {
                buffer.write(user + ":");
                ArrayList<String> userBooks = users.get(user);
                buffer.write(String.join(";", userBooks) + "\n"); // <-- Исправлено: убрана лишняя "\n" в String.join
            }
            System.out.println("Данные сохранены.");
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    public static LibraryData loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("Файл данных не найден. Будет создан новый при сохранении.");
            return null;
        }

        ArrayList<String> books = new ArrayList<>();
        HashMap<String, ArrayList<String>> users = new HashMap<>();
        String currentSection = "";

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                switch (line) {
                    case "" -> {
                        continue;
                    }
                    case sectionsBooks -> {
                        currentSection = sectionsBooks;
                        continue;
                    }
                    case sectionsUser -> {
                        currentSection = sectionsUser;
                        continue;
                    }
                }

                if (currentSection.equals(sectionsBooks)) {
                    if (!line.isEmpty()) {
                        books.add(line);
                    }
                } else if (currentSection.equals(sectionsUser)) {
                    if (line.contains(":")) {
                        String[] parts = line.split(":", 2);
                        String userName = parts[0].trim();
                        ArrayList<String> userBooks = getStrings(parts);
                        users.put(userName, userBooks);
                    }
                }
            }
            System.out.println("Данные загружены из файла.");
            return new LibraryData(books, users);
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
            return null;
        }
    }

    private static ArrayList<String> getStrings(String[] parts) {
        String booksPart = parts.length > 1 ? parts[1].trim() : "";
        ArrayList<String> userBooks = new ArrayList<>();

        if (!booksPart.isEmpty()) {
            for (String book : booksPart.split(";")) {
                String trimmedBook = book.trim();
                if (!trimmedBook.isEmpty()) {
                    userBooks.add(trimmedBook);
                }
            }
        }
        return userBooks;
    }

    public record LibraryData(ArrayList<String> books, HashMap<String, ArrayList<String>> users) {}
}
