package org.example.model;

public class Books {

    private Integer id;
    private String name;
    private String description;
    private String author;

    public Books(String name, String description, String author) {
        this.name = name;
        this.description = description;
        this.author = author;
    }

    public Books(Integer id, String name, String description, String author) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.author = author;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public void validate() throws Exception {
        if (this.name == null || this.name.length() <= 2)
            throw new Exception("Nome do livro invalido.");
        if (this.description == null || this.description.length() <= 1)
            throw new Exception("Descricao invalida.");
        if (this.author == null || this.author.length() <= 1)
            throw new Exception("Autor invalido.");
    }
}
