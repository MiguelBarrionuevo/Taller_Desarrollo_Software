package com.library;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "DTO para información de libros")
public class BookDto {
    
    @NotNull(message = "El ID del libro es obligatorio")
    @Positive(message = "El ID del libro debe ser positivo")
    @Schema(description = "ID único del libro", example = "1")
    private int bookId;
    
    @NotBlank(message = "El título es obligatorio")
    @Schema(description = "Título del libro", example = "Cien años de soledad")
    private String title;
    
    @NotBlank(message = "El autor es obligatorio")
    @Schema(description = "Autor del libro", example = "Gabriel García Márquez")
    private String author;
    
    @NotBlank(message = "El ISBN es obligatorio")
    @Schema(description = "Código ISBN del libro", example = "978-3-16-148410-0")
    private String isbn;
    
    @NotBlank(message = "El género es obligatorio")
    @Schema(description = "Género literario", example = "Realismo mágico")
    private String genre;
    
    @Schema(description = "Estado de disponibilidad", example = "AVAILABLE")
    private String status;
    
    @Schema(description = "Cantidad de copias disponibles", example = "5")
    private int availableCopies;

    @Schema(description = "Dirección del servicio")
    private String serviceAddress;

    public BookDto() {
    }

    public BookDto(int bookId, String title, String isbn, String author, String genre) {
        this.bookId = bookId;
        this.title = title;
        this.isbn = isbn;
        this.author = author;
        this.genre = genre;
        this.status = "AVAILABLE";
        this.availableCopies = 1;
    }

    public BookDto(int bookId, String title, String isbn, String author, String genre, String status, int availableCopies) {
        this.bookId = bookId;
        this.title = title;
        this.isbn = isbn;
        this.author = author;
        this.genre = genre;
        this.status = status;
        this.availableCopies = availableCopies;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public String getServiceAddress() {
        return serviceAddress;
    }

    public void setServiceAddress(String serviceAddress) {
        this.serviceAddress = serviceAddress;
    }

    @Override
    public String toString() {
        return "BookDto{" +
                "bookId=" + bookId +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                ", genre='" + genre + '\'' +
                ", status='" + status + '\'' +
                ", availableCopies=" + availableCopies +
                ", serviceAddress='" + serviceAddress + '\'' +
                '}';
    }
}
