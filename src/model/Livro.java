package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Livro {
    private final String isbn;
    private String titulo;
    private String autor;
    private final List<Exemplar> exemplares;

    public Livro(String isbn, String titulo, String autor) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN é obrigatório.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título é obrigatório.");
        }
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("Autor é obrigatório.");
        }
        this.isbn = isbn.trim();
        this.titulo = titulo.trim();
        this.autor = autor.trim();
        this.exemplares = new ArrayList<>();
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo != null && !titulo.isBlank()) {
            this.titulo = titulo.trim();
        }
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor != null && !autor.isBlank()) {
            this.autor = autor.trim();
        }
    }

    public void adicionarExemplar(Exemplar exemplar) {
        if (exemplar != null) {
            exemplares.add(exemplar);
        }
    }

    public List<Exemplar> getExemplares() {
        return Collections.unmodifiableList(exemplares);
    }

    public boolean possuiExemplarEmprestado() {
        for (Exemplar ex : exemplares) {
            if (ex.getStatus() == StatusExemplar.EMPRESTADO) {
                return true;
            }
        }
        return false;
    }

    public boolean todosExemplaresDisponiveis() {
        if (exemplares.isEmpty()) {
            return false;
        }
        for (Exemplar ex : exemplares) {
            if (ex.getStatus() != StatusExemplar.DISPONIVEL) {
                return false;
            }
        }
        return true;
    }

    public int contarDisponiveis() {
        int qtd = 0;
        for (Exemplar ex : exemplares) {
            if (ex.podeSerEmprestado()) {
                qtd++;
            }
        }
        return qtd;
    }

    @Override
    public String toString() {
        return "Livro [" + isbn + "] \"" + titulo + "\" - " + autor
                + " | Exemplares: " + exemplares.size()
                + " (Disponíveis p/ empréstimo: " + contarDisponiveis() + ")";
    }
}