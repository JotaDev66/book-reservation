package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class Books {
    private static List<Books> booksList = new ArrayList<>();

    private String name;
    private String description;
    private String author;

    public Books(String name, String description, String author) {
        this.name = name;
        this.description = description;
        this.author = author;
    }

    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
    public String getAuthor() { return this.author; }

    public void store() throws Exception {
        if (this.name.length() <= 2) throw new Exception("Nome do livro invalido.");
        if (this.description.length() <= 1) throw new Exception("Descricao invalida.");
        if (this.author.length() <= 1) throw new Exception("Autor invalido.");
        booksList.add(this);
    }

    public static Books findByName(String name) {
        for (Books book : booksList) {
            if (book.name.equalsIgnoreCase(name)) return book;
        }
        return null;
    }

    public static Books findByNameOrThrow(String name) throws Exception {
        Books book = findByName(name);
        if (book == null)
            throw new Exception("Livro \"" + name + "\" nao encontrado no sistema.");
        return book;
    }

    public static List<Books> findByQuery(String query) {
        List<Books> result = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (Books b : booksList) {
            if (b.name.toLowerCase().contains(lowerQuery)
                    || b.author.toLowerCase().contains(lowerQuery)
                    || b.description.toLowerCase().contains(lowerQuery)) {
                result.add(b);
            }
        }
        return result;
    }

    public static List<Books> findAll() { return booksList; }
}
